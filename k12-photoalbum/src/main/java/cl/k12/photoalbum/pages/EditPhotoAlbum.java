package cl.k12.photoalbum.pages;

import java.awt.Point;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Cached;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.apache.tapestry5.upload.services.UploadedFile;

import cl.k12.core.components.upload.MultiFileUploader;
import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.IllegalPageArgumentException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.Commentable;
import cl.k12.core.model.FeedbackMessage;
import cl.k12.core.model.FeedbackMessage.MessageType;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.pages.EmbeddedResourcePage;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.FeedbackMessagesSupport;
import cl.k12.core.services.ImageInfoSource;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.UserSessionStateSource;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.core.util.K12Utils;
import cl.k12.file.EmbeddedResourceTypes;
import cl.k12.file.entities.EmbeddedFile;
import cl.k12.photoalbum.PhotoAlbumAdapterExtension;
import cl.k12.photoalbum.dao.PhotoAlbumDAO;
import cl.k12.photoalbum.dao.impl.PhotoAlbumHibernateDAO;
import cl.k12.photoalbum.entities.PhotoAlbum;
import cl.k12.photoalbum.entities.PhotoAlbumImageData;

@Import(stylesheet={"${photoalbum.css}/photoAlbum.css", "${core.lib}/jquery/plugins/fancybox/jquery.fancybox-1.3.4.css"}, library={"${core.lib}/jquery/jquery-ui-1.8.7.custom.min.js", "${photoAlbum.js}/photoAlbum.js", "${core.lib}/jquery/plugins/fancybox/jquery.fancybox-1.3.4.pack.js"})
public class EditPhotoAlbum {
	
	/**
	 * 
	 */
	private static final String NEW_POSITIONS = "newPositions[]";

	private static final String PHOTO_CONTAINER_ID_PREFIX = "photo_";
	
	private static final String PHOTOS_ZONE_ID = "photosZone";

	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private EmbeddedResourceManager embeddedResourceManager;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	private ImageInfoSource imageInfoSource;
	
	@Inject
	private Messages messages;

	@Inject
	private ComponentResources resources;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	@Inject
	private UserSessionStateSource userSessionStateSource;
	
	@Inject
	private Request request;
	
	@Inject
	private DAOFactory daoFactory;

	@Environmental
	private FeedbackMessagesSupport feedbackMessagesSupport;
	
	@InjectPage
	private EmbeddedResourcePage embeddedResourcePage;
	
	@InjectComponent
	private Zone photoContainer;

	@InjectComponent
	private Zone photosZone;

	@Inject
	private Block albumDescriptionView;

	@Inject
	private Block albumDescriptionEdit;

	@Property(write=false)
	private PhotoAlbum photoAlbum;
	
	@Property
	private EmbeddedFile currentImage;
	
	@Property(write=false)
	private boolean canPublish = false;
	
	private FeedbackMessage messageToSend;
	
