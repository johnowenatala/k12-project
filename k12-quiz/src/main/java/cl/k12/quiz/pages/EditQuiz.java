package cl.k12.quiz.pages;

import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.RequestParameter;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.func.F;
import org.apache.tapestry5.func.Mapper;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.dao.impl.GradeHibernateDAO;
import cl.k12.core.model.entities.Grade;
import cl.k12.core.model.entities.Subject;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.SafeCast;
import cl.k12.quiz.dao.ContentDAO;
import cl.k12.quiz.dao.impl.ContentHibernateDAO;
import cl.k12.quiz.model.QuizStatus;
import cl.k12.quiz.model.entities.Content;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSection;
import cl.k12.quiz.model.entities.Question;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.QuizSection;
import cl.k12.quiz.services.QuizManager;

@Import(stylesheet="${quiz.css}/quiz.css", library="${quiz.js}/quiz.js")
public class EditQuiz {

	@Inject
	private Block setupBlock;
	
	@Inject
	private Block questionsBlock;
	
	@Inject
	private Block quizEditProperties;
	
	@Inject
	private Block questionEditor;
	
	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	@Inject
	private Request request;
	
	@Inject
	private Messages messages;
	
	@Inject
	private QuizManager quizManager;

	@Inject
	private DAOFactory daoFactory;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@Inject
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private ComponentResources resources;

	@InjectComponent
	private Zone quizZone;
	
	@InjectComponent
	private Zone contentsZone;

	@InjectComponent
	private Zone quizProperties;
	
	@InjectComponent
	private Zone subjectsZone;
	
	@Property
	private Quiz quiz;
	
	@Property
	private MultipleChoiceQuizSection multipleChoiceQuizSection;
	
	@SuppressWarnings({ "unused", "rawtypes" })
	@Property
	private QuizSection currentQuizSection;
	
	@SuppressWarnings("unused")
	@Property
	private Question currentQuestion;

	private List<Subject> subjects;

	@SuppressWarnings("unused")
	@Property
	private Content content;

	@SuppressWarnings("unused")
	@Property
	private String unusedContentDescription;

