/**
 * $Id: DocRequestPermissionDAO.java 1876 2010-03-25 21:33:07Z reacuna $
 */
package cl.k12.docrequest.model.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.docrequest.model.entities.DocRequestPermission;

/**
 * @author reacuna
 * 
 */
public interface DocRequestPermissionDAO extends GenericDAO<DocRequestPermission, Long> {

	/**
	 * Retorna la lista de {@link User usuarios} que tienen permisos en un {@link Supporter} para atender solicitudes.
	 * 
	 * @param supporter
	 * @return
	 */
	List<User> getUsersForSupporter(Supporter supporter);

	/**
	 * Elimina el permiso de un {@link User} para atender solicitudes en un {@link Supporter}.
	 * 
	 * @param user
	 * @param supporter
	 */
	void removeUserPermission(User user, Supporter supporter);

	/**
	 * Retorna el {@link DocRequestPermission} pedido, o null si no existe.
	 * 
	 * @param user
	 * @param supporter
	 * @return
	 */
	DocRequestPermission getDocRequestPermission(User user, Supporter supporter);

	/**
	 * Da el permiso de un {@link User} para atender solicitudes en un {@link Supporter}.
	 * @param user
	 * @param supporter
	 */
	void giveUserPermission(User user, Supporter supporter);

}
