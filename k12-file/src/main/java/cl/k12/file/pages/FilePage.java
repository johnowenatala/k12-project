package cl.k12.file.pages;

import org.apache.commons.fileupload.FileUploadException;
import org.apache.tapestry5.Asset;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.upload.services.UploadedFile;

import cl.k12.core.model.ResourceVersion;
import cl.k12.core.pages.DownloadCore;
import cl.k12.core.pages.ViewCore;
import cl.k12.core.services.AccessControlManager;
import cl.k12.file.entities.File;
import cl.k12.file.entities.VersionedFileData;
import cl.k12.file.ipages.IFilePage;
import cl.k12.file.model.KnownFileTypes;

public class FilePage implements IFilePage {
	
	/**
	 * Altura del iframe gviewer en proporción 4:3
	 */
	private static final int G_VIEWER_HEIGHT_4_3 = 490;

	/**
	 * Altura del iframe gviewer en proporción de hoja tamaño carta
	 */
	private static final int G_VIEWER_HEIGHT_LETTER = 765;

	@SuppressWarnings("unused")
	@Inject
	@Path("${file.css}/file.css")
	@Property(write=false)
	private Asset fileCSS;
	
	@Inject
	private Messages messages;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	private File file = null;
	private VersionedFileData versionedFileData = null;

	@Property(write=false)
	private String fileName = "";
	
	@Property(write=false)
	private KnownFileTypes fileType = KnownFileTypes.UNKNOWN;

	void onSuccess() {
	}
	
	void onValidateFromFile(UploadedFile uploadedFile) {
		// aquí se podría validar el archivo que se sube si uno quisiera hacerlo...
//		if (uploadedFile == null) {
//			tracker.recordError(upload,"Debe subir un archivo");
//		}
	}
	
	@Persist(PersistenceConstants.FLASH)
    @Property
    private String message;
	Object onUploadException(FileUploadException ex)
    {
        message = "Upload exception: " + ex.getMessage();

        return this;
    }
	
	public File getFile() {
		return file;
	}

	public UploadedFile getUploadedFile() {
		return versionedFileData.getUploadedFile();
	}
	
	public void setUploadedFile(UploadedFile uploadedFile) {
		versionedFileData.setUploadedFile(uploadedFile);
	}
	
	public VersionedFileData getVersionedFileData() {
		return versionedFileData;
	}

	public void setFile(File file) {
		this.file = file;
		this.versionedFileData = (VersionedFileData) file
				.getVersionedResourceData();
		fileName = versionedFileData.getFile() != null ? versionedFileData.getFile().getName() : "";
		fileType = KnownFileTypes.recognize(fileName); 
	}
	
	public String getHumanFileSize() {
		return file.getHumanSize();
	}
	
	public Object[] getViewContext() {
		if(file.getVersion() != ResourceVersion.CURRENT) {
			return new Object[]{file.getId(),file.getVersion()};
		} else {
			return new Object[]{file.getId()};
		}
	}
	
	public String getFileURL() {
		return pageRenderLinkSource.createPageRenderLinkWithContext(ViewCore.class, getViewContext()).toString();
	}
	
	public String getFileTypeName() {
		return messages.get(file.getType().getName());
	}
	
	public String getGviewerURL() {
		return pageRenderLinkSource.createPageRenderLinkWithContext(DownloadCore.class, file.getId(), ResourceVersion.CURRENT.toString(), fileName).toAbsoluteURI();
	}
	
	public int getGViewerHeight() {
		return G_VIEWER_HEIGHT_4_3;
	}
	
	public String getHumanFileType() {
		return messages.get(fileType.getName());
	}
	
//	public boolean getCanPublish() {
//		return accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), file);
//	}
}
