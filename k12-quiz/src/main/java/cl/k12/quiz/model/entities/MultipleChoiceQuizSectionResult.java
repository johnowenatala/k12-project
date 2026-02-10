/**
 * $Id: MultipleChoiceQuizSectionResult.java 2654 2011-01-04 20:50:36Z john $
 */
package cl.k12.quiz.model.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.PrimaryKeyJoinColumn;
import javax.persistence.Transient;

import cl.k12.core.util.SafeCast;

@Entity
@PrimaryKeyJoinColumn(name = "id")
public class MultipleChoiceQuizSectionResult extends QuizSectionResult<MultipleChoiceQuestion> {

	@Basic(optional=false)
	private int correctAnswers;
	
	@Basic(optional=false)
	private int wrongAnswers;
	
	@Basic(optional=false)
	private int omittedAnswers;

	/**
	 * @return the correctAnswers
	 */
	public int getCorrectAnswers() {
		return correctAnswers;
	}

	/**
	 * @param correctAnswers the correctAnswers to set
	 */
	public void setCorrectAnswers(int correctAnswers) {
		this.correctAnswers = correctAnswers;
	}

	/**
	 * @return the wrongAnswers
	 */
	public int getWrongAnswers() {
		return wrongAnswers;
	}

	/**
	 * @param wrongAnswers the wrongAnswers to set
	 */
	public void setWrongAnswers(int wrongAnswers) {
		this.wrongAnswers = wrongAnswers;
	}

	/**
	 * @return the omittedAnswers
	 */
	public int getOmittedAnswers() {
		return omittedAnswers;
	}

	/**
	 * @param omittedAnswers the omittedAnswers to set
	 */
	public void setOmittedAnswers(int omittedAnswers) {
		this.omittedAnswers = omittedAnswers;
	}

	/* (non-Javadoc)
	 * @see cl.k12.quiz.model.entities.QuizSectionResult#getPartialScore()
	 */
	@Transient
	@Override
	public double getPartialScore() {
		MultipleChoiceQuizSection mcSection = SafeCast.cast(getQuizSection());
		double wrongsDiscount = mcSection.getWrongsDiscount() > 0 ? 1.0 / mcSection.getWrongsDiscount() : 0;
		return getCorrectAnswers() - wrongsDiscount * getWrongAnswers();
	}
}
