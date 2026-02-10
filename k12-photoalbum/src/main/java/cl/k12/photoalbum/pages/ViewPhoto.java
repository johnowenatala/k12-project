package cl.k12.photoalbum.pages;

import java.util.List;

import org.apache.tapestry5.annotations.Cached;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.InitializationPriority;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.IllegalPageArgumentException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.pages.EmbeddedResourcePage;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.FormatUtils;
import cl.k12.core.util.K12Utils;
import cl.k12.file.entities.EmbeddedFile;
import cl.k12.photoalbum.dao.PhotoAlbumDAO;
import cl.k12.photoalbum.dao.impl.PhotoAlbumHibernateDAO;
import cl.k12.photoalbum.entities.PhotoAlbum;
import cl.k12.photoalbum.entities.PhotoAlbumImageData;

@Import(stylesheet="${photoalbum.css}/photoAlbum.css", library = "${photoalbum.js}/photoAlbum.js")
public class ViewPhoto {
	
	private static int MAX_IMAGE_WIDTH = 568;

	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private EmbeddedResourceManager embeddedResourceManager;
	
	@Inject
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private Messages messages;
	
	@Inject
	private DAOFactory daoFactory;

	@InjectPage
	private EmbeddedResourcePage embeddedResourcePage;
	
	@Inject
	private AccessControlManager accessControlManager;

	@Property
	private PhotoAlbum photoAlbum;
	
	@Property
	private PhotoAlbumImageData photoData;
	
	@Property
	private EmbeddedFile photo;
	
	private int photoIndex;
	
	private List<EmbeddedFile> photosList;
	
	Object onActivate(long photoAlbumId, long photoId) throws Exception {
		photoAlbum = (PhotoAlbum)resourceManager.get(photoAlbumId);
		try {
			accessControlManager.check(CoreAction.VIEW_RESOURCE.toAction(), photoAlbum, photoId);
		} catch (ActionCheckFailureException e) {
			throw new AccessToResourceNotAllowedException(e.getMessage(), e);
		}
		photo = (EmbeddedFile)embeddedResourceManager.get(photoId);
		photosList = ((PhotoAlbumDAO) daoFactory.getGenericDAO(PhotoAlbumHibernateDAO.class)).findForPhotoAlbumImageDataNotDeleted(photoAlbum);
		photoIndex = photosList.indexOf(photo);
		if (photoIndex >= 0) {
			photoData = photoAlbum.getImagesData().get(photo);
			return true;
		} else {
			throw new K12RuntimeException(messages.get("noPhoto"));
		}
	}
	
	void onActivate() throws IllegalPageArgumentException {
		throw new IllegalPageArgumentException(messages.get("noPhotoAlbum"));
	}
	
	Object[] onPassivate() {
		return new Object[]{photoAlbum.getId(), photo.getId()};
	}
	
	void afterRender() {
		javaScriptSupport.addScript(InitializationPriority.LATE, "K12.PhotoAlbum.setupArrowKeys();");
	}
	
	public String getPublishedDate() {
		return FormatUtils.getLongDateTimeFormat().format(photoData.getCreatedAt());
	}
	
	@Cached
	public Object[] getNextImageContext() {
		if (photosList.size() > photoIndex + 1) {
			return new Object[]{photoAlbum.getId(), photosList.get(photoIndex + 1).getId()};
		}
		return null;
	}

	@Cached
	public Object[] getPreviousImageContext() {
		if (photoIndex > 0) {
			return new Object[]{photoAlbum.getId(), photosList.get(photoIndex - 1).getId()};
		}
		return null;
	}
	
	public String getImageClientURL() {
		return embeddedResourcePage.getViewURI(photoAlbum.getId(), photo.getId());
	}
	
	public int getImageWidth() {
		return photoData.getWidth() > MAX_IMAGE_WIDTH ? MAX_IMAGE_WIDTH : photoData.getWidth();
	}
	
	public int getPhotoNumber() {
		return photoIndex + 1;
	}
	
	public int getTotalPhotos() {
		return photosList.size();
	}
	
	public String getPhotoDataDescriptionFiltered() {
		if(photoData == null || photoData.getDescription() == null) return "";
		return K12Utils.filterNonRichText(photoData.getDescription());
	}
	
	public String getPageTitle() {
		return messages.format("pageTitle", photoAlbum.getTitle());
	}
	
	@Cached
	public boolean isEditPermissions() {
		return accessControlManager.hasAccess(CoreAction.EDIT_RESOURCE.toAction(), photoAlbum);
	}
}
