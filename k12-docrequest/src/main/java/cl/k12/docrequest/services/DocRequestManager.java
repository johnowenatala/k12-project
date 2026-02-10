package cl.k12.docrequest.services;

import java.util.Date;
import java.util.List;

import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.docrequest.model.RequestState;
import cl.k12.docrequest.model.SelectableDocumentType;
import cl.k12.docrequest.model.entities.DocRequest;
import cl.k12.docrequest.model.entities.DocRequestType;

public interface DocRequestManager {

	/**
	 * Guarda los cambios realizados en un {@link DocRequest}
	 * 
	 * @param docRequest
	 * @param user
	 * @return
	 */
	DocRequest saveDocRequest(DocRequest docRequest, User user);

	/**
	 * Obtiene la lista de {@link DocRequest DocRequests} que ha pedido un
	 * {@link User} en un {@link Site}, del tipo {@link DocRequestType}, que
	 * esté en estado {@link RequestState}
	 * 
	 * @param user
	 * @param site
	 * @param docRequestType
	 * @param requestState
	 * @param startIndex
	 * @param endIndex
	 * @return
	 */
	List<DocRequest> getRequestedDocuments(User user, Site site, DocRequestType docRequestType,
			RequestState requestState, int startIndex, int endIndex);

	/**
	 * Obtiene la lista de {@link DocRequest DocRequests} solicitadas a un
	 * Sostenedor.
	 * 
	 * @param supporter
	 * @param userId
	 * @param docRequestType
	 * @param requestState
	 * @param startIndex
	 * @param endIndex
	 * @return
	 */
	List<DocRequest> getRequestedDocuments(Supporter supporter, Long userId, DocRequestType docRequestType,
			RequestState requestState, int startIndex, int endIndex);

	/**
	 * Obtiene la cantidad de {@link DocRequest DocRequests} que hay con los
	 * criterios que se le pasan de parámetro, cuando es llamado por un usuario
	 * que ha generado {@link DocRequest DocRequests}
	 * 
	 * @param user
	 * @param site
	 * @param docRequestType
	 * @param requestState
	 * @return
	 */
	int countRequestedDocuments(User user, Site site, DocRequestType docRequestType, RequestState requestState);

	/**
	 * Obtiene la cantidad de {@link DocRequest DocRequests} que se han
	 * solicitado a un {@link Supporter sostenedor}, filtrando por los posibles
	 * usuarios, además de tipos de documentos ({@link DocRequest}) y estado de
	 * las solicitudes ({@link RequestState}).
	 * 
	 * @param supporter
	 * @param userId
	 * @param docRequestType
	 * @param requestState
	 * @return
	 */
	int countRequestedDocuments(Supporter supporter, Long userId, DocRequestType docRequestType,
			RequestState requestState);

	/**
	 * Obtiene la lista de {@link DocRequestType} disponibles para un
	 * {@link School}, o para un {@link Supporter}
	 * 
	 * @param site
	 *            El establecimiento del cual se quieren saber los
	 *            {@link DocRequestType} disponibles.
	 * @return
	 */
	List<DocRequestType> getAvailableDocRequestTypes(Site site);

	/**
	 * Obtiene la lista de {@link DocRequestType} que están disponibles en el
	 * sitio, más las usadas por el {@link User}
	 * 
	 * @param site
	 * @param user
	 * @return
	 */
	List<DocRequestType> getUsedAndAvailableDocRequestTypes(Site site, User user);

	/**
	 * Obtiene la lista de nombres de {@link DocRequestType} que están siendo
	 * usados por sitios asociados a un sostenedor.
	 * 
	 * @param supporter
	 * @return
	 */
	List<DocRequestType> getUsedAndAvailableDocRequestTypes(Supporter supporter);

	/**
	 * Obtiene la lista de {@link DocRequestType} creados por un Sostenedor, que
	 * están desactivados.
	 * 
	 * @param supporter
	 *            El sostenedor.
	 * @return
	 */
	List<DocRequestType> getDeactivatedDocRequestTypes(Supporter supporter);

	/**
	 * Crea un nuevo {@link DocRequestType}, inicialmente activo.
	 * 
	 * @param name
	 *            nombre del tipo de documento a solicitar
	 * @param site
	 *            Sitio al cual se le va a agregar el tipo de documento
	 *            disponible.
	 * @return el {@link DocRequestType} creado, o null si no lo creó.
	 */
	DocRequestType createDocRequestType(String name, Supporter supporter);

	/**
	 * Activa un {@link DocRequestType} en un sitio.
	 * 
	 * @param docRequestType
	 */
	void activateDocRequestType(DocRequestType docRequestType);

	/**
	 * Desactiva un {@link DocRequestType} de un sitio
	 * 
	 * @param docRequestType
	 *            El DocRequestType a eliminar
	 * @param thisSite
	 *            El sitio del cual se va a eliminar
	 */
	void deactivateDocRequestType(DocRequestType docRequestType);

	/**
	 * Retorna una lista de usuarios que han hecho solicitudes de documentos
	 * para este {@link Supporter}.
	 * 
	 * @param supporter
	 * @param userPartialText
	 * @return
	 */
	List<User> getUsersRequestingDocs(Supporter supporter, String userPartialText);

	/**
	 * Elimina el docRequest
	 * 
	 * @param docRequest
	 */
	void deleteDocRequest(DocRequest docRequest);

	/**
	 * A partir de la información de un tipo de documento seleccionado, crea un
	 * nuevo {@link DocRequest} y retorna el {@link DocRequest} creado.
	 * 
	 * @param selectableDocumentType
	 * @param creationDate
	 * @param owner
	 * @return DocRequest creado, o null si no hizo nada.
	 */
	DocRequest createDocRequest(SelectableDocumentType selectableDocumentType, Date creationDate, User owner);

	/**
	 * Obtiene la lista de {@link User usuarios} del {@link Supporter} que
	 * tienen permisos para atender solicitudes.
	 * 
	 * @param supporter
	 */
	List<User> getUsersWithPermissions(Supporter supporter);

	/**
	 * Elimina el permiso de un {@link User} en un {@link Supporter} para
	 * atender solicitudes de {@link DocRequest}
	 * 
	 * @param user
	 * @param supporter
	 */
	void removePermission(User user, Supporter supporter);

	/**
	 * Revisa si el {@link User} puede atender {@link DocRequest} en este
	 * {@link Site sitio}. Retorna false si el sitio no es un {@link Supporter}.
	 * 
	 * @param user
	 * @param site
	 * @return
	 */
	boolean canUserProcessRequests(User user, Site site);
	
	/**
	 * Revisa si un {@link User Usuario} puede solicitar {@link DocRequest
	 * documentos} en este {@link Site sitio}.
	 * 
	 * @param user
	 * @param site
	 * @return
	 */
	boolean canUserCreateRequests(User user, Site site);

	/**
	 * Revisa si existe, para un {@link Supporter}, un {@link DocRequestType}
	 * con el nombre que se le está pasando como parámetro.
	 * 
	 * @param name
	 * @param supporter
	 * @return
	 */
	boolean isDocRequestTypeCreated(String name, Supporter supporter);

	/**
	 * Le da permiso a un {@link User} para atender solicitudes de
	 * {@link DocRequest} en un {@link Supporter}
	 * 
	 * @param user
	 * @param supporter
	 */
	void givePermission(User user, Supporter supporter);

	/**
	 * Retorna true si el módulo docrequest está activado para el
	 * {@link Supporter}.
	 * 
	 * @param supporter
	 * @return
	 */
	boolean isActivatedForSupporter(Supporter supporter);

}
