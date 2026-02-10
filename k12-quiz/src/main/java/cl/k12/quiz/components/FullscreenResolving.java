/**
 * $Id: FullscreenResolving.java 3200 2011-09-28 17:55:34Z john $
 */
package cl.k12.quiz.components;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.util.Encrypter;
import cl.k12.core.util.SafeCast;
import cl.k12.quiz.model.QuizStatus;
import cl.k12.quiz.model.entities.AnswerChoice;
import cl.k12.quiz.model.entities.MultipleChoiceAnswer;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;
import cl.k12.quiz.model.entities.Question;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.Result;
import cl.k12.quiz.pages.ViewResult;
import cl.k12.quiz.services.QuestionManager;
import cl.k12.quiz.services.QuizManager;

/**
 * 
 */
public class FullscreenResolving {

	/**
	 * 
	 */
	private static final int QUESTIONS_PER_PAGE = 5;

	private static String FULLQUIZ_DIV_ID = "fullScreenQuiz";

	@Parameter(allowNull = false, defaultPrefix = BindingConstants.PROP, required = true, name = "result")
	private Result resultParam;

	@Property(write = false)
	private Result result;

	@Property(write = false)
	private Quiz quiz;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private ComponentResources componentResources;

	@Property
	private Question currentQuestion;

	@Property
	private int currentQuestionIndex;

	@SuppressWarnings("unused")
	@Property
	private AnswerChoice currentAnswerChoice;

	private List<AnswerChoice> answerChoices = new ArrayList<AnswerChoice>();

	private Map<MultipleChoiceQuestion, MultipleChoiceAnswer> questionsAnswers = new HashMap<MultipleChoiceQuestion, MultipleChoiceAnswer>();

	@SuppressWarnings("rawtypes")
	@Inject
	private QuestionManager questionManager;

	@Inject
	private QuizManager quizManager;

	@Inject
	private PageRenderLinkSource pageRenderLinkSource;

	void onPrepareForSubmit(Result result, String seedhash) {
		if (!Encrypter.SHA256(Long.toString(result.getSeed())).equals(seedhash)) {
			return;
		}
		this.result = result;
		quiz = result.getQuiz();
	}

	void onPrepare() {
		for (Question question : result.getQuiz().getQuestions()) {
			MultipleChoiceQuestion multipleChoiceQuestion = SafeCast.cast(question);
			@SuppressWarnings("unchecked")
			MultipleChoiceAnswer multipleChoiceAnswer = (MultipleChoiceAnswer) questionManager.createAnswer(multipleChoiceQuestion);
			questionsAnswers.put(multipleChoiceQuestion, multipleChoiceAnswer);
		}
	}

	void setupRender() {
		result = resultParam;
		quiz = result.getQuiz();
	}

	void afterRender() {
		JSONObject quizParams = new JSONObject("elementId", FULLQUIZ_DIV_ID, "startDate", String.valueOf(result.getCreatedAt().getTime()),
				"currentTime", String.valueOf(new Date().getTime()));
		if (quiz.getMinutesToComplete() != null && quiz.getMinutesToComplete() > 0) {
			quizParams.put("minutesToComplete", String.valueOf(quiz.getMinutesToComplete()));
		}
		javaScriptSupport.addInitializerCall("takeQuiz", quizParams);
	}

	@CommitAfter
	Object onSuccess() {
		// se envió la prueba completada
		for (Question question : quiz.getQuestions()) {
			MultipleChoiceQuestion multipleChoiceQuestion = (MultipleChoiceQuestion) question;
			MultipleChoiceAnswer answer = questionsAnswers.get(multipleChoiceQuestion);
			// AnswerChoice ac = answer.getAnswerChoice();
			// if (ac != null) {
			result.getQuestionResults().put(multipleChoiceQuestion, answer);
			// }
		}

		if (quiz.getStatus() == QuizStatus.CLOSED) {
			result.setQuizClosedAtSubmit(true);
		}
		result.setCompletedAt(new Date());
		quizManager.gradeResult(result);
		componentResources.triggerEvent("finishQuiz", null, null);
		
		if (!quiz.isApproved()) {
			// solo enviamos el resultado automaticamente en pruebas NO aprobadas
			try {
				quizManager.sendResult(result);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
		String verificationCode = quizManager.computeUniqueCode(result);
		return pageRenderLinkSource.createPageRenderLinkWithContext(ViewResult.class, result, verificationCode.substring(0, verificationCode.length() / 2 + 1));
	}

	public String getSeedHash() {
		return Encrypter.SHA256(Long.toString(result.getSeed()));
	}

	public int getCurrentHumanQuestionIndex() {
		return currentQuestionIndex + 1;
	}

	public MultipleChoiceAnswer getCurrentMultipleChoiceAnswer() {
		// TODO: no funcionara con otras preguntas distintas a multiplce choice
		return questionsAnswers.get(currentQuestion);
	}

	public List<AnswerChoice> getAnswerChoices() {
		MultipleChoiceQuestion multipleChoiceQuestion = (MultipleChoiceQuestion) currentQuestion;
		answerChoices.clear();
		answerChoices.add(multipleChoiceQuestion.getCorrectAnswer());
		answerChoices.addAll(multipleChoiceQuestion.getIncorrectAnswers());
		Random rnd = new Random(result.getSeed() * currentQuestion.getId());
		Collections.shuffle(answerChoices, rnd);
		return answerChoices;
	}

	public boolean isQuestionsPageBreak() {
		boolean result = (currentQuestionIndex + 1) % QUESTIONS_PER_PAGE == 0 && (currentQuestionIndex + 1) < quiz.getQuestionsQuantity();
		return result;
	}

	public String getQuestionsPageBreakContent() {
		return "</ul></div><div style=\"display: none;\" class=\"quizPage\" id=\"quizPage_"
				+ (currentQuestionIndex / QUESTIONS_PER_PAGE + 2)
				+ "\"><ul class=\"quizView\">";
	}

	/**
	 * @return the fULLQUIZ_DIV_ID
	 */
	public String getFullQuizDivId() {
		return FULLQUIZ_DIV_ID;
	}
}
