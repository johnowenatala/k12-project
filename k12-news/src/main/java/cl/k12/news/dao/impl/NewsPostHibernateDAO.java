package cl.k12.news.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.news.dao.NewsPostDAO;
import cl.k12.news.entities.NewsPost;

public class NewsPostHibernateDAO extends AbstractHibernateSitedDAO<NewsPost, Long> implements
		NewsPostDAO {

	public NewsPostHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
