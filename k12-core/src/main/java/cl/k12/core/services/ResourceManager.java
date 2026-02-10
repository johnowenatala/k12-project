package cl.k12.core.services;

import java.util.List;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.ResourceNameAlreadyPresentException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;

public interface ResourceManager {

	//TODO: rollback para restaurar una version LAST (o CURRENT)
	
	public static final class ValidName {
		
		public static final String allowedCharactersGroupRegex="\\w \\.\\-áéíóúÁÉÍÓÚñÑ°";
		
		public static boolean isAllowedChar(char c) {
			if ( ('a' <= c && c <= 'z') || ('A' <= c && c <= 'Z') || ('0' <= c && c <= '9') || c == '_') { //equivalente a \\w
				return true;
			}
			switch(c) {
			case ' ':
			case '.':
			case '-':
			case 'á':
			case 'é':
			case 'í':
			case 'ó':
			case 'ú':
			case 'Á':
			case 'É':
			case 'Í':
			case 'Ó':
			case 'Ú':
			case 'ñ':
			case 'Ñ':
			case '°':
				return true;
			}
			return false;
		}

		private ValidName() {
		}
	}
	
	
	/**
	 * Crea un nuevo recurso, (al retornar, ya esta guardado en base de datos)
	 * @param type tipo
	 * @param where donde
	 * @return
	 * @throws UnhandleableException
	 * @throws DatabaseException
	 */
    //@CommitAfter
	public Resource createNew(ResourceType type,Folder where) throws UnhandleableException, DatabaseException;
	
	/**
	 * Siempre entrega el recurso version CURRENT
	 * @throws UnhandleableException cuando no se puede cargar el recurso con la extension supuestamente correcta
	 * @throws DatabaseException 
	 */
    public Resource get(long resourceId) throws UnhandleableException, DatabaseException;
    /**
	 * Siempre entrega el recurso version CURRENT
	 * @throws UnhandleableException cuando no se puede cargar el recurso con la extension supuestamente correcta
	 * @throws DatabaseException 
	 */
    public Resource get(Resource resource) throws UnhandleableException, DatabaseException;

	/**
	 * Entregar version pedida si existe. Si no, se lanza excepcion
	 * @throws UnhandleableException 
	 * @throws DatabaseException 
	 */
    public Resource get(long resourceId, ResourceVersion version) throws UnhandleableException, DatabaseException;
    /**
	 * Entregar version pedida si existe. Si no, se lanza excepcion
	 * @throws UnhandleableException 
	 * @throws DatabaseException 
	 */
    public Resource get(Resource resource, ResourceVersion version) throws UnhandleableException, DatabaseException;
    
	public boolean hasCurrentVersion(long resourceId) throws DatabaseException;
	public boolean hasCurrentVersion(Resource resource) throws DatabaseException;

	public boolean hasLastVersion(long resourceId) throws DatabaseException;	
	public boolean hasLastVersion(Resource resource) throws DatabaseException;
    
	/**
	 * Mueve el recurso a la papelera.
	 * @throws DatabaseException 
	 * @throws UnhandleableException 
	 */
    //@CommitAfter
	public void delete(long resourceId) throws DatabaseException, UnhandleableException;
	/**
	 * Mueve el recurso a la papelera.
	 * @throws DatabaseException 
	 * @throws UnhandleableException 
	 */
	public void delete(Resource resource) throws DatabaseException, UnhandleableException;

	/**
	 * Simplemente guarda como next :D
	 * @throws DatabaseException 
	 * @throws UnhandleableException 
	 */
    //@CommitAfter
	public void save(Resource resource) throws DatabaseException, UnhandleableException;

	/**
	 * si hay last {
	 * 	LAST.delete();
	 * }
	 * si hay current { 
	 * 	LAST <= current
	 * }
	 * Copiar next y asignarlo como current
	 * @throws DatabaseException 
	 * @throws UnhandleableException 
	 */
    //@CommitAfter
	public void publish(long resourceId) throws DatabaseException, UnhandleableException;
	/**
	 * @see #publish(long) 
	 * @throws DatabaseException 
	 * @throws UnhandleableException 
	 */
	public void publish(Resource resource) throws DatabaseException, UnhandleableException;

	/**
	 * Reemplaza la actual version NEXT con otra version. Si version es NEXT, no hará nada. 
	 * Si la otra version es null o el recurso no tiene la version pedida, NEXT se reemplazara
	 * por una nueva version vacía. 
	 * @param resourceId
	 * @param version
	 * @throws DatabaseException
	 * @throws UnhandleableException
	 */
	//@CommitAfter
	public void replaceEditVersionWith(long resourceId, ResourceVersion version) throws DatabaseException, UnhandleableException;
	/**
	 * @see #replaceEditVersionWith(long, ResourceVersion)
	 * @param resource
	 * @param version
	 * @throws DatabaseException
	 * @throws UnhandleableException
	 */
	public void replaceEditVersionWith(Resource resource, ResourceVersion version) throws DatabaseException, UnhandleableException;
	
	/**
	 * cambia el nombre del recurso (DAO)
	 * res.setName(newName)
	 * @throws DatabaseException 
	 */
    //@CommitAfter
	public void rename(Resource resource, String newName) throws DatabaseException;

	/**
	 * mueve el recurso (DAO)
	 * res.setParent(to)
	 * @throws ResourceNameAlreadyPresentException 
	 * @throws DatabaseException 
	 */
    //@CommitAfter
	public void moveTo(Resource resource, Folder to) throws ResourceNameAlreadyPresentException, DatabaseException;

	public void moveTo(long resourceId, long toId) throws ResourceNameAlreadyPresentException, DatabaseException;

	/**
	 * hace una copia identica del recurso y todas sus versiones.
	 * @throws DatabaseException 
	 * @throws UnhandleableException 
	 */
    //@CommitAfter
	public Resource copy(Resource resource, Folder to) throws DatabaseException, UnhandleableException;

	public Resource copy(long resourceId, long toId) throws DatabaseException, UnhandleableException;

	//@CommitAfter
	public void emptyTrash() throws DatabaseException;

	public Resource getAnyVersion(long id);

	public List<Resource> listResources(long parentFolderId, List<ResourceType> types, boolean includeSubfolders);
	public List<Resource> listResources(Folder parentFolder, List<ResourceType> types, boolean includeSubfolders);

	public List<Resource> listFoldersContaining(long whereId, List<ResourceType> types, boolean includeSubfolders);
	public List<Resource> listFoldersContaining(Folder where, List<ResourceType> types, boolean includeSubfolders);
	
}