/**
 * $Id: PartialResult.java 2531 2010-12-01 20:26:40Z john $
 */
package cl.k12.quiz.model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.quiz.model.entities.AnswerChoice;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;

/**
 * @deprecated
 */
@Deprecated
public class PartialResult implements Serializable {

	private static final long serialVersionUID = -4019387194888762919L;

	/**
	 * El usuario anónimo que está respondiendo la evaluación. Si es null,
	 * entonces implica que se está usando el usuario actualmente logueado.
	 */
	private AnonymousUser anonymousUser;

	/**
	 * Semilla generada al momento de iniciar la prueba, que será la base para
	 * los ordenamientos aleatorios dentro de la prueba.
	 */
	private long seed;

	/**
	 * La prueba que se está actualmente resolviendo. Si se ve otra prueba
	 * mientras se está resolviendo esta, entonces se redirigirá a la que se
	 * está resolviendo.
	 */
	private long quizId;
	
	/**
	 * Mapa con las respuestas elegidas, indexado por la pregunta, y con la respuesta en el value
	 */
	private Map<Long, Long> chosenAnswers = new HashMap<Long, Long>();

	/**
	 * @return the anonymousUser
	 */
	public AnonymousUser getAnonymousUser() {
		return anonymousUser;
	}

	/**
	 * @param anonymousUser the anonymousUser to set
	 */
	public void setAnonymousUser(AnonymousUser anonymousUser) {
		this.anonymousUser = anonymousUser;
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
	 * @return the quizId
	 */
	public long getQuizId() {
		return quizId;
	}

	/**
	 * @param quizId the quizId to set
	 */
	public void setQuizId(long quizId) {
		this.quizId = quizId;
	}
	
	/**
	 * 
	 * @param question
	 * @param choice
	 * @return true si se agrego una respuesta elegida, false si no se agrego
	 */
	public boolean addChosenAnswer(MultipleChoiceQuestion question, AnswerChoice choice) {
		if(question != null && choice != null) {
			chosenAnswers.put(question.getId(), choice.getId());
			return true;
		}
		return false;
	}
	
	public Long getAnswerChoiceChosen(MultipleChoiceQuestion question) {
		if(question == null) {
			return null;
		}
		return chosenAnswers.get(question.getId());
	}
	
}
