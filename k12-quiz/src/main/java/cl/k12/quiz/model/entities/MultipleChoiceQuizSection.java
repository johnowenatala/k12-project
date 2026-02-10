/**
 * $Id: MultipleChoiceQuizSection.java 2613 2010-12-24 16:19:10Z john $
 */
package cl.k12.quiz.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.ManyToMany;
import javax.persistence.OrderColumn;
import javax.persistence.PrimaryKeyJoinColumn;

import org.apache.tapestry5.beaneditor.Validate;

@Entity
@PrimaryKeyJoinColumn(name = "id")
public class MultipleChoiceQuizSection extends QuizSection<MultipleChoiceQuestion> {

	public static final int DEFAULT_ALTERNATIVES_QUANTITY = 4;

	@Validate("required,min=3,max=5")
	@Basic(optional = false)
	private byte alternativesQuantity = DEFAULT_ALTERNATIVES_QUANTITY;

	@Validate("required,min=0,max=100")
	private Byte wrongsDiscount = 0;
	
	@ManyToMany
	@OrderColumn(name = "sortOrder")
	private List<MultipleChoiceQuestion> questions = new ArrayList<MultipleChoiceQuestion>();

	public byte getAlternativesQuantity() {
		return alternativesQuantity;
	}

	public void setAlternativesQuantity(byte alternativesQuantity) {
		this.alternativesQuantity = alternativesQuantity;
	}

	@Override
	public List<MultipleChoiceQuestion> getQuestions() {
		return questions;
	}
	
	/**
	 * @return the wrongsDiscount
	 */
	public byte getWrongsDiscount() {
		return wrongsDiscount != null ? wrongsDiscount : 0;
	}
	
	/**
	 * @param wrongsDiscount the wrongsDiscount to set
	 */
	public void setWrongsDiscount(byte wrongsDiscount) {
		this.wrongsDiscount = wrongsDiscount != 0 ? wrongsDiscount : null;
	}

}
