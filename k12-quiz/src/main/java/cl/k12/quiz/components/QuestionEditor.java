package cl.k12.quiz.components;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.quiz.model.entities.AnswerChoice;
import cl.k12.quiz.model.entities.Content;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSection;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.services.QuizManager;
import cl.k12.quiz.services.impl.QuestionAccessControlExtension;

public class QuestionEditor {

	private static Comparator<Content> CONTENT_COMPARATOR = new Comparator<Content>() {
	
		@Override
		public int compare(Content o1, Content o2) {
			if (o2 == o1) {
				return 0;
			}
			if (o1 == null || o1.getDescription() == null) {
				return -1;
			}
			if (o2 == null) {
				return 1;
			}
			return o1.getDescription().compareTo(o2.getDescription());
		}
	
	};

	private static final String QUESTION_ZONE_ID_PREFIX = "questionFormZoneId";

	@Parameter
	private MultipleChoiceQuestion question;

	@Parameter
	private MultipleChoiceQuizSection section;

	@Parameter(allowNull = false, required = true)
	@Property
	private Quiz quiz;
	
	@Property(write=false)
	private MultipleChoiceQuestion actualQuestion;

	@Property(write=false)
	private MultipleChoiceQuizSection actualSection;

	@SuppressWarnings("unused")
	@Property
	private AnswerChoice currentAnswer;
	
	@Property
	private String containerId;

	@Property(write=false)
	private boolean forCreate;

	@Inject
	private Block questionEditingBlock;

	@Inject
	private Block questionViewingBlock;

	@Inject
	private QuizManager manager;

	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	private AccessControlManager accessControlManager;

	@Inject
	private Messages messages;
	
	@Inject
	private Request request;
	
	@Inject
	private DAOFactory daoFactory;
	
	//TODO: revisar permisos sobre las preguntas y secciones (q sean de la prueba)
	
	void setupRender() {
		if (section == null) {
			// TODO: for now...
			throw new IllegalArgumentException("no hay sección!");
		}
		actualSection = section;
		if (question != null) {
			actualQuestion = question;
		} else {
			forCreate = true;
			containerId = request.isXHR() ? "" : "_container";
			containerId = javaScriptSupport.allocateClientId(containerId);
			actualQuestion = (MultipleChoiceQuestion) manager.createQuestion(actualSection);
		}
	}
	
	void afterRender() {
		if (forCreate) {
			javaScriptSupport.addScript("K12.Quiz.toggleEditQuestion(\"%s\", true);", getQuestionFormZoneId());
		}
	}

	void onPrepareForSubmit(MultipleChoiceQuizSection section, MultipleChoiceQuestion question) {
		actualQuestion = question;
	}

	void onPrepareForSubmit(MultipleChoiceQuizSection section) {
		actualSection = section;
		if (actualQuestion == null) {
			forCreate = true;
			actualQuestion = (MultipleChoiceQuestion) manager.createQuestion(actualSection);
		}
	}

	Object onSuccessFromQuestionForm() {
		RenderDecorator dr = generateReturningViewingBlock();
		
		if (forCreate) {
			manager.completeNewQuestion(actualQuestion);
		}
		try {
			manager.saveQuestion(actualQuestion);
			daoFactory.commit();
			dr.success(messages.format("somethingFemaleSavedSuccess", messages.get("question")));
		} catch (Exception e) {
			daoFactory.rollback();
			dr.error(messages.format("somethingFemaleSavedError", messages.get("questionLower")));
		}
		return dr;
	}

	Object onActionFromCancelEditingQuestion(MultipleChoiceQuestion question, String containerId) {
		actualQuestion = question;
		this.containerId = containerId;
		return generateReturningViewingBlock();
	}

	Object onActionFromDeleteQuestion(MultipleChoiceQuestion question, MultipleChoiceQuizSection section, String containerId) {
		try {
			actualQuestion = question;
			actualSection = section;
			this.containerId = containerId;
			manager.deleteQuestion(actualSection, question);
			return new RenderDecorator().addScript("Tapestry.remove('%s');", getQuestionFormZoneId()).success(messages.get("questionDelete-success"));
		} catch (Exception e) {
			return new RenderDecorator().error(messages.get("questionDelete-fail"));
		}
	}

	Object onActionFromEditQuestion(MultipleChoiceQuestion question, String containerId) {
		
		this.containerId = containerId;
		actualQuestion = question;
		try {
			accessControlManager.check(QuestionAccessControlExtension.QuestionAction.EDIT_QUESTION.toAction(), quiz, actualQuestion);
		} catch (ActionCheckFailureException e) {
			return new RenderDecorator().error(e.getLocalizedMessage());
//			throw new RuntimeException(new AccessToResourceNotAllowedException(e.getMessage(), e));
		}
		return new RenderDecorator(questionEditingBlock).addScript("K12.Quiz.toggleEditQuestion(\"%s\", true);", getQuestionFormZoneId());
	}

	public String getQuestionFormZoneId() {
		if (containerId != null && !containerId.isEmpty()) {
			return QUESTION_ZONE_ID_PREFIX + containerId;
		}
		return QUESTION_ZONE_ID_PREFIX + "_" + actualQuestion.getId();
	}

	public List<Object> getQuestionFormContext() {
		List<Object> context = new ArrayList<Object>();
		context.add(actualSection);
		if (!forCreate) {
			context.add(actualQuestion);
		}
		return context;
	}

	public Block getQuestionBlock() {
		return forCreate ? questionEditingBlock : questionViewingBlock;
	}

	public Map<Content, String> getContentsModel() {
		Map<Content, String> contents = new TreeMap<Content, String>(CONTENT_COMPARATOR);
		for (Content content : quiz.getContents()) {
			contents.put(content, content.getName());
		}
		return contents;
	}

	private RenderDecorator generateReturningViewingBlock() {
		return new RenderDecorator(questionViewingBlock).addScript("K12.Quiz.toggleEditQuestion(\"%s\");", getQuestionFormZoneId());
	}

}
