package cl.k12.news.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.news.dao.NewsDAO;
import cl.k12.news.entities.News;

public class NewsHibernateDAO extends AbstractHibernateSitedDAO<News, Long> implements
		NewsDAO {

	public NewsHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
