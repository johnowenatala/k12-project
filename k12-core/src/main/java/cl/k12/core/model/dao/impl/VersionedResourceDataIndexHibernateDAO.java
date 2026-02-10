package cl.k12.core.model.dao.impl;

import java.util.List;

import org.chenillekit.hibernate.utils.QueryParameter;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.dao.VersionedResourceDataIndexDAO;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.VersionedResourceData;
import cl.k12.core.model.entities.VersionedResourceDataIndex;

public final class VersionedResourceDataIndexHibernateDAO extends AbstractHibernateDAO<VersionedResourceDataIndex,VersionedResourceDataIndex.Index> implements
		VersionedResourceDataIndexDAO {

	public VersionedResourceDataIndexHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	public boolean hasVersion(long resourceId, ResourceVersion version) {
		Long count = (Long)countByQuery("SELECT count(vrdi.versionedResourceData) " +
				"FROM VersionedResourceDataIndex as vrdi " +
				"WHERE vrdi.index.resource.id = :resourceId " +
				"AND vrdi.index.version = :version ", 
				new QueryParameter("resourceId",resourceId),
				new QueryParameter("version",version));
		return count != null && count > 0;
	}
	
	public Resource findResourceFor(VersionedResourceData vrd) {
		return findResourceFor(vrd.getId());
	}
	public Resource findResourceFor(long vrdId) {
		List<VersionedResourceDataIndex> index = findByQuery("FROM VersionedResourceDataIndex as vrdi " +
				"WHERE vrdi.versionedResourceData.id = :vrdId ", new QueryParameter("vrdId",vrdId)); 
		if (index == null || index.isEmpty()) {
			return null;
		}
		return index.get(0).getResource();
	}
}
