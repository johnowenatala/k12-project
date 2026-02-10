package cl.k12.core.model.dao;

import java.util.List;

import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.Resource;

public interface EmbeddedResourceDAO extends SitedGenericDAO<EmbeddedResource, Long> {

	public List<EmbeddedResource> findOrphans(Resource resource);
}
