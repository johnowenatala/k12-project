package cl.k12.quiz.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.OrderColumn;
import javax.persistence.Transient;

import org.apache.tapestry5.beaneditor.Validate;

import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.model.entities.Grade;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.Subject;
import cl.k12.core.util.SafeCast;
import cl.k12.quiz.model.QuizStatus;

@Entity
public class Quiz extends Resource {

	@Validate("maxLength=150,required")
	@Column(length = 150)
	private String title;

	@Validate("maxLength=1000")
	@Column(length = 1000)
	private String description;

	@Column(columnDefinition = "TEXT")
	private String instructions;

	@Basic(optional = false)
	private boolean allowAnonymousUsers;

	private Short minutesToComplete;

	@Validate("required")
	@ManyToOne
	private Grade grade;

	@Validate("required")
	@ManyToOne
	private Subject subject;

	@ManyToMany
	@OrderBy("description")
	private List<Content> contents = new ArrayList<Content>();

	@Enumerated(EnumType.STRING)
	@Basic(optional = false)
	private QuizStatus status = QuizStatus.CREATED;

	@Basic(optional = false)
	private boolean approved;

	@OneToMany(mappedBy = "quiz", cascade = { CascadeType.ALL }, orphanRemoval = true)
	@OrderColumn(name = "sortOrder")
	// TODO: verificar que este ordenamiento se actualiza aunque sea el otro
	// lado el dueño de la relación
	private List<QuizSection<? extends Question>> sections = new ArrayList<QuizSection<? extends Question>>();

	@Transient
	private static final byte 
	/*
	 * Nota: debe ser un DEMAND_LEVELS_AVAILABLE valido
	 */
		demandLevelDefault = 50,
		minimumQualificationDefault = 2;
	
	public static final Integer[] DEMAND_LEVELS_AVAILABLE = {50,60,70};
	
	private Byte demandLevel;
	@Validate("required,min=0,max=4")
	private Byte minimumQualification;
	@Validate("required,min=0")
	private Byte maximumScore;
	
	// @OneToMany(mappedBy="quiz")
	// @Cascade({CascadeType.DELETE, CascadeType.DELETE_ORPHAN})
	// @OrderBy("date")
	// private Set<Result> results;

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getInstructions() {
		return instructions;
	}

	public void setInstructions(String instructions) {
		this.instructions = instructions;
	}

	public Short getMinutesToComplete() {
		return minutesToComplete;
	}

	public void setMinutesToComplete(Short minutesToComplete) {
		this.minutesToComplete = minutesToComplete;
	}

	public boolean isAllowAnonymousUsers() {
		return allowAnonymousUsers;
	}

	public void setAllowAnonymousUsers(boolean allowAnonymousUsers) {
		this.allowAnonymousUsers = allowAnonymousUsers;
	}

	/**
	 * @return the grade
	 */
	public Grade getGrade() {
		return grade;
	}

	/**
	 * @param grade
	 *            the grade to set
	 */
	public void setGrade(Grade grade) {
		this.grade = grade;
	}

	/**
	 * @return the subject
	 */
	public Subject getSubject() {
		return subject;
	}

	/**
	 * @param subject
	 *            the subject to set
	 */
	public void setSubject(Subject subject) {
		this.subject = subject;
	}

	/**
	 * @return the contents
	 */
	public List<Content> getContents() {
		return contents;
	}

	/**
	 * @return the status
	 */
	public QuizStatus getStatus() {
		return status;
	}

	/**
	 * @param status
	 *            the status to set
	 */
	public void setStatus(QuizStatus status) {
		this.status = status;
	}

	/**
	 * @return the approved
	 */
	public boolean isApproved() {
		return approved;
	}

	/**
	 * @param approved the approved to set
	 */
	public void setApproved(boolean approved) {
		this.approved = approved;
	}
	
	public void addSection(QuizSection<?> section) {
		sections.add(section);
		section.setQuiz(this);
	}

	public List<QuizSection<? extends Question>> getSections() {
		return sections;
	}

	/**
	 * @return the demandLevel
	 */
	public byte getDemandLevel() {
		return or(demandLevel,demandLevelDefault);
	}

	/**
	 * @param demandLevel the demandLevel to set
	 */
	public void setDemandLevel(byte demandLevel) {
		this.demandLevel = zor(demandLevel,demandLevelDefault);
	}

	/**
	 * @return the minimumQualification
	 */
	public byte getMinimumQualification() {
		return or(minimumQualification,minimumQualificationDefault); 
	}

	/**
	 * @param minimumQualification the minimumQualification to set
	 */
	public void setMinimumQualification(byte minimumQualification) {
		this.minimumQualification = zor(minimumQualification,minimumQualificationDefault);
	}

	/**
	 * @return the maximumScore
	 */
	public byte getMaximumScore() {
		return or(maximumScore,getMaximumScoreDefault());
	}

	/**
	 * @param maximumScore the maximumScore to set
	 */
	public void setMaximumScore(byte maximumScore) {
		this.maximumScore = zor(maximumScore,getMaximumScoreDefault());
	}
	@Transient
	private byte getMaximumScoreDefault() {
		int max = 0;
		for (QuizSection<?> section : sections) {
			max += section.getMaximumScore();
		}
		if (max >= Byte.MAX_VALUE) {
			return Byte.MAX_VALUE;
		}
		return (byte)max;
	}

	@Override
	public boolean isVersioned() {
		return false;
	}

	// @OneToMany(mappedBy="quiz")
	// @Cascade({CascadeType.DELETE, CascadeType.DELETE_ORPHAN})
	// @OrderBy("date")
	// private Set<Result> results;

	@Override
	public Object clone() throws CloneNotSupportedException {
		// TODO: esto hay que completarlo
		throw new CloneNotSupportedException();
		// Quiz other = (Quiz) super.clone();
		// return other;
	}

	@Transient
	public int getQuestionsQuantity() {
		int quantity = 0;
		for (QuizSection<?> section : sections) {
			quantity += section.getQuestions().size();
		}
		return quantity;
	}

	@Transient
	public int getAlternativesQuantity() {
		// TODO: esto tendra que cambiar cuando no sean solo de alternativas
		for (@SuppressWarnings("rawtypes") QuizSection section : sections) {
			if (SafeCast.is(section, MultipleChoiceQuizSection.class)) {
				return ((MultipleChoiceQuizSection) section).getAlternativesQuantity();
			}
		}
		throw new K12RuntimeException("There is no spoon (by spoon I mean a section of multiple choice questions)");
	}

	public List<? extends Question> getQuestions() {
		// TODO: esto tendra que cambiar cuando no sean solo de alternativas
		for (QuizSection<?> section : sections) {
			return section.getQuestions();
		}
		throw new K12RuntimeException("There is no spoon (by spoon I mean a section of questions)");
	}

	private final byte or(Byte value, byte valueDefault) {
		return value != null ? value.byteValue() : valueDefault; 
	}
	private final Byte zor(byte value, byte valueDefault) {
		return value != valueDefault ? value : null;
	}
}
