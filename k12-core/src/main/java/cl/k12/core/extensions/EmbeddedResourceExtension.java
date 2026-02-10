package cl.k12.core.extensions;

import java.util.List;

import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.model.EmbeddedResourceExtensionAction;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.Resource;
/**
 * @author John Owen
 * @author Raúl Montes
 */
public interface EmbeddedResourceExtension extends Extension {
	
	/**
	 * Entrega la lista de EmbeddedResourceType que maneja esta extension
	 * @return
	 */
	public List<EmbeddedResourceType> types();
	
	
	/**
	 * Carga la informacion especifica al embeddedResource adecuado.<br />
	 * Es decir, este metodo:
	 * <ul><li>Obtiene el tipo de un embeddedResource. Si no puede manejar ese tipo, lanza una CantHandleEmbeddedResourceTypeException</li>
	 * <li>Carga desde base de dato una instancia de la clase adecuada al tipo obtenido previamente</li>
	 * <li>Copia la informacion del embeddedResource recibido en la instancia cargada de base de datos.
	 * Si la instancia se obtuvo con hibernate, esto se hace automaticamente.</li>
	 * <li>Se retorna la instancia con la informacion propia y la recibida</li></ul>
	 * @param embeddedResource
	 * @return
	 * @throws CantHandleEmbeddedResourceTypeException si esta extension no maneja este tipo de embeddedResource
	 */
	public EmbeddedResource load(EmbeddedResource embeddedResource) throws CantHandleEmbeddedResourceTypeException;
	
	/**
	 * Este método dice si necesita un archivo (en un uploadedFile)
	 * para crearse. Si retorna true, entonces esta extension
	 * esperara como primer parametro opcional un UploadedFile.
	 * @param type
	 * @return
	 */
	public boolean needFileToCreate(EmbeddedResourceType type);
	
	/**
	 * Crea un nuevo EmbeddedResource de la clase correspondiente para el tipo dado.
	 * N&oacute;tese que solo la crea, no la almacena.
	 * Opcionalmente en este metodo se seteara el nombre del recurso recien creado.
	 * @param resource el recurso al cual pertenesera este recurso embebido
	 * @param type el tipo de recurso embebido a crear
	 * @param params parametros opcionales requeridos por cada extension
	 * @return
	 * @throws CantHandleEmbeddedResourceTypeException
	 * @throws K12RuntimeException
	 */
	public EmbeddedResource createNew(Resource resource, EmbeddedResourceType type, Object ... params) throws CantHandleEmbeddedResourceTypeException, K12RuntimeException;
	
	/**
	 * Este metodo entrega una respuesta para una accion y embeddedResource dado
	 * @param action
	 * @param embeddedResource
	 * @return
	 */
	public Object getResponse(EmbeddedResourceExtensionAction action,EmbeddedResource embeddedResource, boolean download, Object... params);
	    	
	/**
	 * Almacena en base de datos lo relacionado con este recurso embebido.
	 * @param embeddedResource
	 * @throws CantHandleEmbeddedResourceTypeException 
	 */
	public void save(EmbeddedResource embeddedResource) throws CantHandleEmbeddedResourceTypeException;
	
	/**
	 * Elimina de forma definitiva toda la informaci&oacute;n relacionada
	 * con este embeddedResource.
	 * @param embeddedResource
	 * @throws UnsupportedOperationException si esta extension no maneja recursos versionados
	 */
	public void delete(EmbeddedResource embeddedResource) throws CantHandleEmbeddedResourceTypeException;
	
}

