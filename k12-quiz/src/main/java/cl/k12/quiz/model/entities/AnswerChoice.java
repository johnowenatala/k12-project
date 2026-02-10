package cl.k12.quiz.model.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;

import org.apache.tapestry5.beaneditor.Validate;

/**
 * Representa una opción (choice)... pero no de cualquier tipo, sino que de respuesta (answer): {@link AnswerChoice}
 */
@Entity
public class AnswerChoice {
	
	@Id
	@GeneratedValue
	private long id;

	@ManyToOne
	@JoinColumn(insertable=false,updatable=false)
	private MultipleChoiceQuestion question;
	
	@Validate("required")
	@Basic(optional = false)
	private String text;
	
	public long getId() {
		return id;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public MultipleChoiceQuestion getQuestion() {
		return question;
	}

	public void setQuestion(MultipleChoiceQuestion question) {
		this.question = question;
	}
}
