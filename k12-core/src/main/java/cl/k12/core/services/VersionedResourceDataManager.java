package cl.k12.core.services;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.NoSuchVersionException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.VersionedResourceData;

public interface VersionedResourceDataManager {
	
	public void startVersioning(Resource newResource) throws DatabaseException, UnhandleableException;

	public VersionedResourceData get(Resource resource,ResourceVersion version) throws DatabaseException, CantHandleResourceTypeException, ResourceException, NoSuchVersionException;
	
	public boolean hasVersion(long resourceId,ResourceVersion version) throws DatabaseException;

	/**
	 * Borra la version version del recurso resource. Lanza una excepcion si no existe
	 * @param resource
	 * @param version
	 * @throws DatabaseException
	 * @throws CantHandleResourceTypeException 
	 */
	public void delete(Resource resource, ResourceVersion version) throws DatabaseException, CantHandleResourceTypeException, ResourceException;
	
	public void save(Resource resource) throws DatabaseException, CantHandleResourceTypeException, ResourceException;
	
	/**
	 * Esta no es una operacion autocontenida.
	 * Simplemente se cambia la version del VRD que tenga version "from" y se le asigna.
	 * Se asume que existe la version from y que "to" no existe o ya fue borrado con el metodo delete()
	 * version "to"
	 * @param resource
	 * @param from
	 * @param to
	 * @throws DatabaseException
	 */
	public void move(Resource resource, ResourceVersion from, ResourceVersion to) throws DatabaseException;
	
	/**
	 * Esta operación toma la version "from", crea una copia y la copia la guarda como "to".
	 * Esta no es una operacion autocontenida; se asume que existe la version "from" y 
	 * que "to" no existe o ya fue borrado con el metodo delete().
	 * @param resource
	 * @param from
	 * @param to
	 * @throws DatabaseException
	 * @throws CantHandleResourceTypeException
	 * @throws CantHandleEmbeddedResourceTypeException 
	 */
	public void copy(Resource resource, ResourceVersion from, ResourceVersion to) throws DatabaseException, CantHandleResourceTypeException, ResourceException;

	/**
	 * Este metodo asume que newResource es un recurso nuevo sin ninguna informacion de versionamiento.
	 * @param resource
	 * @param newResource
	 * @throws DatabaseException
	 * @throws CantHandleResourceTypeException 
	 * @throws CantHandleEmbeddedResourceTypeException 
	 */
	public void fullCopy(Resource resource, Resource newResource) throws DatabaseException, CantHandleResourceTypeException, ResourceException;
}
