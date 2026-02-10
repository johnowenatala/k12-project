package cl.k12.core.services.impl;

import java.io.File;
import java.io.InputStream;
import java.util.Date;

import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.annotations.Symbol;

import cl.k12.commons.error.ErrorReporter;
import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.ShadowRealFile;
import cl.k12.core.model.dao.FileDAO;
import cl.k12.core.model.entities.RealFileImpl;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.FileManager;
import cl.k12.core.util.SymbolConstants;


public class FileManagerImpl implements FileManager {

	private DAOFactory factory;
	private String fileLocation;
	private String verificationFile;
    private ErrorReporter errorReporter;

	public FileManagerImpl(DAOFactory factory, 
			ErrorReporter errorReporter,
			@Inject @Symbol(SymbolConstants.FILES_LOCATION) String fileLocation,
			@Inject @Symbol(SymbolConstants.MOUNT_VERIFICATION_FILE) String verificationFile
			) {
		this.factory = factory;
		this.errorReporter = errorReporter;
		this.fileLocation = fileLocation;
		this.verificationFile = verificationFile;
		RealFile.setFileLocation(fileLocation);
	}

    public RealFile create(Resource owner, String name, InputStream content, String contentType, int size) throws FileTemporarilyUnavailableException {
    	assertFileSystemAvailable();
    	RealFileImpl newFile = new RealFileImpl();
    	newFile.setOwner(owner);
    	try {
			newFile.setName(name);
		} catch (FileNotFoundException imposibleIsNothing) {
			// this cannot happen
		}
    	newFile.setContentType(contentType);
    	getDAO().doSave(newFile);
    	factory.flush();
    	newFile.setContent(content, size);
    	return newFile;
    }
    
    public RealFile load(Resource owner, long fileId) throws AccessNotAllowedException, FileTemporarilyUnavailableException {
    	assertFileSystemAvailable();
    	RealFile file = uncheckedLoad(fileId);
    	checkAccess(owner, file);
    	return file;
    }
    
    public RealFile refresh(RealFile file) {
    	return getDAO().doRefresh((RealFileImpl)file);
    }
    
    public void delete (Resource owner, RealFile file) throws AccessNotAllowedException {
    	//assertFileSystemAvailable();
    	checkAccess(owner, file);
    	getDAO().doDelete((RealFileImpl)file);
    	//file.delete();
    }
    
    public void delete (Resource owner, long fileId) throws AccessNotAllowedException {
    	delete(owner,uncheckedLoad(fileId));
    }
    
    public void rename (Resource owner, RealFile file, String newName ) throws AccessNotAllowedException, FileTemporarilyUnavailableException, FileNotFoundException {
    	assertFileSystemAvailable();
    	checkAccess(owner, file);
    	((RealFileImpl)file).setName(newName);
    	getDAO().doSave((RealFileImpl)file);
    }
    
    public void rename (Resource owner, long fileId, String newName ) throws AccessNotAllowedException, FileTemporarilyUnavailableException, FileNotFoundException {
    	rename(owner, uncheckedLoad(fileId), newName);
    }
    
    public long copy(Resource owner, long fileId) throws AccessNotAllowedException, FileTemporarilyUnavailableException, FileNotFoundException {
    	return copy(load(owner,fileId)).getId();
    }
    
    public RealFile copy(RealFile sourceFile) throws FileTemporarilyUnavailableException, FileNotFoundException {
    	assertFileSystemAvailable();
   		return create(sourceFile.getOwner(), sourceFile.getName(), sourceFile.getContent(), sourceFile.getContentType(), (int)sourceFile.getSize());
    }
    
    private RealFileImpl uncheckedLoad(long id) {
    	return getDAO().doRetrieve(id, false);
    }
    
    private FileDAO getDAO() {
    	return factory.getFileDAO();
    }
    
    private void checkAccess(Resource owner, RealFile file) throws AccessNotAllowedException {
    	if(file.getOwner() == null) {
    		return;
    	}
    	if (!file.getOwner().equals(owner)) {
    		throw new AccessNotAllowedException("File does not belong to given resource");
    	}
    	if (!(file instanceof RealFileImpl)) {
    		throw new AccessNotAllowedException("Unhandleable kind of File (expecting "+RealFileImpl.class.getCanonicalName()+")");
    	}
    }
    
    private static long lastDate = 0;
    private static final long timeDiffToReport = 300000; // 5 min
    
    private void assertFileSystemAvailable() throws FileTemporarilyUnavailableException {
    	File file = new File(fileLocation + "/" + verificationFile);
    	if (!file.isFile()) {
    		Date currDate = new Date();
    		if (currDate.getTime() - lastDate > timeDiffToReport) {
    			lastDate = currDate.getTime();
    			errorReporter.report("El sistema de archivos no esta montado!",currDate);
    		}
    		throw new FileTemporarilyUnavailableException();
    	}
    }

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FileManager#copyWithNullOwner(long)
	 */
	@Override
	public long copyWithNullOwner(long fileId) throws AccessNotAllowedException, FileTemporarilyUnavailableException,
			FileNotFoundException {
		return copy(null, fileId);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FileManager#createWithNullOwner(java.lang.String, java.io.InputStream, java.lang.String, int)
	 */
	@Override
	public RealFile createWithNullOwner(String name, InputStream content, String contentType, int size)
			throws FileTemporarilyUnavailableException {
		return create(null, name, content, contentType, size);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FileManager#deleteWithNullOwner(cl.k12.core.model.RealFile)
	 */
	@Override
	public void deleteWithNullOwner(RealFile file) throws AccessNotAllowedException {
		delete(null, file);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FileManager#deleteWithNullOwner(long)
	 */
	@Override
	public void deleteWithNullOwner(long fileId) throws AccessNotAllowedException {
		delete(null, fileId);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FileManager#loadWithNullOwner(long)
	 */
	@Override
	public RealFile loadWithNullOwner(long fileId) throws AccessNotAllowedException,
			FileTemporarilyUnavailableException {
		return load(null, fileId);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FileManager#renameWithNullOwner(cl.k12.core.model.RealFile, java.lang.String)
	 */
	@Override
	public void renameWithNullOwner(RealFile file, String newName) throws AccessNotAllowedException,
			FileTemporarilyUnavailableException, FileNotFoundException {
		rename(null, file, newName);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FileManager#renameWithNullOwner(long, java.lang.String)
	 */
	@Override
	public void renameWithNullOwner(long fileId, String newName) throws AccessNotAllowedException,
			FileTemporarilyUnavailableException, FileNotFoundException {
		rename(null, fileId, newName);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FileManager#load(cl.k12.core.model.entities.Resource, long, java.lang.String)
	 */
	@Override
	public RealFile load(RealFile realFile, String prefix) throws FileTemporarilyUnavailableException, IllegalArgumentException {
		assertFileSystemAvailable();
		ShadowRealFile file = new ShadowRealFile(realFile, prefix);
		file.loadFile();
		return file;
	}
	
}

