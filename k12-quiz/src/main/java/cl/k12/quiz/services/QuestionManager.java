/**
 * $Id: QuestionManager.java 2654 2011-01-04 20:50:36Z john $
 */
package cl.k12.quiz.services;

import java.util.Map;

import cl.k12.quiz.model.entities.Answer;
import cl.k12.quiz.model.entities.Question;
import cl.k12.quiz.model.entities.QuizSection;
import cl.k12.quiz.model.entities.QuizSectionResult;

/**
 * 
 */
public interface QuestionManager<Q extends Question, QS extends QuizSection<Q>, QSR extends QuizSectionResult<Q>, A extends Answer<Q>> {

	Q createQuestion(QS section);
	
	void deleteQuestion(Q question);

	QSR createQuestionSectionResult(QS quizSection);
	
	A createAnswer(Q question);
	
	
	/**
	 * Califica toda la seccion, resumiendo la calificacion de las preguntas de la seccion.
	 * La calificación es dependiente de la implementación.
	 * @param quizSectionResult
	 */
	public void qualifySectionResult(QSR quizSectionResult, @SuppressWarnings("rawtypes") Map<Question,Answer> answers);
	
	/**
	 * Califica una respuesta. La calificación es dependiente de la implementación,
	 * pero se espera que se setee el campo qualification con un número entre 0.0 y 1.0
	 * dependiendo de cuán correcta esté la respuesta (0.0 nada, 1.0 completamente correcta,
	 * +- algun delta). Otros valores son posibles, dependiendo de la implementación.
	 * @param answer
	 * @return
	 */
	public void qualifyAnswer(A answer);
}
