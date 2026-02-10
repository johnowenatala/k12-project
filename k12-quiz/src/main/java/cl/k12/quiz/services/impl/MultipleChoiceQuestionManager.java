/**
 * $Id: MultipleChoiceQuestionManager.java 2895 2011-04-04 20:05:29Z john $
 */
package cl.k12.quiz.services.impl;

import java.util.Map;

import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.impl.Messages;
import cl.k12.quiz.dao.MultipleChoiceQuestionDAO;
import cl.k12.quiz.dao.impl.MultipleChoiceQuestionHibernateDAO;
import cl.k12.quiz.model.entities.Answer;
import cl.k12.quiz.model.entities.AnswerChoice;
import cl.k12.quiz.model.entities.MultipleChoiceAnswer;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSection;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSectionResult;
import cl.k12.quiz.model.entities.Question;
import cl.k12.quiz.services.QuestionManager;

/**
 * 
 */
public class MultipleChoiceQuestionManager implements QuestionManager<MultipleChoiceQuestion, MultipleChoiceQuizSection, MultipleChoiceQuizSectionResult, MultipleChoiceAnswer> {

	
	private LocalizedMessages messages;
	private MultipleChoiceQuestionDAO questionDAO;
	@SuppressWarnings("rawtypes")
	private QuestionManager questionManager;
	
	private static final Float OMIT_VALUE = new Float(-1.0f);
	private static final Float CORRECT_VALUE = new Float(1.0f);
	private static final Float WRONG_VALUE = new Float(0.0f);
	
	/**
	 * @param messages
	 */
	public MultipleChoiceQuestionManager(LocalizedMessages messages, DAOFactory daoFactory, @SuppressWarnings("rawtypes") QuestionManager questionManager) {
		this.messages = messages;
		questionDAO = daoFactory.getGenericDAO(MultipleChoiceQuestionHibernateDAO.class);
		this.questionManager = questionManager;
	}




	/* (non-Javadoc)
	 * @see cl.k12.quiz.services.QuestionInitializer#createQuestion(cl.k12.quiz.model.entities.QuizSection)
	 */
	@Override
	public MultipleChoiceQuestion createQuestion(MultipleChoiceQuizSection section) {
		Messages messages = this.messages.forClass(getClass());
		
		MultipleChoiceQuestion question = new MultipleChoiceQuestion();
		section.getQuestions().add(question);
		AnswerChoice ac = new AnswerChoice();
		ac.setText(messages.get("default-correct"));
		question.setCorrectAnswer(ac);
		String incorrectText = messages.get("default-incorrect");
		for (int i = 1; i < section.getAlternativesQuantity(); i++) {
			ac = new AnswerChoice();
			ac.setText(incorrectText);
			question.addIncorrectChoice(ac);
		}
		return question;
	}

	/* (non-Javadoc)
	 * @see cl.k12.quiz.services.QuestionManager#deleteQuestion(cl.k12.quiz.model.entities.Question)
	 */
	@Override
	public void deleteQuestion(MultipleChoiceQuestion question) {
		//busquemos todas las secciones en que esta
		int cantidad = questionDAO.countSections(question);
		if (cantidad > 0) {
			//hay secciones asociadas, asi que no borramos
			return;
		}
		

		
		//ahora, todos los bancos de preguntas
		//TODO buscar en bancos de preguntas
		
		//no esta en ningun lado, asi que borramos sin remordimiento.
		questionDAO.doDelete(question);
	}

	@Override
	public MultipleChoiceQuizSectionResult createQuestionSectionResult(MultipleChoiceQuizSection quizSection) {
		MultipleChoiceQuizSectionResult quizSectionResult = new MultipleChoiceQuizSectionResult();
		quizSectionResult.setQuizSection(quizSection);
		return quizSectionResult;
	}




	/* (non-Javadoc)
	 * @see cl.k12.quiz.services.QuestionManager#createAnswer(cl.k12.quiz.model.entities.Question)
	 */
	@Override
	public MultipleChoiceAnswer createAnswer(MultipleChoiceQuestion question) {
		MultipleChoiceAnswer answer = new MultipleChoiceAnswer();
		answer.setQuestion(question);
		return answer;
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.quiz.services.QuestionManager#qualifySectionResult(cl.k12.quiz.model.entities.QuizSectionResult)
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	@Override
	public void qualifySectionResult(MultipleChoiceQuizSectionResult sectionResult, Map<Question,Answer> answers) {
		MultipleChoiceQuizSection mcSection = (MultipleChoiceQuizSection)sectionResult.getQuizSection();
		int omitted = 0, wrong = 0, correct = 0;
		for (MultipleChoiceQuestion question : mcSection.getQuestions()) {
			Answer answer = answers.get(question);
			questionManager.qualifyAnswer(answer);
			if (answer == null || isOmitted(answer)) {
				omitted++;
			} else if (isCorrect(answer)) {
				correct++;
			} else {
				wrong++;
			}
		}
		sectionResult.setCorrectAnswers(correct);
		sectionResult.setOmittedAnswers(omitted);
		sectionResult.setWrongAnswers(wrong);
	}
	
	/**
	 * Califica una respuesta con -1.0 si fue omitida, 1.0 si es correcta y 0.0 si esta errada.
	 * @param answer
	 * @return
	 */
	@Override
	public void qualifyAnswer(MultipleChoiceAnswer answer) {
		if (answer == null) {
			return;
		}
		if (answer.getAnswerChoice() == null) {
			answer.setQualification(OMIT_VALUE);
		} else if (answer.getQuestion().getCorrectAnswer().equals(answer.getAnswerChoice())){
			answer.setQualification(CORRECT_VALUE);
		} else {
			answer.setQualification(WRONG_VALUE);
		}
	}
	
	
	public static boolean isOmitted(Answer<?> answer) {
		Float qua = answer.getQualification();
		return qua == null || qua < 0;
	}
	public static boolean isWrong(Answer<?> answer) {
		Float qua = answer.getQualification();
		return qua != null && 0 <= qua && qua < 0.99;
	}
	public static boolean isCorrect(Answer<?> answer) {
		Float qua = answer.getQualification();
		return qua != null && 0.99 <= qua;
	}
}
