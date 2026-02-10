package cl.k12.quiz.model.entities;

import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.apache.tapestry5.beaneditor.Validate;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class QuizSection<T extends Question> { // ex-QuestionsSection

	@Id
	@GeneratedValue
	private long id;

	@Validate("maxLength=150")
	@Column(length = 150)
	private String title = "";

	@Column(columnDefinition = "TEXT")
	private String instructions;

	@SuppressWarnings("unused")
	@Column(columnDefinition = "SMALLINT", nullable = false)
	private short sortOrder;

	@ManyToOne(optional = false)
	private Quiz quiz;

	public abstract List<T> getQuestions();

	public long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getInstructions() {
		return instructions;
	}

	public void setInstructions(String instructions) {
		this.instructions = instructions;
	}

	public Quiz getQuiz() {
		return quiz;
	}

	public void setQuiz(Quiz quiz) {
		this.quiz = quiz;
	}

	/**
	 * Entrega el puntaje maximo de esta seccion. Por defecto, esto es el numero de 
	 * preguntas de la seccion (cada pregunta 1 punto).
	 * Subclases de QuizSection podrian sobreescribir esto.
	 * @return el puntaje maximo de esta seccion
	 */
	@Transient
	public int getMaximumScore() {
		return getQuestions().size();
	}
}
