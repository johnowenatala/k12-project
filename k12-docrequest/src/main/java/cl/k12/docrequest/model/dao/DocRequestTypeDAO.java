/**
 * $Id$
 */
package cl.k12.docrequest.model.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.docrequest.model.entities.DocRequest;
import cl.k12.docrequest.model.entities.DocRequestType;

public interface DocRequestTypeDAO extends GenericDAO<DocRequestType, Long> {

	/**
	 * Retorna los {@link DocRequestType} que un {@link Supporter} permite que
	 * se pidan.
	 * 
	 * @param site
	 * @return
	 */
	List<DocRequestType> getAvailableDocRequestTypes(Supporter supporter);

	/**
	 * Retorna los {@link DocRequestType} que un {@link Supporter} ha creado.
	 * 
	 * @param supporter
	 * @return
	 */
	List<DocRequestType> getDeactivatedDocRequestTypes(Supporter supporter);

	/**
	 * Retorna los {@link DocRequestType} que un {@link Supporter} permite que
	 * se pidan, junto con los {@link DocRequestType} que un {@link User} ha
	 * pedido
	 * 
	 * @param supporter
	 *            El {@link Supporter} que publica los {@link DocRequestType}
	 *            disponibles.
	 * @param site
	 *            El {@link Site sitio} desde donde se hicieron los
	 *            {@link DocRequest}
	 * @param user
	 *            El {@link User usuario} que hizo los {@link DocRequest}
	 * @return
	 */
	List<DocRequestType> getUsedAndAvailableDocRequestTypes(Supporter supporter, Site site, User user);

	/**
	 * Retorna los {@link DocRequestType} que un {@link Supporter} permite que
	 * se pidan, junto con los {@link DocRequestType} que los {@link User Users}
	 * han pedido.
	 * 
	 * @param supporter
	 * @return
	 */
	List<DocRequestType> getUsedAndAvailableDocRequestTypes(Supporter supporter);

	/**
	 * Dado el Id de un {@link DocRequestType}, entrega el DocRequestType
	 * correspondiente.
	 * 
	 * @param documentTypeId
	 * @return
	 */
	DocRequestType getDocRequestType(Long documentTypeId);

	/**
	 * Retorna un {@link DocRequestType} buscando por el nombre y por el
	 * {@link Supporter}, o null si es que este no existe.
	 * 
	 * @param name
	 * @param supporter
	 * @return El {@link DocRequestType} señalado, o null si no existe.
	 */
	DocRequestType getDocRequestType(String name, Supporter supporter);
}
