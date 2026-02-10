package cl.k12.contactform.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.contactform.dao.ContactFormDAO;
import cl.k12.contactform.entities.ContactForm;

public class ContactFormHibernateDAO extends AbstractHibernateSitedDAO<ContactForm, Long> implements
		ContactFormDAO {

	public ContactFormHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

}
