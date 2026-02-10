package cl.k12.quiz.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.Grade;
import cl.k12.core.model.entities.Subject;
import cl.k12.quiz.model.entities.Unit;

public interface UnitDAO extends GenericDAO<Unit, Integer> {

	/**
	 * Entrega todas las unidades para un curso y asignatura dados
	 * @param grade el curso en cuestion
	 * @param subject la asignatura en cuestion
	 * @return
	 */
	public List<Unit> findFor(Grade grade, Subject subject);
	
}
