/**
 * $Id: DocRequestActivationDAO.java 1943 2010-04-09 22:41:23Z reacuna $
 */
package cl.k12.docrequest.model.dao;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.Supporter;
import cl.k12.docrequest.model.entities.DocRequestActivation;

/**
 * 
 */
public interface DocRequestActivationDAO extends GenericDAO<DocRequestActivation, Integer> {

	/**
	 * Retorna el {@link DocRequestActivation} asociado a un {@link Supporter}.
	 * @param supporter
	 * @return La entidad persistida, o <code>null</code> si no existe.
	 */
	DocRequestActivation retrieveActivation(Supporter supporter);

}
