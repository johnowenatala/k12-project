/**
 * $Id: MultipleChoiceAnswer.java 2531 2010-12-01 20:26:40Z john $
 */
package cl.k12.quiz.model.entities;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;
import javax.persistence.PrimaryKeyJoinColumn;

@Entity
@PrimaryKeyJoinColumn(name="id")
public class MultipleChoiceAnswer extends Answer<MultipleChoiceQuestion> {
	
	@ManyToOne
	private AnswerChoice answerChoice;

	public AnswerChoice getAnswerChoice() {
		return answerChoice;
	}

	public void setAnswerChoice(AnswerChoice answerChoice) {
		this.answerChoice = answerChoice;
	}

}
