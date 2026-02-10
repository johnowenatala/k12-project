package cl.k12.quiz.dao.impl;

import java.util.List;

import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateDAO;
import cl.k12.quiz.dao.ContentDAO;
import cl.k12.quiz.model.entities.Content;

public class ContentHibernateDAO extends AbstractHibernateDAO<Content, Integer> implements ContentDAO {

	public ContentHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	@Override
	public List<Content> findSimilar(String candidate) {
		String[] words = candidate.split(" ");
		for (int i = 0; i < words.length; i++) {
			words[i] = words[i].trim();
		}
		Criteria criteria = session.createCriteria(Content.class);
		for (String word : words) {
			criteria.add(Restrictions.like("description", word, MatchMode.ANYWHERE));
		}
		criteria.addOrder(Order.desc("useCounter"));
		return criteria.list();
	}

	@Override
	public Content findByDescription(String description) {
		Criteria criteria = session.createCriteria(Content.class);
		criteria.add(Restrictions.eq("description", description));
		return (Content)criteria.uniqueResult();
	}
	
	

}
