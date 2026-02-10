package cl.k12.quiz.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.Result;

public interface QuizResultDAO extends GenericDAO<Result, Long> {

	/**
	 * Entrega todos los resultados que han sido completados para una prueba dada
	 * @param quiz
	 * @return
	 */
	public List<Result> findFor(Quiz quiz);
	
	/**
	 * Como {@link #findFor(Quiz)} pero paginado
	 * @param quiz
	 * @param startIndex
	 * @param endIndex
	 * @return
	 */
	public List<Result> findFor(Quiz quiz,int startIndex, int endIndex);
	
	/**
	 * Cuenta los resultados que entregaria {@link #findFor(Quiz)}
	 * @param quiz
	 * @return
	 */
	public int countResultsFor(Quiz quiz);
}
