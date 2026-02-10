/**
 * $Id: QuizManager.java 2896 2011-04-05 13:15:39Z john $
 */
package cl.k12.quiz.services;

import javax.mail.MessagingException;

import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.quiz.model.entities.Question;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.QuizSection;
import cl.k12.quiz.model.entities.Result;

/**
 * @author raul
 *
 */
public interface QuizManager {

	/**
	 * @param quiz
	 */
	Quiz initialize(Quiz quiz);
	
	/**
	 * Publica la evaluación, con lo que ya no puede ser modificada
	 * @param quiz
	 */
	Quiz publish(Quiz quiz);
	
	/**
	 * Almacena una pregunta.
	 * <strong>Advertencia:</strong> Este metodo no hace commit de la pregunta, por lo que podria ser necesario
	 * un commit posterior.
	 * @param question
	 */
	void saveQuestion(Question question);
	
	/**
	 * Crea una pregunta, pero no la guarda.
	 * @param section
	 * @return
	 */
	Question createQuestion(QuizSection<?> section);
	
	/**
	 * Completa todos los datos de una pregunta recien creada.
	 * <strong>Advertencia:</strong> Este metodo no hace commit de la pregunta, por lo que podria ser necesario
	 * un commit posterior.
	 * @param question
	 */
	void completeNewQuestion(Question question);
	
	void deleteQuestion(Question question);
	
	void deleteQuestion(QuizSection<? extends Question> section, Question question);
	
	Result createResultFor(Quiz quiz, AnonymousUser anonymousUser);

	/**
	 * Corrige una prueba para un resultado dado. Luego actualiza el puntaje y nota del resultado.
	 * <strong>Advertencia:</strong> Este metodo no guarda el resultado, por lo que podria ser necesario
	 * un commit posterior. 
	 * @param result
	 * @see #updateScore(Result) para más detalles de la actualizacion posterior
	 */
	void gradeResult(Result result);
	
	/**
	 * Entrega un codigo unico para un result dado
	 * @param result
	 * @return
	 */
	String computeUniqueCode(Result result);
	
	/**
	 * Actualiza el puntaje y nota del resultado. Ver {@link #calculateQualification(double, double, double, double)}
	 * para ver cómo se realiza el cálculo de la nota.
	 * <strong>Advertencia:</strong> Este metodo no guarda el resultado, por lo que podria ser necesario
	 * un commit posterior.
	 * @param result
	 */
	public void updateScore(Result result);
	
	/**
	 * Actualiza el puntaje y nota del resultado para todos los resultados que actualmente poseen puntaje.
	 * Ver {@link #updateScore(Result)}
	 * @param quiz
	 */
	public void updateAllScoresFor(Quiz quiz);
	
	/**
	 * Calcula la nota con una funcion a tramos:
	 * <dl> 
	 *   <dt>minQualification</dt><dd>para scores menores o iguales a 0</dd>
	 *   <dt>recta de minQualification a 4</dt><dd>para scores entre 0 y el puntaje de aprobación (passRate * maximumScore)</dd>
	 *   <dt>recta de 4 a 7</dt><dd>para scores entre el puntaje de aprobacion y maximumScore</dd>
	 *   <dt>7</dt><dd>para scores igual o superior a maximumScore</dd>
	 * </dl>
	 * @param minQualification nota minima: 1.0, 2.0, etc
	 * @param passRate porcentaje de aprobacion, como 0.5 (50%), 0.6 (60%), etc
	 * @param maximumScore puntaje maximo, como 60
	 * @param score puntaje para la nota, como 37
	 * @return la nota entre minQualification y 7.0
	 */
	double calculateQualification(double minQualification, double passRate, double maximumScore, double score);
	
	/**
	 * Envia un resultado al usuario (real o anonimo) del mismo. El resultado debe haber sido completado.
	 * @param result
	 * @throws IllegalArgumentException Si el resultado no fue completado o si no hay un usuario asociado
	 * @throws MessagingException Si no es posible enviar el correo
	 */
	public void sendResult(final Result result) throws MessagingException ;
	/**
	 * Análogo a {@link #sendResult(Result)}, sólo que el correo se envía al usuario / correo especificado
	 * y no al usuario del resultado.
	 * @param result
	 * @param fullName nombre del destinatario
	 * @param emailAddress correo del destinatario
	 * @throws IllegalArgumentException Si el resultado no fue completado o si el nombre o el correo son nulos o vacios
	 * @throws MessagingException Si no es posible enviar el correo
	 */
	public void sendResult(final Result result, final String fullName, final String emailAddress) throws MessagingException;
}
