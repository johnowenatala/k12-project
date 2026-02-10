package cl.k12.formbox.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.formbox.dao.DeliveryDataDAO;
import cl.k12.formbox.entities.DeliveryData;

public class DeliveryDataHibernateDAO extends AbstractHibernateSitedDAO<DeliveryData, Long> implements DeliveryDataDAO {

	public DeliveryDataHibernateDAO(Logger logger, Session session) {
		super(logger, session);

	}

}
