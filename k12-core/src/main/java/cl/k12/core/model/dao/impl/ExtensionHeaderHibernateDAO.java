package cl.k12.core.model.dao.impl;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.model.dao.ExtensionHeaderDAO;
import cl.k12.core.model.entities.ExtensionHeader;

public class ExtensionHeaderHibernateDAO extends AbstractHibernateDAO<ExtensionHeader, Integer> implements ExtensionHeaderDAO {
	
	public ExtensionHeaderHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	public ExtensionHeader findBy(String name, short version) {
		List<ExtensionHeader> extensionInfos = findByCriteria(
				Restrictions.and(
						Restrictions.eq("name", name), 
						Restrictions.eq("version", version)));
		return extensionInfos.isEmpty()?null:extensionInfos.get(0);
	}
}