	Object onActivate(long photoAlbumId) throws AccessToResourceNotAllowedException {
		try {
			photoAlbum = (PhotoAlbum)resourceManager.get(photoAlbumId,ResourceVersion.NEXT);
			accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), photoAlbum);
			if (accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), photoAlbum)) {
				canPublish = true;
			} else {
				messageToSend = new FeedbackMessage(MessageType.WARNING, messages.get("noModeratedEditing"), (short)15);
			}
			return EventReturnConstants.BREAK;
		} catch (ActionCheckFailureException e) {
			throw new AccessToResourceNotAllowedException(e.getMessage(), e);
		} catch (RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}
	
	void onActivate() throws IllegalPageArgumentException {
		throw new IllegalPageArgumentException(messages.get("noPhotoAlbum"));
	}

	Object onPassivate() {
		return photoAlbum.getId();
	}

	void afterRender() {
		if (messageToSend != null) {
			feedbackMessagesSupport.send(messageToSend);
		}
	}
	
	Block onActionFromEditAlbumDescription() {
		return albumDescriptionEdit;
	}
	
	Block onActionFromCancelEditAlbumDescription() {
		return albumDescriptionView;
	}
	
	Object onSuccessFromPhotoAlbumData() {
		RenderDecorator rd = new RenderDecorator(albumDescriptionView);
		if (canPublish) {
			try {
				resourceManager.save(photoAlbum);
				rd.success(messages.format("savingChangesSuccess", messages.get("theAlbum")));
			} catch (Exception e) {
				rd.error(e.getLocalizedMessage());
			}
		} else {
			rd.error(messages.get("noPublishPermissions"));
		}
		return rd;
	}
	
	Object onFailureFromPhotoAlbumData() {
		return albumDescriptionEdit;
	}
	
	void onPrepareForSubmitFromModifyImageData(long photoId) {
		loadCurrentImage(photoId);
	}

	Object onSuccessFromModifyImageData(long photoId) {
		RenderDecorator rd = new RenderDecorator(photoContainer.getBody()).addScript("K12.PhotoAlbum.setupOnePhoto('%s');", getCurrentPhotoContainerId());
		if (canPublish) {
			try {
				getCurrentImageData().onUpdate();
				daoFactory.commit();
			} catch (Exception e) {
				rd.error(e.getLocalizedMessage());
			}
		} else {
			rd.error(messages.get("noPublishPermissions"));
		}
		return rd;
	}

	@CommitAfter
	Object onUndelete(long photoId) {
		loadCurrentImage(photoId);
		getCurrentImageData().setDeleted(false);
		getCurrentImageData().onUpdate();
		return new RenderDecorator(photoContainer.getBody()).addScript("K12.PhotoAlbum.undeletePhotoContainer('%s')", getCurrentPhotoContainerId());
	}

	@CommitAfter
	Object onDelete(long photoId) {
			loadCurrentImage(photoId);
			getCurrentImageData().setDeleted(true);
			getCurrentImageData().onUpdate();
			return new RenderDecorator(photoContainer.getBody()).addScript("K12.PhotoAlbum.deletePhotoContainer('%s')", getCurrentPhotoContainerId());
		}

	Block onActionFromUploadPhotos() {
		return resources.findBlock("fileUploader");
	}
	
	Block onActionFromBackToPhotos() {
		return photosZone.getBody();
	}
	
	Object onFileSubmittedFromImageToUpload(UploadedFile imageToUpload) {
		String errorMessage;
		try {
			accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), photoAlbum);
			EmbeddedFile newImage = (EmbeddedFile)embeddedResourceManager.create(photoAlbum.getId(), embeddedResourceManager.findAdapter(PhotoAlbumAdapterExtension.name), EmbeddedResourceTypes.imageType.getName(), EmbeddedResourceTypes.imageType.getVersion(), imageToUpload);
			Point p = imageInfoSource.getImageDimensions(imageToUpload.getStream());
			PhotoAlbumImageData imageData = new PhotoAlbumImageData();
			imageData.setWidth(p.x);
			imageData.setHeight(p.y);
			photoAlbum.getImages().add(newImage);
			imageData.setImage(newImage);
			imageData.setAuthor(userSessionStateSource.getCurrentUser());
			photoAlbum.getImagesData().put(newImage, imageData);
			imageData.onCreate();
			resourceManager.save(photoAlbum);
			return new MultiFileUploader.MultiFileUploaderEventResponse(true);
		} catch (ActionCheckFailureException e) {
			errorMessage = messages.get("noPublishPermissions");
		} catch (Exception e) {
			errorMessage = e.getLocalizedMessage();
		}
		return new MultiFileUploader.MultiFileUploaderEventResponse(false, errorMessage);
	}
	
