/**
 * $Id: PrintableQuestionResult.java 2985 2011-04-26 20:56:35Z john $
 */
package cl.k12.quiz.model;

import java.util.List;

import org.apache.tapestry5.beaneditor.NonVisual;

import cl.k12.quiz.model.entities.Answer;
import cl.k12.quiz.model.entities.Question;


/**
 * @author john
 *
 */
public class PrintableQuestionResult {

	private Question question;
	private List<Answer<?>> answers;
	private int questionIndex;
	private int correctAnswersCount;
	private int incorrectResponsesCount;
	private int unansweredCount;
	private int total;

	/**
	 * @param question
	 * @param correctAnswersCount
	 * @param incorrectResponsesCount
	 * @param unansweredCount
	 */
	public PrintableQuestionResult(Question question, List<Answer<?>> answers, int questionIndex, int correctAnswersCount, int incorrectResponsesCount, int unansweredCount) {
		this.question = question;
		this.answers = answers;
		this.questionIndex = questionIndex;
		this.correctAnswersCount = correctAnswersCount;
		this.incorrectResponsesCount = incorrectResponsesCount;
		this.unansweredCount = unansweredCount;
		this.total = Math.max(1, correctAnswersCount + incorrectResponsesCount + unansweredCount);
	}

	@NonVisual
	public Question getQuestion() {
		return question;
	}
	
	@NonVisual
	public List<Answer<?>> getAnswers() {
		return answers;
	}
	
	public int getQuestionIndex() {
		return questionIndex;
	}
	
	public String getQuestionText() {
		return question.getPlainText();
	}
	
	public int getCorrectAnswersPercent() {
		return correctAnswersCount * 100 / total;
	}
	public int getIncorrectResponsesPercent() {
		return incorrectResponsesCount * 100 / total;
	}
	public int getUnansweredPercent() {
		return unansweredCount * 100 / total;
	}
	public int getCorrectAnswersCount() {
		return correctAnswersCount;
	}
	public int getIncorrectResponsesCount() {
		return incorrectResponsesCount;
	}
	public int getUnansweredCount() {
		return unansweredCount;
	}
	
}
