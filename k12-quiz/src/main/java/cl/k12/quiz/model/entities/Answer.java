/**
 * $Id: Answer.java 2654 2011-01-04 20:50:36Z john $
 */
package cl.k12.quiz.model.entities;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToOne;

@Entity
@Inheritance(strategy=InheritanceType.JOINED)
public abstract class Answer<T extends Question> {
	
	@Id
	@GeneratedValue
	protected long id;
	
	@ManyToOne(optional=false,targetEntity=Question.class)
	private T question;
	
	private Float qualification;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}
	
	/**
	 * @return the question
	 */
	public T getQuestion() {
		return question;
	}
	/**
	 * @param question the question to set
	 */
	public void setQuestion(T question) {
		this.question = question;
	}

	/**
	 * @return the qualification
	 */
	public Float getQualification() {
		return qualification;
	}
	/**
	 * @param qualification the qualification to set
	 */
	public void setQualification(Float qualification) {
		this.qualification = qualification;
	}
}
