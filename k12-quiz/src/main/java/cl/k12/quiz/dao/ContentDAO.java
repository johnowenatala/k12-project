package cl.k12.quiz.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.quiz.model.entities.Content;

public interface ContentDAO extends GenericDAO<Content, Integer> {

	List<Content> findSimilar(String candidate);
	
	Content findByDescription(String description);
	
}
