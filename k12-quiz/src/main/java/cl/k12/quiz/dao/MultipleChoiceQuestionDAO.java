package cl.k12.quiz.dao;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.quiz.model.entities.MultipleChoiceQuestion;

public interface MultipleChoiceQuestionDAO extends GenericDAO<MultipleChoiceQuestion, Long> {

	/**
	 * Cuenta el numero de secciones que poseen a esta pregunta
	 * @param question
	 * @return
	 */
	public int countSections(MultipleChoiceQuestion question);
}
