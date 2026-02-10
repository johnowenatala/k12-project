/**
 * $Id: ViewResult.java 2896 2011-04-05 13:15:39Z john $
 */
package cl.k12.quiz.pages;

import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.Cached;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.exceptions.IllegalPageArgumentException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.core.util.FormatUtils;
import cl.k12.core.util.SafeCast;
import cl.k12.quiz.model.PrintableResult;
import cl.k12.quiz.model.entities.Answer;
import cl.k12.quiz.model.entities.MultipleChoiceAnswer;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSection;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.QuizSection;
import cl.k12.quiz.model.entities.Result;
import cl.k12.quiz.services.QuizManager;
import cl.k12.quiz.services.impl.MultipleChoiceQuestionManager;

/**
 * @author john
 * por ahora, esta pagina esta explicitamente preparada para
 * solo ver resultados de preguntas de seleccion multiple 
 */
@Import(stylesheet= {"${quiz.css}/quiz.css"}, library= {"${quiz.js}/quiz.js"})
public class ViewResult {
	
	@Inject
	private Messages messages;
	
	@Inject
	private QuizManager quizManager;
	
	@Inject
	private Block correctAnswer, wrongAnswer, omittedAnswer;
	
	@SuppressWarnings("unused")
	@Property
	private Quiz quiz;
	
	@Property
	private PrintableResult printableResult;
	
	private String verificationCode;
	
	@Property(write=false)
	private boolean fullResult;
	
	
	private MultipleChoiceQuestion question;
	
	private MultipleChoiceAnswer answer;
	
	Object onActivate(Result result, String verificationCode) throws IllegalPageArgumentException {
		this.verificationCode = verificationCode;
		String uniqueCode = quizManager.computeUniqueCode(result);
		fullResult = uniqueCode.equals(verificationCode);
		if (fullResult || (uniqueCode.startsWith(verificationCode) && verificationCode.length() >= uniqueCode.length() / 2 )) {
			//o tengo un match perfecto o bien el codigo de verificacion es una parte del codigo completo (al menos la mitad)
			this.printableResult = new PrintableResult(result);
			this.quiz = result.getQuiz();
			return EventReturnConstants.BREAK;
		}
		throw new IllegalPageArgumentException(messages.get("noResult"));
	}
	
	Object onActivate() throws IllegalPageArgumentException {
		throw new IllegalPageArgumentException(messages.get("noResult"));
	}

	Object onPassivate() {
		return new Object[] {getResult(),verificationCode};
	}
	
	@Cached
	public Result getResult() {
		return printableResult.getResult();
	}
	
	public String getFinishDate() {
		return messages.format("finished-At",  
				FormatUtils.getDateTimeFormat().format(printableResult.getFinishDate())
						);
	}
	
	@Cached
	public List<MultipleChoiceQuestion> getQuestions() throws ResourceException {
		if (!fullResult) {
			return Collections.emptyList();
		}
		Result result = getResult();
		for (@SuppressWarnings("rawtypes") QuizSection qs : result.getSectionResults().keySet()) {
			if (SafeCast.is(qs, MultipleChoiceQuizSection.class)) {
				MultipleChoiceQuizSection mcqs = SafeCast.cast(qs);
				return mcqs.getQuestions();
			}
		}
		throw new ResourceException(messages.get("wrongResult"));
	}
	
	/**
	 * @return the question
	 */
	public MultipleChoiceQuestion getQuestion() {
		return question;
	}
	/**
	 * @param question the question to set
	 */
	@SuppressWarnings("rawtypes")
	public void setQuestion(MultipleChoiceQuestion question) {
		this.question = question;
		answer = SafeCast.cast((Answer)getResult().getQuestionResults().get(question));
	}
	
	
	public Object getAnswerBlock() {
		if (MultipleChoiceQuestionManager.isCorrect(answer)) {
			return correctAnswer;
		}
		if (MultipleChoiceQuestionManager.isOmitted(answer)) {
			return omittedAnswer;
		}
		return wrongAnswer;
	}
	
	public boolean isCorrect() {
		return MultipleChoiceQuestionManager.isCorrect(answer);
	}
	
	public String getCorrectAnswer() {
		return question.getCorrectAnswer().getText();
	}
	
	public String getAnswer() {
		return answer.getAnswerChoice().getText();
	}
//	public boolean isCorrect() {
//		Answer<?> answer = getResult().getQuestionResults().get(question);
//		return MultipleChoiceQuestionManager.isCorrect(answer);
//	}
	public String getSentToMail() {
		return messages.format("sentToMail", printableResult.getEmail());
	}
}

