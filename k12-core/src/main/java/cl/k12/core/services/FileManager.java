package cl.k12.core.services;

import java.io.InputStream;

import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.entities.Resource;

public interface FileManager {

	public RealFile create(Resource owner, String name,
			InputStream content, String contentType, int size) throws FileTemporarilyUnavailableException;

	@Deprecated
	public RealFile createWithNullOwner(String name,
			InputStream content, String contentType, int size) throws FileTemporarilyUnavailableException;
	
	public RealFile load(Resource owner, long fileId)
			throws AccessNotAllowedException, FileTemporarilyUnavailableException;
	
	@Deprecated
	public RealFile loadWithNullOwner(long fileId)
	throws AccessNotAllowedException, FileTemporarilyUnavailableException;

	public RealFile refresh(RealFile file);
	
	public void delete(Resource owner, RealFile file)
			throws AccessNotAllowedException;
	
	@Deprecated
	public void deleteWithNullOwner(RealFile file)
	throws AccessNotAllowedException;

	public void delete(Resource owner, long fileId)
			throws AccessNotAllowedException;
	
	@Deprecated
	public void deleteWithNullOwner(long fileId)
	throws AccessNotAllowedException;

	public void rename(Resource owner, RealFile file, String newName)
			throws AccessNotAllowedException, FileTemporarilyUnavailableException, FileNotFoundException;
	
	@Deprecated
	public void renameWithNullOwner(RealFile file, String newName)
	throws AccessNotAllowedException, FileTemporarilyUnavailableException, FileNotFoundException;

	public void rename(Resource owner, long fileId, String newName)
			throws AccessNotAllowedException, FileTemporarilyUnavailableException, FileNotFoundException;
	
	@Deprecated
	public void renameWithNullOwner(long fileId, String newName)
	throws AccessNotAllowedException, FileTemporarilyUnavailableException, FileNotFoundException;

	public long copy(Resource owner, long fileId)
		throws AccessNotAllowedException, FileTemporarilyUnavailableException, FileNotFoundException;
	
	@Deprecated
	public long copyWithNullOwner(long fileId)
	throws AccessNotAllowedException, FileTemporarilyUnavailableException, FileNotFoundException;
	
	public RealFile copy(RealFile sourceFile) throws FileTemporarilyUnavailableException, FileNotFoundException;
	
	
	/**
	 * Carga un RealFile transiente y que no puede ser persistido en base de datos y 
	 * que representa a la sombra de un RealFile real que existe en base de datos (por ejemplo,
	 * un thumbnail).
	 * Se recomienda verificar si el archivo efectivamente existe con su metodo exists.
	 * @param prefix
	 * @return
	 * @throws FileTemporarilyUnavailableException si el sistema de archivos no esta disponible
	 * @throws IllegalArgumentException si realfile es nulo o si el prefijo es vacio o nulo
	 */
	public RealFile load(RealFile realFile, String prefix) throws FileTemporarilyUnavailableException, IllegalArgumentException;
	
}