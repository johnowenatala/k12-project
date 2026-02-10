package cl.k12.quiz.pages;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.ValueEncoderSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.quiz.ipages.IQuizPage;
import cl.k12.quiz.model.PartialResult;
import cl.k12.quiz.model.entities.AnswerChoice;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSection;
import cl.k12.quiz.model.entities.Question;
import cl.k12.quiz.model.entities.Quiz;

public class QuizPage implements IQuizPage {

	private static final Random SEED_GENERATOR = new Random();
	
	/**
	 * 
	 */
	private static final String QUESTIONS_RANDOM_SORT = "randomSort";

	/**
	 * 
	 */
	private static final String DEFAULT_QUESTIONS_SORT = "defaultSort";

	@Property(write=false)
	private Quiz quiz;
	
	@SuppressWarnings("unused")
	@Inject
	@Path("${quiz.css}/quiz.css")
	@Property(write=false)
	private Asset quizCss;

	private String entryComments;

	@Property
	private String anonUserMail;

	@Property
	private String anonUserName;
	
	private AnonymousUser anonymousUser;

	@SuppressWarnings("unused")
	@Persist(PersistenceConstants.FLASH)
	@Property
	private String errorMessage;

	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	@Inject
	private Messages messages;

	Object onActivate(long quizId) throws DatabaseException, UnhandleableException, ActionCheckFailureException {
		quiz = (Quiz) resourceManager.get(quizId, ResourceVersion.NEXT);
		accessControlManager.check(CoreAction.VIEW_RESOURCE.toAction(), quiz);
			
		return true;
	}

	Object onActivate() throws ResourceException {
		throw new ResourceException(messages.get("noQuiz"));
	}

	@Inject
	private Block userQuizSetup;
	
	@Inject
	private Block userQuizResolving;
	
	public Block getAnsweringQuizBlock() {
		if(partialResult != null) {
			return userQuizResolving;
		} else {
			return userQuizSetup;
		}
	}

	@Inject
	@Path("${quiz.js}/quiz.js")
	private Asset quizJS;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	void onAddScripts() {
		javaScriptSupport.importJavaScriptLibrary(quizJS);
	}
	
//	public Asset[] getScripts() {
//		return new Asset[]{quizJS};
//	}

	@Inject
	private UserSessionState userSessionState;
	
	@Persist
	@Property(write=false)
	private PartialResult partialResult;
	
	@Property
	private Question currentQuestion;

	@Property
	private int currentQuestionIndex;
	
	@Inject
	private ValueEncoderSource encoderSource;
	
	@Property
	private AnswerChoice currentAnswerChoice;
	
	public int getCurrentHumanQuestionIndex() {
		return currentQuestionIndex + 1;
	}
	
	public AnswerChoice getChosenAlternative() {
		// TODO: no funcionara con otras preguntas distintas a multiplce choice
		Long chosenAnswer = partialResult.getAnswerChoiceChosen((MultipleChoiceQuestion)currentQuestion);
		return (chosenAnswer != null && chosenAnswer > 0) ? encoderSource.getValueEncoder(AnswerChoice.class).toValue("" + chosenAnswer) : null;
	}
	
	public void setChosenAlternative(AnswerChoice chosenAlternative) {
		// TODO: no funcionara con otras preguntas distintas a multiplce choice
		partialResult.addChosenAnswer((MultipleChoiceQuestion)currentQuestion, chosenAlternative);
	}
	
	private List<AnswerChoice> answerChoices = new ArrayList<AnswerChoice>();
	
	public List<AnswerChoice> getAnswerChoices() {
		answerChoices.clear();
		MultipleChoiceQuestion multipleChoiceQuestion = (MultipleChoiceQuestion) currentQuestion;
		answerChoices.add(multipleChoiceQuestion.getCorrectAnswer());
		answerChoices.addAll(multipleChoiceQuestion.getIncorrectAnswers());
		return answerChoices;
	}
	
	
	public AnonymousUser getAnonymousUser() {
		if(partialResult != null && partialResult.getAnonymousUser() != null) {
			return partialResult.getAnonymousUser();
		}
		if(anonymousUser == null) {
			anonymousUser = new AnonymousUser();
		}
		return anonymousUser;
	}
	
	public boolean isAnonUser() {
		return userSessionState.getCurrentUser().equals(User.ANONYMOUS);
	}
	
	public boolean isCapableOfAnswerThisQuiz() {
		return userSessionState.isLoggedIn() || quiz.isAllowAnonymousUsers();
	}

	public int getQuestionsQuantity(){
		try {
			return quiz.getSections().get(0).getQuestions().size();
		} catch (Exception e) {
			return 0;
		}
	}
	
	public List<? extends Question> getQuestions() {
		try {
			return quiz.getSections().get(0).getQuestions();
		} catch (Exception e) {
			return Collections.EMPTY_LIST;
		}
	}
	
	public int getAlternativesQuantity(){
		try {
			// TODO: esto tendra que cambiar cuando no sean solo de alternativas
			return ((MultipleChoiceQuizSection)quiz.getSections().get(0)).getAlternativesQuantity();
		} catch (Exception e) {
			return 0;
		}
	}
	
	public String getQuestionsSortOrder() {
		try {
//			return messages.get(quiz.getQuestionsSections().get(0).isRandomSort() ? QUESTIONS_RANDOM_SORT : DEFAULT_QUESTIONS_SORT);
			return DEFAULT_QUESTIONS_SORT;
		} catch (Exception e) {
			return messages.get(DEFAULT_QUESTIONS_SORT);
		}
	}
	
	Block onSuccessFromUserQuizSetupInfo() {
		createBasePartialResult();
		
		return getAnsweringQuizBlock();
	}
	
	void onSubmitFromAnswersForm() {
		
	}

	@Override
	public void setQuiz(Quiz quiz) {
		this.quiz = quiz;
	}
	
	private void createBasePartialResult() {
		partialResult = new PartialResult();
		partialResult.setAnonymousUser(anonymousUser);
		partialResult.setQuizId(quiz.getId());
		partialResult.setSeed(SEED_GENERATOR.nextLong());
	}
	
	
	
	public boolean isQuestionsPageBreak() {
		boolean result = currentQuestionIndex > 0 && (currentQuestionIndex+1) % 3 == 0;
		return result;
	}
	
	public String getQuestionsPageBreakContent() {
		return "</ul><ul class=\"quizView\" style=\"display: none;\">";
	}
	
	public String getOtraLink() {
//		javaScriptInjector.getSavingItems().addScript("K12.Quiz.generate();");
		return "otraLink";
	}

}
