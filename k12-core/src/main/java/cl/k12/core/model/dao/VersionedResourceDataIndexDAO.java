package cl.k12.core.model.dao;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.VersionedResourceData;
import cl.k12.core.model.entities.VersionedResourceDataIndex;

public interface VersionedResourceDataIndexDAO extends GenericDAO<VersionedResourceDataIndex, VersionedResourceDataIndex.Index> {

	public boolean hasVersion(long resourceId, ResourceVersion version);
	
	public Resource findResourceFor(VersionedResourceData vrd);

	public Resource findResourceFor(long versionedResourceDataId);
	
}
