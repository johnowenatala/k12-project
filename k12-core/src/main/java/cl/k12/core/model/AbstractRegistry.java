package cl.k12.core.model;

import java.util.Collection;
import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;
import org.hibernate.HibernateException;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.impl.DBPopulator;

public abstract class AbstractRegistry<T> {
	
	private GenericDAO<T,Integer> dao;
	
	private DAOFactory factory;
	
	public AbstractRegistry(GenericDAO<T,Integer> dao, DAOFactory factory, DBPopulator dbp) {
		dbp.nullMethod();
		this.factory = factory;
		this.dao = dao;
	}
	
	/**
	 * 
	 * @param sourceSet
	 * @param databaseList
	 * @throws DatabaseException 
	 */
	protected final void synchronize(Collection<T> sourceSet) throws DatabaseException {
		try {
			List<T> databaseList = dao.findAll();
			T databaseElement;
			int databaseElementIndex;
			// revisamos todos los elementos contribuidos
			for (T sourceElement : sourceSet) {
				databaseElementIndex = databaseList.indexOf(sourceElement);
				// si esta en base de datos
				if (databaseElementIndex != -1) {
					//lo sacamos de la lista de base de datos, porque ya esta sincronizado
					databaseElement = databaseList.remove(databaseElementIndex);
				} else {
					//si no esta, lo ingresamos a BD
					databaseElement = dao.doSave(sourceElement);
				}
				// completamos cada elemento con la informacion de la base de datos
				complete(sourceElement,databaseElement);
			}
			// ahora, los elementos de base de datos que siguen en la lista no fueron contribuidos. A borrarlos
			for (T remainingElement : databaseList) {
				dao.doDelete(remainingElement);
			}
		} catch (HibernateException e) {
			factory.rollback();
			throw new DatabaseException(e);
		} catch (RuntimeException e) {
			factory.rollback();
			throw e;
		}
	}
	
	/**
	 * Completa sourceElement con la informacion que sea necesaria
	 * desde databaseElement
	 * @param sourceElement
	 * @param databaseElement
	 */
	abstract protected void complete(T sourceElement, T databaseElement);
}
