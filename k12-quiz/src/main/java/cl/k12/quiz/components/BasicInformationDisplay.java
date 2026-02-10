/**
 * $Id: BasicInformationDisplay.java 2873 2011-03-30 22:30:14Z john $
 */
package cl.k12.quiz.components;

import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.util.SafeCast;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSection;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.QuizSection;

/**
 * @author john
 * 
 */
public class BasicInformationDisplay {

	@Parameter(required = true, allowNull = false)
	private Quiz quiz;

	@Parameter
	@Property(write=false)
	private boolean displayQuestionQuantity = true;
	
	@Inject
	private Messages messages;

	public Quiz getQuiz() {
		return this.quiz;
	}

	public String getWrongsDiscount() {
		int wrongsDiscount = 0;
		for (@SuppressWarnings("rawtypes")
		QuizSection section : quiz.getSections()) {
			if (SafeCast.is(section, MultipleChoiceQuizSection.class)) {
				wrongsDiscount = SafeCast.cast(section, MultipleChoiceQuizSection.class).getWrongsDiscount();
				break;
			}
		}
		if (wrongsDiscount != 0) {
			return messages.format("wrongsDiscount-text", 1.0 / wrongsDiscount, wrongsDiscount);
		}
		return messages.format("wrongsDiscount-empty");
	}
}
