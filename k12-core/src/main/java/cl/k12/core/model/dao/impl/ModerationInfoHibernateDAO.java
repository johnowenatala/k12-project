package cl.k12.core.model.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.ModerationInfoDAO;
import cl.k12.core.model.entities.ModerationInfo;
import cl.k12.core.model.entities.ModerationInfo.ModerationInfoIndex;

public final class ModerationInfoHibernateDAO extends AbstractHibernateSitedDAO<ModerationInfo, ModerationInfoIndex> implements ModerationInfoDAO {

	public ModerationInfoHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	@Override
	public ModerationInfo doSave(ModerationInfo entity) {
		if (entity.getSite() == null) {
			entity.setSite(site);
		}
		return super.doSave(entity);
	}
}