//	Object onChangePositions(@RequestParameter("newPositions") String[] newPhotoOrder) {
	@CommitAfter
	Object onChangePositions() {
		String[] positions = request.getParameters(NEW_POSITIONS);
		Map<Long, EmbeddedFile> imagesCopy = new HashMap<Long, EmbeddedFile>();
		for (EmbeddedFile image : photoAlbum.getImages()) {
			imagesCopy.put(image.getId(), image);
		}
		photoAlbum.getImages().clear();
		daoFactory.flush();	// para que se eliminen todas las imágenes del álbum
		for (String imageIdString : positions) {
			try {
				EmbeddedFile image = imagesCopy.get(Long.parseLong(imageIdString));
				if (image != null) {
					photoAlbum.getImages().add(image);
					imagesCopy.remove(image.getId());
				}
			} catch (NumberFormatException e) {
			}
		}
		for (EmbeddedFile image : imagesCopy.values()) {
			photoAlbum.getImages().add(image);
		}
		try {
			resourceManager.save(photoAlbum);
//			return new RenderDecorator().success("Orden actualizado");
			return null;
		} catch (Exception e) {
			return new RenderDecorator().error("ERROR:" + e.getLocalizedMessage());
		}
	}

	void onAddSetupScript() {
		javaScriptSupport.addScript("K12.PhotoAlbum.setupPhotos(%s)", 
				new JSONObject(
						"photosZone", getPhotosZoneId(),
						"reorderURL", resources.createEventLink("changePositions").toURI(),
						"reorderParamName", NEW_POSITIONS,
						"photoDisplaySelector", "a.photoDisplay"
				).toCompactString()
		);
	}
	
	Commentable onLoadCommentable(long photoDataId) throws CantHandleEmbeddedResourceTypeException, UnhandleableException, DatabaseException {
		PhotoAlbumDAO dao = daoFactory.getSitedDAO(PhotoAlbumHibernateDAO.class);
		PhotoAlbumImageData photoData = dao.findPhotoData(photoAlbum, photoDataId);
		return photoData;
	}

	/**
	 * @return the photosZoneId
	 */
	public String getPhotosZoneId() {
		return PHOTOS_ZONE_ID;
	}

	public String getCurrentPhotoContainerId() {
		return PHOTO_CONTAINER_ID_PREFIX + currentImage.getId();
	}
	
	public PhotoAlbumImageData getCurrentImageData() {
		return photoAlbum.getImagesData().get(currentImage);
	}
	
	public String getCurrentImageClientURL() {
		return embeddedResourcePage.getViewURI(photoAlbum.getId(), currentImage.getId());
	}
	
	public String getCurrentImageDescriptionTruncated() {
		if(getCurrentImageData() == null || getCurrentImageData().getDescription() == null) return "";
		String description = getCurrentImageData().getDescription().length() > 18 ? getCurrentImageData().getDescription().substring(0, 18) + "…" : getCurrentImageData().getDescription(); 
		return K12Utils.filterNonRichText(description);
	}
	
	public String getCurrentImageDescriptionFiltered() {
		if(getCurrentImageData() == null || getCurrentImageData().getDescription() == null) return "";
		return K12Utils.filterNonRichText(getCurrentImageData().getDescription());
	}
	
	@Cached
	public List<EmbeddedFile> getPhotoAlbumImages() {
		return ((PhotoAlbumDAO) daoFactory.getGenericDAO(PhotoAlbumHibernateDAO.class)).findForPhotoAlbumImageDataNotDeleted(photoAlbum);
	}
	
	public String getPageTitle() {
		return messages.format("editPhotoAlbumTitle", photoAlbum.getTitle());
	}

	/**
	 * Carga la imagen ({@link EmbeddedResource}) asociada al id pero sólo si ésta pertenece al álbum de fotos
	 * que está cargado. 
	 * @param photoId
	 */
	private void loadCurrentImage(long photoId) {
		try {
			EmbeddedResource er = embeddedResourceManager.get(photoId);
			if (photoAlbum.getImages().contains(er)) {
				currentImage = (EmbeddedFile)er;
			}
		} catch (CantHandleEmbeddedResourceTypeException e) {
			e.printStackTrace();
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
		if (currentImage == null) {
			throw new K12RuntimeException(messages.get("noPhotoWithId"));
		}
	}
}
