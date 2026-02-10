package cl.k12.core.model.dao.impl;

import java.io.Serializable;
import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;
import org.hibernate.Criteria;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.criterion.Projections;
import org.slf4j.Logger;

import cl.k12.core.services.DAOFactory;

public abstract class AbstractHibernateDAO<T, ID extends Serializable> extends
		org.chenillekit.hibernate.daos.AbstractHibernateDAO<T, ID> implements GenericDAO<T, ID> {

	protected Session session;
	protected Logger logger;

	public AbstractHibernateDAO(Logger logger, Session session) {
		super(logger, session);
		this.session = session;
		this.logger = logger;
	}

	private DAOFactory parentFactory;

	protected DAOFactory getParentFactory() {
		return parentFactory;
	}

	public final void setParentFactory(DAOFactory parentFactory) {
		this.parentFactory = parentFactory;
	}

	/***
	 * Método para obtener todos los elementos del DAO, paginados.
	 * 
	 * @param startIndex
	 * @param endIndex
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<T> getPaginatedResults(int startIndex, int endIndex) {
		Criteria criteria = getPaginatedCriteria(startIndex, endIndex);

		return criteria.list();

	}

	/***
	 * Esto retorna una Criteria paginada, para después agregarle los filtros que sean necesarios.
	 * 
	 * @param startIndex
	 * @param endIndex
	 * @return
	 */
	protected Criteria getPaginatedCriteria(int startIndex, int endIndex) {
		Criteria criteria = session.createCriteria(getPersistentClass());
		criteria.setFirstResult(startIndex).setMaxResults(endIndex - startIndex + 1);

		return criteria;

	}
	
	/**
	 * Esto retorna el {@link Query} que recibe, pero paginado.
	 * @param query
	 * @param startIndex
	 * @param endIndex
	 * @return
	 */
	protected Query paginateQuery(Query query, int startIndex, int endIndex) {
		return query.setFirstResult(startIndex).setMaxResults(endIndex - startIndex + 1);
	}
	
	/***
	 * Para la paginación, da la cantidad total de resultados de una
	 * <code>Criteria</code>
	 * 
	 * @param criteria
	 * @return
	 */
	protected int getResultSetSize(Criteria criteria) {
		criteria.setProjection(Projections.rowCount());
		Long result = (Long)criteria.uniqueResult();
		return result.intValue();
	}

}