	Object onActivate(long quizId) throws DatabaseException, UnhandleableException, AccessToResourceNotAllowedException, ResourceException {
		quiz = (Quiz) resourceManager.get(quizId, ResourceVersion.NEXT);
		if (quiz.getStatus() == QuizStatus.OPEN || quiz.getStatus() == QuizStatus.CLOSED) {
			return pageRenderLinkSource.createPageRenderLinkWithContext(ReviewResults.class, quiz.getId());
		}
		try {
			accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), quiz);
		} catch (ActionCheckFailureException e) {
			throw new AccessToResourceNotAllowedException(e.getMessage(), e);
		}
		//En muchas partes asumimos que la prueba tiene exactamente una seccion!
		if (quiz.getStatus() != QuizStatus.CREATED && (quiz.getSections() == null || quiz.getSections().size() != 1)) {
			throw new ResourceException("Error Q-QS-137. Favor informar cuanto antes a ayuda@k12.cl / please inform as soon as posible to ayuda@k12.cl ");
		}
		return true;
	}
	
	Object onActivate() throws ResourceException {
		throw new ResourceException(messages.get("noQuiz"));
	}
	
	Object onPassivate() {
		if (quiz != null) {
			return quiz.getId();
		} else {
			return null;
		}
	}
	
	void afterRender() {
		javaScriptSupport.addScript("K12.Quiz.initContentsSelector('%s')", resources.createEventLink("addContent"));
	}

	void onPrepareFromSetupForm() {
		multipleChoiceQuizSection = findMultipleChoiceQuizSection();
		if (multipleChoiceQuizSection == null) {
			multipleChoiceQuizSection = new MultipleChoiceQuizSection();
		}
	}
	
	void onPrepareFromQuizPropertiesEditor() {
		multipleChoiceQuizSection = findMultipleChoiceQuizSection();
	}
	
	Object onSuccessFromSetupForm() {
		RenderDecorator dr = new RenderDecorator();
		try {
			if (!quiz.getSections().contains(multipleChoiceQuizSection)) {
				quiz.addSection(multipleChoiceQuizSection);
			}
			quizManager.initialize(quiz);
			daoFactory.commit();

			dr.success(messages.get("quizInitialized"));
			dr.setRenderingObject(quizZone.getBody());
			
		} catch (Exception e) {
			daoFactory.rollback();
			dr.error(e.getLocalizedMessage());
		}
		
		if(request.isXHR()) {
			return dr;
		} else {
			return null;
		}
	}

	Block onActionFromEditProperties() {
		return quizEditProperties;
	}

	Block onActionFromCancelEditProperties() {
		return quizProperties.getBody();
	}

	@CommitAfter
	RenderDecorator onSuccessFromQuizPropertiesEditor() {
		RenderDecorator dr = new RenderDecorator(quizProperties.getBody());
		return dr.success(messages.get("quizPropertiesChanged"));
	}

	Block onActionFromNewQuestion(MultipleChoiceQuizSection section) {
		currentQuizSection = section;
		return questionEditor;
	}

	@CommitAfter
	Object onActionFromPublishQuiz() {
		quizManager.publish(quiz);
		return pageRenderLinkSource.createPageRenderLinkWithContext(ReviewResults.class, quiz.getId(),ReviewResults.JUST_PUBLISHED_ARG); 
	}
	
	@CommitAfter
	Object onActionFromDeleteContent(Content content) {
		quiz.getContents().remove(content);
		if (request.isXHR()) {
			return contentsZone.getBody();
		} else {
			return null;
		}
	}
	
	@CommitAfter
	Object onAddContent(@RequestParameter(allowBlank=false, value="contentDescription") String contentDescription) {
		ContentDAO contentDAO = daoFactory.getGenericDAO(ContentHibernateDAO.class);
		Content content = contentDAO.findByDescription(contentDescription);
		if (content == null) {
			content = new Content();
			content.setDescription(contentDescription);
			contentDAO.doSave(content);
		}
		RenderDecorator rd = new RenderDecorator(contentsZone.getBody());
		if (quiz.getContents().contains(content)) {
			rd.error(messages.get("contentAlreadyAdded"));
		} else {
			content.incrementUseCounter();
			quiz.getContents().add(content);
		}
		
		if (request.isXHR()) {
			return rd;
		} else {
			return null;
		}
	}
	
	List<String> onProvideCompletions(String input) {
		ContentDAO contentDAO = daoFactory.getGenericDAO(ContentHibernateDAO.class);
		return F.flow(contentDAO.findSimilar(input)).map(new Mapper<Content, String>() {
			@Override
			public String map(Content value) {
				return value.getDescription();
			}
		}).toList();
	}

	public Block getEditBlock() {
		if(quiz.getStatus() == QuizStatus.CREATED) {
			return setupBlock;
		} else if (quiz.getStatus() == QuizStatus.OPEN) {
			//se supone que esto hizo FW a la pagina ReviewResults
			return null;
		} else {
			return questionsBlock;
		}
	}
	
	public List<Grade> getGrades() {
		return daoFactory.getGenericDAO(GradeHibernateDAO.class).findAll();
	}
	
	public Object onValueChangedFromQuizGrade(Grade grade) {
		subjects = grade.getSubjects();
		return subjectsZone.getBody();
	}
	
	public List<Subject> getSubjects() {
		if (subjects == null) {
			Grade grade = quiz.getGrade();
			if (grade != null) {
				subjects = grade.getSubjects();
			} else {
				subjects = Collections.emptyList();
			}
		}
		return subjects;
	}
	

	private MultipleChoiceQuizSection findMultipleChoiceQuizSection() {
		for (@SuppressWarnings("rawtypes") QuizSection section : quiz.getSections()) {
			if (SafeCast.is(section, MultipleChoiceQuizSection.class)) {
				return (MultipleChoiceQuizSection)section;
			}
		}
		return null;
	}
	
}
