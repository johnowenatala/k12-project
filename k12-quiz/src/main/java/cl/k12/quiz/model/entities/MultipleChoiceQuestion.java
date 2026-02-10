package cl.k12.quiz.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;
import javax.persistence.OrderBy;
import javax.persistence.PrimaryKeyJoinColumn;

@Entity
@PrimaryKeyJoinColumn(name = "id")
public class MultipleChoiceQuestion extends Question {

	@OneToOne(optional = false, cascade = CascadeType.ALL, orphanRemoval = true)
	private AnswerChoice correctAnswer;

	@OneToMany(orphanRemoval = true, cascade = CascadeType.ALL)
	@JoinColumn(name="question_id")
	@OrderBy
	private List<AnswerChoice> incorrectAnswers = new ArrayList<AnswerChoice>();

	/**
	 * @return the correctAnswer
	 */
	public AnswerChoice getCorrectAnswer() {
		return correctAnswer;
	}

	/**
	 * @param correctAnswer the correctAnswer to set
	 */
	public void setCorrectAnswer(AnswerChoice correctAnswer) {
		this.correctAnswer = correctAnswer;
	}

	/**
	 * @return the incorrectAnswers
	 */
	public List<AnswerChoice> getIncorrectAnswers() {
		return incorrectAnswers;
	}
	
	public void addIncorrectChoice(AnswerChoice answerChoice) {
		incorrectAnswers.add(answerChoice);
		answerChoice.setQuestion(this);
	}

}
