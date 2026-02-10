/**
 * $Id: PrintableResult.java 2916 2011-04-07 17:48:24Z raul $
 */
package cl.k12.quiz.model;

import java.util.Date;

import org.apache.tapestry5.beaneditor.NonVisual;

import cl.k12.core.util.SafeCast;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSectionResult;
import cl.k12.quiz.model.entities.QuizSection;
import cl.k12.quiz.model.entities.QuizSectionResult;
import cl.k12.quiz.model.entities.Result;

/**
 * @author john
 *
 */
public final class PrintableResult {

	private Result result;
	private int correctAnswersCount;
	private int incorrectResponsesCount;
	private int unansweredQuestionsCount;
	private int time;

	/**
	 * @param result
	 */
	public PrintableResult(Result result) {
		this.result = result;
		countResponses();
		setTime();
	}
	
	/**
	 * @return the result
	 */
	@NonVisual
	public Result getResult() {
		return result;
	}
	
	public String getFullname() {
		if (result.getUser() != null) {
			return result.getUser().getCompleteName();
		}
		if (result.getAnonymousUser() != null) {
			return result.getAnonymousUser().getName();
		}
		return null;
	}
	
	@NonVisual
	public String getEmail() {
		if (result.getUser() != null) {
			return result.getUser().getEmail();
		}
		if (result.getAnonymousUser() != null) {
			return result.getAnonymousUser().getEmailAddress();
		}
		return null;
	}
	
	public Date getFinishDate() {
		return result.getCompletedAt();
	}
	private void setTime() {
		time = (int)Math.ceil((result.getCompletedAt().getTime() - result.getCreatedAt().getTime()) / 60000.0);
	}
	public int getTime() {
		return time;
	}
	
	public int getCorrectAnswersCount() {
		return correctAnswersCount;
	}
	public int getIncorrectResponsesCount() {
		return incorrectResponsesCount;
	}
	public int getUnansweredQuestionsCount() {
		return unansweredQuestionsCount;
	}
	public double getScore() {
		return or(result.getScore(),0);
	}
	public double getQualification() {
		return or(result.getQualification(),0);
	}
	
	private final float or(final Float a,final float b) {
		return a != null ? a.floatValue() : b;
	}
	
	@SuppressWarnings("rawtypes")
	private void countResponses() {
		correctAnswersCount = 0;
		incorrectResponsesCount = 0;
		unansweredQuestionsCount = 0;
		for (QuizSection quizSection : result.getQuiz().getSections()) {
			QuizSectionResult quizSectionResult = result.getSectionResults().get(quizSection);
			if (SafeCast.is(quizSectionResult,MultipleChoiceQuizSectionResult.class)) {
				MultipleChoiceQuizSectionResult mcQuizSectionResult = SafeCast.cast(quizSectionResult);
				correctAnswersCount += mcQuizSectionResult.getCorrectAnswers(); 
				incorrectResponsesCount += mcQuizSectionResult.getWrongAnswers(); 
				unansweredQuestionsCount += mcQuizSectionResult.getOmittedAnswers(); 
			}
		}
	}
}
