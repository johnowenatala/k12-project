package cl.k12.file;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.runtime.Component;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.upload.services.UploadedFile;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.extensions.AbstractVersionedResourceExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.model.FileStream;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.VersionedResourceData;
import cl.k12.core.pages.EditCore;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.FileManager;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.util.K12Utils;
import cl.k12.file.dao.FileDAO;
import cl.k12.file.dao.VersionedFileDataDAO;
import cl.k12.file.entities.File;
import cl.k12.file.entities.VersionedFileData;
import cl.k12.file.exceptions.ContentTypeNotAllowedForResourceTypeException;
import cl.k12.file.ipages.IFilePage;
import cl.k12.file.pages.FilePage;

public class FileExtension extends AbstractVersionedResourceExtension implements
		ResourceExtension {

	public static final String name = "FileExtension";
	public static final short version = 1;

	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.ResourceExtension);
	
	public static final List<ResourceType> types = Arrays
			.asList(ResourceTypes.fileType);
	
	private static final Map<ResourceType, String[]> typesContentTypes;
	private static final List<String> supportedExtensionsByGoogleViewer = Arrays.asList(".pdf", ".ppt", ".pps");
	static {
		Map<ResourceType, String[]> tempTypesContentTypes = new HashMap<ResourceType, String[]>();
		tempTypesContentTypes.put(ResourceTypes.imageType, new String[] {"image/.*"});
		tempTypesContentTypes.put(ResourceTypes.flashType, new String[] {"application/x-shockwave-flash"});
		typesContentTypes = Collections.unmodifiableMap(tempTypesContentTypes);
	}

	private FileDAO fileDAO;
	private VersionedFileDataDAO vfdDAO;
	private FileManager fileManager;
	private PageRenderLinkSource pageRenderLinkSource;

	public FileExtension(LocalizedMessages localizedMessages, FileDAO fileDAO,
			VersionedFileDataDAO vfdDAO, ServiceResources serviceResources,
			ComponentSource componentSource, ComponentClassResolver resolver,
			FileManager fileManager,
			DAOFactory factory,
			PageRenderLinkSource pageRenderLinkSource) {
		super(localizedMessages, serviceResources, componentSource, resolver,factory);
		this.fileDAO = fileDAO;
		this.vfdDAO = vfdDAO;
		this.fileManager = fileManager;
		this.pageRenderLinkSource = pageRenderLinkSource;
	}

	public String name() {
		return name;
	}

	public List<ResourceType> types() {
		return types;
	}

	public short version() {
		return version;
	}
	
	public ExtensionHeader getHeader() {
		return header;
	}

	@Override
	public ResponseType getResponseType(ResourceExtensionAction action,
			Resource resource) {
		switch (action) {
		case VIEW:
			File file = null;
			VersionedFileData vfd = null;
			try {
				file = (File) resource;
				vfd = (VersionedFileData) file.getVersionedResourceData();
			} catch (Exception e) {
				e.printStackTrace();
			}
			if (vfd.getFile() == null) {
				return ResponseType.PAGE;
			}
			if(isEmbeddableByGoogleViewer(vfd.getFile())) {
				return ResponseType.COMPONENT;
			} else {
				return ResponseType.STREAM;
			}
		case EDIT:
			return ResponseType.COMPONENT;
		case INFO:
			return ResponseType.COMPONENT;
		case DOWNLOAD:
			return ResponseType.STREAM;
		default:
			throw new UnsupportedOperationException("Not supported.");
		}
	}
	
	private boolean isEmbeddableByGoogleViewer(RealFile realFile) {
		if(realFile == null) {
			return false;
		}
		String fileName = realFile.getName();
		if(fileName == null || fileName.length() < 4) {
			return false;
		}
		return supportedExtensionsByGoogleViewer.contains(fileName.substring(fileName.length() - 4));
	}

	public Object getResponse(ResourceExtensionAction action, Resource resource) throws ResourceException {
		Component page = getPage(FilePage.class);
		File file = null;
		VersionedFileData vfd = null;
		try {
			file = (File) resource;
			vfd = (VersionedFileData) file.getVersionedResourceData();
			IFilePage filePage = IFilePage.class.cast(page);
			filePage.setFile(file);
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		switch (action) {
			case VIEW:
//				RealFile rf = vfd.getFile();
//				SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd");
//				String url = sdf.format(resource.getCreatedAt()) + "/" +resource.getId() + "/" + rf.getName();
//				try {
//					return new URL("http://lira.k12.cl/"+url);
//				} catch (MalformedURLException e1) {
//					throw new RuntimeException(e1);
//				}
				if (vfd.getFile() == null) {
					return pageRenderLinkSource.createPageRenderLinkWithContext(EditCore.class, file.getId());
//					return page.getComponentResources().getBlock("emptyFile");
				}
				if(isEmbeddableByGoogleViewer(vfd.getFile())) {
					return page.getComponentResources().getBlock("gviewer");
				} else {
					try {
						RealFile rf = vfd.getFile();
						FileStream fs = new FileStream(rf,false);//ResourceTypes.fileType.equals(file.getType()));
						return fs;
					} catch (FileNotFoundException e) {
						throw new ResourceException(e);
					}
				}
			case DOWNLOAD:
				try {
					RealFile rf = vfd.getFile();
					FileStream fs = new FileStream(rf,false);//ResourceTypes.fileType.equals(file.getType()));
					return fs;
				} catch (FileNotFoundException e) {
					throw new ResourceException(e);
				}
			case EDIT:
				try {
					return page.getComponentResources().getBlock("edit" + file.getType().getName());
				} catch (Exception e) {
				}
			case INFO:
				try {
					return page.getComponentResources().getBlock("info" + file.getType().getName());
				} catch (Exception e) {
				}		
			default:
				throw new UnsupportedOperationException("Not supported.");
		}
	}

	public Resource createNew(ResourceType type)
			throws CantHandleResourceTypeException {
		File file = (File) super.createNew(type);
		file.setName(localizedMessages.forClass(this.getClass()).get("default" + type.getName() + "Name"));
		return file;
	}

	@Override
	public VersionedResourceData createNew(Resource resource)
			throws UnsupportedOperationException,
			CantHandleResourceTypeException {
		VersionedFileData vrd = (VersionedFileData) super.createNew(resource);
		// vrd.setTitle(localizedMessages.forClass(FileExtension.class).get("defaultTitle"));
		return vrd;
	}

	@Override
	public VersionedResourceData load(
			VersionedResourceData versionedResourceData, Resource resource)
			throws CantHandleResourceTypeException, ResourceException {
		VersionedFileData vfd = (VersionedFileData) (super.load(
				versionedResourceData, resource));
		RealFile file = null;
		try {
			if(vfd.getFileId() > 0) {
				file = fileManager.load(resource, vfd.getFileId());
			}
		} catch (AccessNotAllowedException e) {
			throw new ResourceException(e);
		} catch (FileTemporarilyUnavailableException e) {
			throw new ResourceException(e);
		}
		vfd.setFile(file);
		return vfd;
	}

	public void delete(Resource resource) {
		// TODO: hay q hacerlo!!
	}

	@Override
	public void delete(VersionedResourceData versionedResourceData, Resource resource) throws CantHandleResourceTypeException,
			ResourceException {
		super.delete(versionedResourceData, resource);
		factory.flush();
		long fileId;
		// si hay un archivo...
		if ((fileId = ((VersionedFileData) versionedResourceData).getFileId()) > 0) {
			try {
				fileManager.delete(resource, fileId);
			} catch (AccessNotAllowedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
		}
	}

	private boolean isTypeAllowed(UploadedFile file, ResourceType type) {
		String realContentType = K12Utils.getMimeType(file.getFileName(), file.getContentType());
		if(typesContentTypes.containsKey(type)) {
			for(String contentTypeRegexp : typesContentTypes.get(type)) {
				if(realContentType.matches(contentTypeRegexp)) {
					return true;
				}
			}
			return false;
		} else {
			return true;
		}
	}
	
	@Override
	protected void beforeSave(VersionedResourceData versionedResourceData,
			Resource resource) {
		VersionedFileData vfd = (VersionedFileData) versionedResourceData;
		UploadedFile uploadedFile = vfd.getUploadedFile();
		RealFile file = vfd.getFile();
		RealFile newFile = null;
		try {
			if (uploadedFile != null) {
				if(!isTypeAllowed(uploadedFile, resource.getType())) {
					throw new ContentTypeNotAllowedForResourceTypeException(localizedMessages.forClass(this.getClass()).format("contentTypeNotAllowed", localizedMessages.forClass(this.getClass()).get(resource.getType().getName())));
				}
				// se subio un archivo
				if (vfd.getFileId() != 0) {
					// tenia un archivo anterior, hay que borrarlo
					fileManager.delete(resource, vfd.getFileId());
				}
				// creamos el nuevo archivo con el archivo subido
				newFile = fileManager.create(resource, uploadedFile.getFileName(),
						uploadedFile.getStream(), K12Utils.getMimeType(uploadedFile.getFileName(), uploadedFile.getContentType()), (int) uploadedFile
								.getSize());
				// TODO: el stream aqui no se puede leer, al parecer pq ya fue
				// usado.... sera necesario hacer el clone bien,
				// de manera que no deje el mismo IFile y en esta parte, llamar
				// a un nuevo metodo de FileManager que habra que hacer
				// que permita crear una copia de un archivo....
			} else {
				// no se subio ningun archivo
				if (vfd.getFileId() != 0) {
					// tenia un archivo de antes, asi q no hacemos nada de nada
				} else {
					// no tenia un archivo creado
					if (file != null) {
						// pero tiene un archivo temporal asignado, asi q lo
						// creamos
//						try {
//							file.getContent().reset();
//						} catch (IOException e) {
//							// TODO Auto-generated catch block
//							e.printStackTrace();
//						}
						file = fileManager.refresh(file);
						newFile = fileManager.create(resource, file.getName(),
								file.getContent(), file.getContentType(),
								(int) file.getSize());
					}
				}
			}
			if (newFile != null) {
				vfd.setFileId(newFile.getId());
				vfd.setFile(newFile);
				vfd.setSize(newFile.getSize());
			}
		} catch (AccessNotAllowedException e) {
			throw new K12RuntimeException(e);
		} catch (FileTemporarilyUnavailableException e) {
			throw new K12RuntimeException(e);
		} catch (FileNotFoundException e) {
			throw new K12RuntimeException(e);
		}
	}

	@Override
	protected Class<? extends Resource> getClass(ResourceType type) {
		if (types.contains(type)) {
			return File.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends Resource> SitedGenericDAO<T, Long> getDAO(
			Class<T> clazz) {
		if (clazz.equals(File.class)) {
			return (SitedGenericDAO<T, Long>) fileDAO;
		}
		return null;
	}

	@Override
	protected Class<? extends VersionedResourceData> getVersionedClass(
			ResourceType type) {
		if (types.contains(type)) {
			return VersionedFileData.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends VersionedResourceData> SitedGenericDAO<T, Long> getVersionedDAO(
			Class<T> clazz) {
		if (clazz.equals(VersionedFileData.class)) {
			return (SitedGenericDAO<T, Long>) vfdDAO;
		}
		return null;
	}

}
