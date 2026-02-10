package cl.k12.photoalbum;

import java.util.Arrays;
import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.runtime.Component;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.services.PageRenderLinkSource;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.extensions.AbstractUnversionedResourceExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.photoalbum.dao.PhotoAlbumDAO;
import cl.k12.photoalbum.entities.PhotoAlbum;
import cl.k12.photoalbum.ipages.IPhotoAlbumPage;
import cl.k12.photoalbum.pages.EditPhotoAlbum;
import cl.k12.photoalbum.pages.PhotoAlbumPage;

public class PhotoAlbumExtension extends AbstractUnversionedResourceExtension
		implements ResourceExtension {

	public static final String name = "PhotoAlbumExtension";
	public static final short version = 1;
	
	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.ResourceExtension); 

	public static final List<ResourceType> types = Arrays
			.asList(ResourceTypes.photoAlbumType);

	private PhotoAlbumDAO photoAlbumDAO;
	
	private PageRenderLinkSource pageRenderLinkSource;

	public PhotoAlbumExtension(LocalizedMessages localizedMessages,
			PhotoAlbumDAO photoAlbumDAO, 
			ServiceResources serviceResources,
			ComponentSource componentSource, 
			ComponentClassResolver resolver, 
			EmbeddedResourceManager embeddedResourceManager,
			DAOFactory factory,
			PageRenderLinkSource pageRenderLinkSource) {
		super(localizedMessages, serviceResources,componentSource,resolver, factory);
		this.photoAlbumDAO = photoAlbumDAO;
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
	public ResponseType getResponseType(ResourceExtensionAction action, Resource resource) {
		if(action == ResourceExtensionAction.EDIT) {
			return ResponseType.PAGE;
		}
		return super.getResponseType(action, resource);
	}
	
	public Object getResponse(ResourceExtensionAction action, Resource resource) {
		Component page = getPage(PhotoAlbumPage.class);
		try {
			PhotoAlbum photoAlbum = (PhotoAlbum)resource;
			IPhotoAlbumPage photoAlbumPage = IPhotoAlbumPage.class.cast(page);
			photoAlbumPage.setPhotoAlbum(photoAlbum);
		} catch (Exception e) {
			e.printStackTrace();
		}
		switch (action) {
			case VIEW:
				return page.getComponentResources().getBlock("view");
			case EDIT:
				return pageRenderLinkSource.createPageRenderLinkWithContext(EditPhotoAlbum.class, resource.getId());
			default: 
				throw new UnsupportedOperationException("Not supported.");
		}
	}

	public Resource createNew(ResourceType type)
			throws CantHandleResourceTypeException {
		PhotoAlbum photoAlbum = (PhotoAlbum) super.createNew(type);
		photoAlbum.setTitle(localizedMessages.forClass(PhotoAlbumExtension.class).get("defaultTitle"));
		return photoAlbum;
	}
	
	public void delete(Resource resource) {
		// TODO: hay q hacerlo!!
	}
	
	@Override
	public String getTitle(ResourceExtensionAction action, Resource resource) {
		return localizedMessages.forClass(this.getClass()).format("albumTitle", ((PhotoAlbum)resource).getTitle());
	}
	
	@Override
	protected Class<? extends Resource> getClass(ResourceType type) {
		if (ResourceTypes.photoAlbumType.equals(type)) {
			return PhotoAlbum.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends Resource> SitedGenericDAO<T, Long> getDAO(
			Class<T> clazz) {
		if(clazz.equals(PhotoAlbum.class)) {
			return (SitedGenericDAO<T, Long>) photoAlbumDAO;
		}
		return null;
	}

}
