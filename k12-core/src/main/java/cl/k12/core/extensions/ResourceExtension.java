package cl.k12.core.extensions;

import java.util.List;

import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.VersionedResourceData;
/**
 * @author John Owen
 * @author Raúl Montes
 */
public interface ResourceExtension extends Extension {

    /**
     * Entrega la lista de ResourceType que maneja esta extension
     * @return
     */
    public List<ResourceType> types();

    /**
     * Carga la informacion especifica al recurso adecuado.<br />
     * Es decir, este metodo:
     * <ul><li>Obtiene el tipo de un resource. Si no puede manejar ese tipo, lanza una CantHandleResourceTypeException</li>
     * <li>Carga desde base de dato una instancia de la clase adecuada al tipo obtenido previamente</li>
     * <li>Copia la informacion del recurso recibido en la instancia cargada de base de datos.
     * Si la instancia se obtuvo con hibernate, esto se hace automaticamente.</li>
     * <li>Se retorna la instancia con la informacion propia y la recibida</li></ul>
     * @param resource
     * @return
	 * @throws CantHandleResourceTypeException si esta extension no maneja este tipo de recursos
     */
    public Resource load(Resource resource) throws CantHandleResourceTypeException, ResourceException;
    
    /**
     * Carga la informacion especifica a la informacion versionada adecuada.<br />
     * Es decir, este metodo:
     * <ul><li>Obtiene el tipo de un resource. Si no puede manejar ese tipo, lanza una CantHandleResourceTypeException</li>
     * <li>Carga desde base de dato una instancia de la clase adecuada al tipo obtenido previamente</li>
     * <li>Copia la informacion del versionedResourceData recibido en la instancia cargada de base de datos.
     * Si la instancia se obtuvo con hibernate, esto se hace automaticamente.</li>
     * <li>Se retorna la instancia con la informacion propia y la recibida</li></ul>
     * @param versionedResourceData
     * @param resource
     * @return
     * @throws CantHandleResourceTypeException
     * @throws CantHandleEmbeddedResourceTypeException 
     */
    public VersionedResourceData load(VersionedResourceData versionedResourceData, Resource resource) throws CantHandleResourceTypeException, ResourceException;

//    /**
//     * Entrega el nombre de la pagina a mostrar para una accion dada.
//     * @param action
//     * @return
//     */
//    public String getPageName(ResourceExtensionAction action);

    /**
     * Este metodo informa el tipo de respuesta que entregara la extension
     * para esta accion con este recurso.
     * @param action
     * @param resource
     * @return
     */
    public ResponseType getResponseType(ResourceExtensionAction action,Resource resource) throws ResourceException; 
    
    /**
     * Este metodo entrega una respuesta para una accion y recurso dado,
     * de acuerdo a lo declarado por el metodo {@link #getResponseType(ResourceExtensionAction, Resource)}
     * @param action
     * @param resource
     * @see #getResponseType(ResourceExtensionAction, Resource)
     * @return
     */
    public Object getResponse(ResourceExtensionAction action,Resource resource) throws ResourceException;
    
    /**
     * Este metodo entrega el titulo de la pagina de respuesta.
     * @param action
     * @param resource
     * @return
     */
    public String getTitle(ResourceExtensionAction action, Resource resource);
    
//    /**
//     * Este metodo le da a la extension la posibilidad de hacer lo que estime
//     * conveniente con la pagina, para una accion dada y un recurso completamente cargado
//     * dado. Por ejemplo, podria inyectarse en la pagina. <br /> 
//     * N&oacute;tese que el recurso entregadoes el completamente cargado previamente 
//     * por el metodo {@link ResourceExtension#load(Resource)}.<br />
//     * Este metodo debe retornar la pagina lista a ser mostrada.
//     * @param action
//     * @param resource
//     * @param page
//     * @return
//     * @see ResourceExtension#load(Resource)
//     */
//    public Object getPageResponse(ResourceExtensionAction action, Resource resource, Object page);
//
//    /**
//     * Este m&eacute;todo es llamado cuando la extension declara tener una respuesta binaria (StreamResponse)
//     * con el metodo {@link #isStreamResponse(ResourceExtensionAction)} para obtener dicha respuesta.
//     * @param action
//     * @param resource
//     * @return
//     * @see #isStreamResponse(ResourceExtensionAction)
//     */
//    public StreamResponse getStreamResponse(ResourceExtensionAction action, Resource resource);
//
//    /**
//     * Retorna true si para la accion dada esta extension desea responder con un binario (StreamResponse)
//     * @param action
//     * @return
//     */
//    public boolean isStreamResponse(ResourceExtensionAction action, Resource resource);

    /**
     * Almacena en base de datos lo relacionado con este recurso.
     * @param resource
     * @throws CantHandleResourceTypeException 
     */
    public void save(Resource resource) throws CantHandleResourceTypeException, ResourceException;
    
    /**
     * Almacena en base de datos lo relacionado con este versionedResourceData.
     * @param versionedResourceData
     * @param resource
	 * @throws UnsupportedOperationException si esta extension no maneja recursos versionados
     * @throws CantHandleEmbeddedResourceTypeException 
     */
    public void save(VersionedResourceData versionedResourceData, Resource resource) throws UnsupportedOperationException, CantHandleResourceTypeException, ResourceException;
    
	/**
	 * TODO: Esto solo es para el borrado real y definitivo
	 * @param resource
	 */
    public void delete(Resource resource) throws ResourceException;

    /**
     * Elimina de forma definitiva toda la informaci&oacute;n relacionada
     * con este versionedResourceData.
     * @param versionedResourceData
	 * @throws UnsupportedOperationException si esta extension no maneja recursos versionados
     */
    public void delete(VersionedResourceData versionedResourceData, Resource resource) throws UnsupportedOperationException, CantHandleResourceTypeException, ResourceException;
    
    /**
     * Crea un nuevo Resource de la clase correspondiente para el tipo dado.
     * N&oacute;tese que solo la crea, no la almacena.
     * Opcionalmente en este metodo se seteara el nombre del recurso recien creado.
     * @param type
     * @return
	 * @throws CantHandleResourceTypeException si esta extension no maneja este tipo de recursos
     */
	public Resource createNew(ResourceType type) throws CantHandleResourceTypeException, ResourceException;
	
	/**
	 * Crea un nuevo versionedResourceData para el recurso dado.
     * N&oacute;tese que solo la crea, no la almacena.
	 * @param resource
	 * @return
	 * @throws UnsupportedOperationException si esta extension no maneja recursos versionados
	 * @throws CantHandleResourceTypeException si esta extension no maneja este tipo de recursos
	 */
	public VersionedResourceData createNew(Resource resource) throws UnsupportedOperationException, CantHandleResourceTypeException, ResourceException;

}

