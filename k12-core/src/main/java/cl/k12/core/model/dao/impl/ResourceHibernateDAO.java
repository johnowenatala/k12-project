package cl.k12.core.model.dao.impl;

import java.util.Date;
import java.util.List;

import org.chenillekit.hibernate.utils.QueryParameter;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.dao.ResourceDAO;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;

public final class ResourceHibernateDAO extends
		AbstractHibernateSitedDAO<Resource, Long> implements ResourceDAO {

	public ResourceHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	/**
	 * Entrega una lista de folders que contienen recursos de cierto tipo.
	 * //TODO: probar este método antes de usarlo (probablemente cuando se haga copiar/mover recursos
	 * @param where Carpeta desde la cual se comienza a buscar
	 * @param types Filtro de tipos. Si es null o lista vacía, no se filtra por tipos los contenidos de Folder
	 * @param includeAllSubFoldersFromWhereInclusive si es true, se incluyen TODOS los folders, incluso el pasado como parámetro where.
	 */
	public List<Resource> listFoldersContaining(Folder where,
			List<ResourceType> types, boolean includeAllSubFoldersFromWhereInclusive) {
		if (includeAllSubFoldersFromWhereInclusive) {
			if (types != null && types.size() > 0) {
				List<Resource> resources = findByQuery(
						"SELECT (ri.index.resource) "
								+ "FROM ResourceIndex AS ri "
								+ "WHERE (ri.index.ancestor = :where OR ri.index.resource = :where)"
								+ "AND ri.index.resource IN (SELECT ri2.index.ancestor FROM ResourceIndex AS ri2 WHERE ri2.index.resource.type IN (:types))",
						new QueryParameter("where", where), 
						new QueryParameter("types", types));
//				List<Resource> anotherResources = findByQuery(
//						"select distinct(ri3.index.ancestor)"
//								+ " FROM ResourceIndex as ri3"
//								+ " WHERE ri3.index.ancestor = :where"
//								+ " AND ri3.index.resource.type IN (:types)",
//						new QueryParameter("where", where), 
//						new QueryParameter("types", types));
//				resources.addAll(anotherResources);
				return resources;

			} else {
				List<Resource> resources = findByQuery(
						"SELECT (ri.index.resource) "
								+ "FROM ResourceIndex AS ri "
								+ "WHERE (ri.index.ancestor = :where OR ri.index.resource = :where)"
								+ "AND ri.index.resource IN (SELECT ri2.index.ancestor FROM ResourceIndex AS ri2)",
						new QueryParameter("where", where));
//				List<Resource> anotherResources = findByQuery(
//						"select distinct(ri3.index.ancestor) FROM ResourceIndex as ri3 WHERE ri3.index.ancestor = :where",
//						new QueryParameter("where", where));
//				resources.addAll(anotherResources);
				return resources;
			}
		} else {
			if (types != null && types.size() > 0) {
				return findByQuery(
						"SELECT (ri.index.resource) "
								+ "FROM ResourceIndex AS ri "
								+ "WHERE (ri.index.resource.parent = :where)"
								+ "AND ri.index.resource IN (SELECT ri2.index.ancestor FROM ResourceIndex AS ri2 WHERE ri2.index.resource.type IN (:types))",
						new QueryParameter("where", where), 
						new QueryParameter("types", types));
			} else {
				return findByQuery(
						"SELECT (ri.index.resource) "
								+ "FROM ResourceIndex AS ri "
								+ "WHERE (ri.index.resource.parent = :where)"
								+ "AND ri.index.resource IN (SELECT ri2.index.ancestor FROM ResourceIndex AS ri2)",
						new QueryParameter("where", where));
			}
		}
	}

	public List<Resource> listResources(Folder parentFolder,
			List<ResourceType> types, boolean includeSubfolders) {
		if (includeSubfolders) {
			// incluyendo subfolders
			if (types != null && types.size() > 0) {
				// con filtro de tipos
				return findByQuery("SELECT ri.index.resource "
						+ "FROM ResourceIndex AS ri "
						+ "WHERE ri.index.ancestor = :parent "
						+ "AND ri.index.resource.type IN (:types) "
						+ "ORDER BY ri.index.resource.name",
						new QueryParameter("parent", parentFolder),
						new QueryParameter("types", types));
			} else {
				// sin filtro de tipos
				return findByQuery("SELECT ri.index.resource "
						+ "FROM ResourceIndex as ri "
						+ "WHERE ri.index.ancestor = :parent "
						+ "ORDER BY ri.index.resource.name",
						new QueryParameter("parent", parentFolder));
			}
		} else {
			// sin incluir subfolders
			if (types != null && types.size() > 0) {
				// con filtro de tipos
				return findByQuery("SELECT distinct(ri.index.resource) "
						+ "FROM ResourceIndex as ri "
						+ "WHERE ri.index.resource.parent = :parent "
						+ "AND ri.index.resource.type in (:types) "
						+ "ORDER BY ri.index.resource.name",
						new QueryParameter("parent", parentFolder),
						new QueryParameter("types", types));
			} else {
				// sin filtro de tipos
				return findByQuery("SELECT distinct(ri.index.resource) "
						+ "FROM ResourceIndex as ri "
						+ "WHERE ri.index.resource.parent = :parent "
						+ "ORDER BY ri.index.resource.name",
						new QueryParameter("parent", parentFolder));
			}
		}
	}
	
	@Override
	public Resource doSave(Resource resource) {
		resource.setLastModified(new Date());
		if (!resource.isVersioned()) {
			resource.setPublishedDate(new Date());
		}
		return super.doSave(resource);
	}

}
