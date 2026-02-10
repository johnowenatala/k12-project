package cl.k12.docrequest.model.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.docrequest.model.RequestState;
import cl.k12.docrequest.model.entities.DocRequest;
import cl.k12.docrequest.model.entities.DocRequestType;

public interface DocRequestDAO extends GenericDAO<DocRequest, Long> {

	/**
	 * Lista de los DocRequests generados por un usuario en un sitio
	 * 
	 * @param user
	 *            El usuario del cual se van a buscar los DocRequests.
	 * @param site
	 *            El sitio desde donde se generaron los DocRequests.
	 * @param documentType
	 *            El tipo de documento solicitado
	 * @param requestState
	 *            El estado (uno de los {@link RequestState}.
	 * @param startIndex
	 * @param endIndex
	 * @return
	 */
	List<DocRequest> getDocRequestsForUser(User user, Site site, DocRequestType documentType,
			RequestState requestState, int startIndex, int endIndex);

	/**
	 * Obtiene, para un {@link Supporter} aquellos {@link DocRequest} que hayan sido solicitados por un {@link User} en
	 * {@link School sitios} del {@link Supporter}.
	 * 
	 * @param supporter
	 * @param userId
	 *            El usuario del que se están buscando sus {@link DocRequest}
	 * @param docRequestType
	 * @param requestState
	 * @param startIndex
	 * @param endIndex
	 * @return
	 */
	List<DocRequest> getDocRequestsForSite(Supporter supporter, Long userId, DocRequestType docRequestType,
			RequestState requestState, int startIndex, int endIndex);

	/**
	 * Cuenta los {@link DocRequest} generados por un {@link User} en un sitio
	 * 
	 * @param user
	 *            El usuario del cual se van a buscar los DocRequests.
	 * @param site
	 *            El sitio desde donde se generaron los DocRequests.
	 * @param docRequestType
	 *            El tipo de documento solicitado
	 * @param requestState
	 *            El estado (uno de los {@link RequestState}.
	 * @return
	 */
	int countDocRequestsForUser(User user, Site site, DocRequestType docRequestType, RequestState requestState);

	/**
	 * Cuenta, para un {@link Supporter}, la cantidad de {@link DocRequest} que se han solicitado, para los criterios
	 * que se pasan como parámetros.
	 * 
	 * @param supporter
	 * @param userId
	 * @param docRequestType
	 * @param requestState
	 * @return
	 */
	int countDocRequestsForSite(Supporter supporter, Long userId, DocRequestType docRequestType, RequestState requestState);

}
