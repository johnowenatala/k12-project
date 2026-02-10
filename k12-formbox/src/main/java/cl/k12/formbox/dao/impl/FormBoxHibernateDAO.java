package cl.k12.formbox.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.formbox.dao.FormBoxDAO;
import cl.k12.formbox.entities.FormBox;

public class FormBoxHibernateDAO extends AbstractHibernateSitedDAO<FormBox, Long> implements
		FormBoxDAO {

	public FormBoxHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
