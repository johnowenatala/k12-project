package cl.k12.core.model.dao.impl;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Query;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.slf4j.Logger;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.dao.ResourceIndexDAO;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceIndex;

public final class ResourceIndexHibernateDAO extends AbstractHibernateDAO<ResourceIndex,ResourceIndex.Index> implements
		ResourceIndexDAO {

	public ResourceIndexHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	public boolean checkAncestor(Resource resource, Folder ancestor) {
		return !findByCriteria(
				Restrictions.and(
						Restrictions.eq("index.resource", resource), 
						Restrictions.eq("index.ancestor", ancestor))
						).isEmpty();
	}
	
	@SuppressWarnings("unchecked")
	public List<Resource> listAncestors(Resource resource) {
		Query query = session.createQuery("SELECT ri.index.ancestor " +
				"FROM ResourceIndex AS ri " +
				"WHERE ri.index.resource = :resource");
		query.setEntity("resource", resource);
		List<Resource> list = query.list();
		return list;
	}

	@SuppressWarnings("unchecked")
	public List<Resource> listAncestors(long resourceId) {
		Query query = session.createQuery("SELECT ri.index.ancestor " +
				"FROM ResourceIndex AS ri " +
		"WHERE ri.index.resource.id = :resourceId");
		query.setLong("resourceId", resourceId);
		List<Resource> list = query.list();
		//nos aseguramos de entregar una lista, auque sea vacia, pero no null
		return list != null?list:new ArrayList<Resource>();
	}
	
	/**
	 * Se borran las relaciones de los descendientes del recurso con los ancestros del mismo
	 * (es decir, no las relaciones entre los descendientes o relaciones con el recurso), luego
	 * se borran las relaciones entre el recurso y sus antecesores.
	 * Posteriormente se ingresan todas las relaciones entre los descendientes del recurso (incluyendolo)
	 * y los nuevos antecesores del recurso.
	 * @param resource
	 * @throws DatabaseException 
	 */
	public void updateResourceAncestors(Resource resource) throws DatabaseException {
		try {
			 /* 
			  * Primero borramos todas las relaciones (de la tabla A)
			  * de los descendientes de :movingResourceId (join A-B)
			  * pero solo las relaciones con los ancestros de :movingResourceId (join A-C) (es decir,
			  * no las relaciones entre ellos ni con :movingResourceId).
			  * Notese que esto no elimina las relaciones entre :movingResourceId y sus antecesores.
			  * 
			  */
			SQLQuery query = session.createSQLQuery(
					"DELETE A " +
					"FROM ResourceIndex A, ResourceIndex B, ResourceIndex C " +
					"WHERE A.resource_id = B.resource_id " + //join A-B
					"AND A.ancestor_id = C.ancestor_id " + //join A-C
					"AND B.ancestor_id = :movingResourceId " +
					"AND C.resource_id = :movingResourceId ");
			query.setLong("movingResourceId", resource.getId());
			query.executeUpdate();
			/*
			 * Ahora borramos las relaciones entre :movingResourceId y sus antecesores
			 */
			query = session.createSQLQuery(
					"DELETE FROM ResourceIndex " +
					"WHERE resource_id = :movingResourceId ");
			query.setLong("movingResourceId", resource.getId());
			query.executeUpdate();
			session.flush();
			/*
			 * Ahora ingresamos las nuevas relaciones. Los select listan, respectivamente:
			 * -Las relaciones entre los descendientes del recurso y los antecesores del
			 * nuevo padre.
			 * -Las relaciones entre los descendientes del recurso y el nuevo padre
			 * -Las relaciones entre el recurso y los antecesores del nuevo padre
			 * -La relacion entre el recurso y el nuevo padre
			 */
			query = session.createSQLQuery(
					"INSERT INTO ResourceIndex  (ancestor_id, resource_id) " +
					"SELECT A.ancestor_id, B.resource_id " +
					"FROM ResourceIndex A, ResourceIndex B " +
					"WHERE (A.resource_id = :newParentId) " +
					"AND (B.ancestor_id = :movingResourceId) " +
					"UNION " +
					"SELECT :newParentId, B.resource_id " +
					"FROM ResourceIndex B " +
					"WHERE (B.ancestor_id = :movingResourceId) " +
					"UNION " +
					"SELECT A.ancestor_id, :movingResourceId " +
					"FROM ResourceIndex A " +
					"WHERE (A.resource_id = :newParentId) " +
					"UNION " +
					"SELECT :newParentId, :movingResourceId ");
			query.setLong("newParentId", resource.getParent().getId());
			query.setLong("movingResourceId", resource.getId());
			query.executeUpdate();
		} catch (HibernateException e) {
			throw new DatabaseException(e);
		}
	}

	/**
	 * 
	 * @param resource
	 * @throws DatabaseException
	 */
	public void insertResourceIndex(Resource resource) throws DatabaseException {
		try {
			/*
			 * INSERT INTO ResourceIndex  (ancestor_id, resource_id)
			 * -- todos los ancestros del padre
			 * SELECT A.ancestor_id, :resourceId -- el id del recurso que estamos indexando 
			 * FROM ResourceIndex A 
			 * WHERE A.resource_id = :parentId -- el id del padre
			 * -- ademas, la relacion del padre como ancestro
			 * UNION SELECT :parentId , :resourceId --
			 */
			SQLQuery query = session.createSQLQuery(
					"INSERT INTO ResourceIndex  (ancestor_id, resource_id) " +
					"SELECT A.ancestor_id, :resourceId " + //todos los ancestros del padre
					"FROM ResourceIndex A " +
					"WHERE A.resource_id = :parentId " +
					"UNION SELECT :parentId , :resourceId"); //y la relacion del padre como ancestro
			query.setLong("parentId", resource.getParent().getId());
			query.setLong("resourceId", resource.getId());
			query.executeUpdate();
		} catch (HibernateException e) {
			throw new DatabaseException(e);
		}
	}

}
