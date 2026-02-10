/**
 * $Id: Result.java 2903 2011-04-05 20:48:46Z john $
 */
package cl.k12.quiz.model.entities;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToOne;
import javax.persistence.MapKey;
import javax.persistence.OneToMany;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.core.model.entities.User;

@Entity
public class Result {

	@Id
	@GeneratedValue
	private long id;

	/**
	 * Este es resultado de la prueba ...
	 */
	@ManyToOne(optional = false)
	private Quiz quiz;
	
	/**
	 * Para el usuario user
	 */
	@ManyToOne
	private User user;
	
	/**
	 * O para un usuario anonimo
	 */
	@ManyToOne(cascade=CascadeType.ALL)
	private AnonymousUser anonymousUser;
	
	/*
	 * Datos del resultado
	 */
	
	@Temporal(TemporalType.TIMESTAMP)
	@Basic(optional=false)
	private Date createdAt;
	
	@Temporal(TemporalType.TIMESTAMP)
	private Date completedAt;
	
	@Basic(optional=false)
	private long seed;

	private Float score;
	
	private Float qualification;

	private Boolean quizClosedAtSubmit;
	
	/*
	 * Que recopila los siguientes datos:
	 */
	
	@SuppressWarnings("rawtypes")
	@OneToMany(cascade=CascadeType.ALL)
	@JoinTable(joinColumns=@JoinColumn(name="result_id"), inverseJoinColumns=@JoinColumn(name="quizSectionResult_id"))
	@MapKey(name="quizSection")
	private Map<QuizSection, QuizSectionResult<? extends Question>> sectionResults = new HashMap<QuizSection, QuizSectionResult<? extends Question>>();
	
	@OneToMany(cascade=CascadeType.ALL)
	@JoinTable(joinColumns=@JoinColumn(name="result_id"), inverseJoinColumns=@JoinColumn(name="answer_id"))
	@MapKey(name="question")
	private Map<Question, Answer<? extends Question>> questionResults = new HashMap<Question,Answer<? extends Question>>();
	

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public Quiz getQuiz() {
		return quiz;
	}

	public void setQuiz(Quiz quiz) {
		this.quiz = quiz;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}
	@Basic(optional=false)

	/**
	 * @return the anonymousUser
	 */
	public AnonymousUser getAnonymousUser() {
		return anonymousUser;
	}

	/**
	 * @param anonymousUser
	 *            the anonymousUser to set
	 */
	public void setAnonymousUser(AnonymousUser anonymousUser) {
		this.anonymousUser = anonymousUser;
	}

	/**
	 * @return the createdAt
	 */
	public Date getCreatedAt() {
		return createdAt;
	}

	/**
	 * @param createdAt
	 *            the createdAt to set
	 */
	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	/**
	 * @return the completedAt
	 */
	public Date getCompletedAt() {
		return completedAt;
	}
	/**
	 * @param completedAt the completedAt to set
	 */
	public void setCompletedAt(Date completedAt) {
		this.completedAt = completedAt;
	}
	/**
	 * @return the seed
	 */
	public long getSeed() {
		return seed;
	}
	/**
	 * @param seed the seed to set
	 */
	public void setSeed(long seed) {
		this.seed = seed;
	}
	
	/**
	 * @return the score. Can be null
	 */
	public Float getScore() {
		return score;
	}

	/**
	 * @param score
	 *            the score to set
	 */
	public void setScore(Float score) {
		this.score = score;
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
	
	/**
	 * @return the quizClosedAtSubmit
	 */
	public boolean isQuizClosedAtSubmit() {
		return quizClosedAtSubmit == null ? false : quizClosedAtSubmit;
	}
	
	/**
	 * @param quizClosedAtSubmit the quizClosedAtSubmit to set
	 */
	public void setQuizClosedAtSubmit(boolean quizClosedAtSubmit) {
		this.quizClosedAtSubmit = quizClosedAtSubmit ? Boolean.TRUE : null;
	}
	
	/**
	 * @return the sectionResults
	 */
	@SuppressWarnings("rawtypes")
	public Map<QuizSection, QuizSectionResult<? extends Question>> getSectionResults() {
		return sectionResults;
	}
	
	/**
	 * @return the questionResults
	 */
	public Map<Question, Answer<? extends Question>> getQuestionResults() {
		return questionResults;
	}
	
}
