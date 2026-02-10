/**
 * $Id: QuizSectionResult.java 2616 2010-12-27 15:45:16Z john $
 */
package cl.k12.quiz.model.entities;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class QuizSectionResult<T extends Question> {
	
	@Id
	@GeneratedValue
	private long id;
	
	@ManyToOne(optional=false)
	private QuizSection<T> quizSection;
	
	public long getId() {
		return id;
	}
	
	public void setId(long id) {
		this.id = id;
	}
	
	/**
	 * @return the quizSection
	 */
	public QuizSection<T> getQuizSection() {
		return quizSection;
	}
	/**
	 * @param quizSection the quizSection to set
	 */
	public void setQuizSection(QuizSection<T> quizSection) {
		this.quizSection = quizSection;
	}
	
	@Transient
	public abstract double getPartialScore();
}
