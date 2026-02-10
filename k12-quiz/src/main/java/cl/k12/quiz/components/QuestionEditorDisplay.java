package cl.k12.quiz.components;

import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.quiz.model.entities.AnswerChoice;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;

public class QuestionEditorDisplay {

	@Parameter
	@Property(write=false)
	private MultipleChoiceQuestion question;

	@SuppressWarnings("unused")
	@Property
	private AnswerChoice currentAnswer;

	@Inject
	private Messages messages;
	
	public String getQuestionComplexity() {
		return messages.get(question.getComplexity().name());
	}

}
