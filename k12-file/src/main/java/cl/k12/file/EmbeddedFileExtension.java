package cl.k12.file;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.upload.services.UploadedFile;
import org.slf4j.Logger;

import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.extensions.AbstractEmbeddedResourceExtension;
import cl.k12.core.extensions.EmbeddedResourceExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.model.EmbeddedResourceExtensionAction;
import cl.k12.core.model.FileStream;
import cl.k12.core.model.ImageSize;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.FileManager;
import cl.k12.core.services.ImageService;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.util.K12Utils;
import cl.k12.file.dao.EmbeddedFileDAO;
import cl.k12.file.entities.EmbeddedFile;

public final class EmbeddedFileExtension extends
		AbstractEmbeddedResourceExtension implements EmbeddedResourceExtension {

	public static final String name = "EmbeddedFileExtension";
	public static final short version = 1;

	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.EmbeddedResourceExtension);
	
	public static final List<EmbeddedResourceType> types = Arrays
			.asList(EmbeddedResourceTypes.imageType, EmbeddedResourceTypes.flashType, EmbeddedResourceTypes.generalType);
	
	private static final Map<EmbeddedResourceType, String[]> typesContentTypes;
	static {
		Map<EmbeddedResourceType, String[]> tempTypesContentTypes = new HashMap<EmbeddedResourceType, String[]>();
		tempTypesContentTypes.put(EmbeddedResourceTypes.imageType, new String[] {"image/.*"});
		tempTypesContentTypes.put(EmbeddedResourceTypes.flashType, new String[] {"application/x-shockwave-flash"});
		typesContentTypes = Collections.unmodifiableMap(tempTypesContentTypes);
	}

	private EmbeddedFileDAO dao;
	private FileManager fileManager;
	private ImageService imageService;
	private Logger log;
	
	public EmbeddedFileExtension(LocalizedMessages localizedMessages,
			ServiceResources serviceResources, 
			EmbeddedFileDAO dao, FileManager fileManager, DAOFactory factory, ImageService imageService,  Logger log) {
		super(localizedMessages, serviceResources,factory);
		this.dao = dao;
		this.fileManager = fileManager;
		this.imageService = imageService;
		this.log = log;
	}
	
	@Override
	protected void completeCreateNew(EmbeddedResource newEmbeddedResource,
			Resource resource, 
			EmbeddedResourceType embeddedResourceType,
			Object... args) {
		EmbeddedFile embeddedFile = (EmbeddedFile) newEmbeddedResource;
		if(args[0] == null || !(args[0] instanceof UploadedFile)) {
			throw new IllegalArgumentException("Falta el archivo.");
		}
		UploadedFile uploadedFile = (UploadedFile)args[0];
		if (!isTypeAllowed(uploadedFile, embeddedResourceType)) {
			throw new IllegalArgumentException("El tipo de archivo no es válido.");
		}
		RealFile newFile;
		try {
			newFile = fileManager.create(resource, uploadedFile.getFileName(),
					uploadedFile.getStream(), K12Utils.getMimeType(uploadedFile.getFileName(), uploadedFile.getContentType()), (int) uploadedFile
					.getSize());
			//FIXME: ¿como puede tener el id el newFile si no se ha echo commit?
			embeddedFile.setFileId(newFile.getId());
			embeddedFile.setSize(newFile.getSize());
		} catch (FileTemporarilyUnavailableException e) {
			throw new K12RuntimeException(e);
		} catch (FileNotFoundException e) {
			throw new K12RuntimeException(e);
		}
	}
	
	@Override
	protected void afterDelete(EmbeddedResource embeddedResource) {
		try {
			fileManager.delete(embeddedResource.getResource(), ((EmbeddedFile)embeddedResource).getFileId());
		} catch (AccessNotAllowedException e) {
			e.printStackTrace();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public boolean needFileToCreate(EmbeddedResourceType type) {
		return true;
	}

	@Override
	public Object getResponse(EmbeddedResourceExtensionAction action,
			EmbeddedResource embeddedResource, boolean download, Object... params) {
		if(EmbeddedResourceExtensionAction.VIEW.equals(action)) {
			try {
				EmbeddedFile embeddedFile = (EmbeddedFile) embeddedResource;
				RealFile file = fileManager.load(embeddedFile.getResource(), embeddedFile.getFileId());
				if (EmbeddedResourceTypes.imageType.equals(embeddedResource.getType())) {
					file = getImageFile(file, params);
				}
				FileStream fs = new FileStream(file, download);
				return fs;
			} catch (AccessNotAllowedException e) {
				return null;
			} catch (FileTemporarilyUnavailableException e) {
				throw new K12RuntimeException(e);
			} catch (RuntimeException e) {
				throw e;
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
		return null;
	}
	
	private RealFile getImageFile(RealFile file, Object... params) throws FileTemporarilyUnavailableException, FileNotFoundException {
		ImageSize size = params.length > 0 ? ImageSize.toValue(params[0].toString()) : ImageSize.getDefaultValue();
		if (size == ImageSize.FULL || (size == ImageSize.STD && imageService.isGIFContentType(file.getContentType())) ) {
			return file;
		}
		RealFile relatedFile = fileManager.load(file, size.toString());
		
		if (!relatedFile.exists()) {
			//entonces generamos la imagen escalada
			try {
				imageService.scaleImage(file, relatedFile, size.getWidth(), size.getHeight());
			} catch (IOException e) {
				//no pudimos generar la imagen escalada
				log.error("Could not generate scaled image.", e);
				//como "parche" entregamos la imagen original
				relatedFile = file;
			}
		}
		
		return relatedFile;
	}
	
	public List<EmbeddedResourceType> types() {
		return types;
	}

	public String name() {
		return name;
	}

	public short version() {
		return version;
	}
	
	public ExtensionHeader getHeader() {
		return header;
	}

	@Override
	protected Class<? extends EmbeddedResource> getClass(EmbeddedResourceType embeddedResourceType) {
		if (types.contains(embeddedResourceType)) {
			return EmbeddedFile.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends EmbeddedResource> SitedGenericDAO<T, Long> getDAO(
			Class<T> clazz) {
		if (clazz.equals(EmbeddedFile.class)) {
			return (SitedGenericDAO<T, Long>) dao;
		}
		return null;
	}
	

	private boolean isTypeAllowed(UploadedFile file, EmbeddedResourceType type) {
		if(typesContentTypes.containsKey(type)) {
			for(String contentType : typesContentTypes.get(type)) {
				if(K12Utils.getMimeType(file.getFileName(), file.getContentType()).matches(contentType)) {
					return true;
				}
			}
			return false;
		} else {
			return true;
		}
	}
}
