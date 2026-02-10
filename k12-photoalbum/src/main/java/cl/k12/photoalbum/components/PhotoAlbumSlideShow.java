/**
 * $Id: PhotoAlbumSlideShow.java 2732 2011-01-17 22:07:38Z raul $
 */
package cl.k12.photoalbum.components;

import java.util.List;

import org.apache.tapestry5.annotations.Cached;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;

import cl.k12.core.pages.EmbeddedResourcePage;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.util.K12Utils;
import cl.k12.file.entities.EmbeddedFile;
import cl.k12.photoalbum.dao.PhotoAlbumDAO;
import cl.k12.photoalbum.dao.impl.PhotoAlbumHibernateDAO;
import cl.k12.photoalbum.entities.PhotoAlbum;
import cl.k12.photoalbum.entities.PhotoAlbumImageData;
import cl.k12.photoalbum.pages.ViewPhoto;

/**
 * @author raul
 *
 */
@Import(stylesheet={"${photoalbum.css}/photoAlbum.css", "${photoalbum.lib}/lightbox/lightbox.css"}, 
	library={"${photoAlbum.js}/photoAlbum.js","${tapestry.scriptaculous}/builder.js","${photoalbum.lib}/lightbox/lightbox_slideshow.js"})
public class PhotoAlbumSlideShow {
	
	@Parameter(principal=true, required=true)
	@Property(write=false)
	private PhotoAlbum photoAlbum;
	
	@Property
	private EmbeddedFile currentImage;
	
	@InjectPage
	private EmbeddedResourcePage embeddedResourcePage;

	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@Inject
	private DAOFactory daoFactory;
	
	private int divisionCounter;

	public PhotoAlbumImageData getCurrentImageData() {
		return photoAlbum.getImagesData().get(currentImage);
	}
	
	public String getCurrentImageClientURL() {
		return embeddedResourcePage.getViewURI(photoAlbum.getId(), currentImage.getId());
	}
	
	public String getCurrentImageDescriptionFiltered() {
		if(getCurrentImageData() == null || getCurrentImageData().getDescription() == null) return "";
		return K12Utils.filterNonRichText(getCurrentImageData().getDescription());
	}
	
	public String getCurrentImageViewURL() {
		return pageRenderLinkSource.createPageRenderLinkWithContext(ViewPhoto.class, photoAlbum.getId(),currentImage.getId()).toURI();
	}
	
	public boolean isPhotoAlignerNeeded() {
		divisionCounter++;
		if (divisionCounter == 3) {
			divisionCounter = 0;
			return true;
		} else {
			return false;
		}
	}
	
	@Cached
	public List<EmbeddedFile> getPhotoAlbumImages() {
		return ((PhotoAlbumDAO) daoFactory.getGenericDAO(PhotoAlbumHibernateDAO.class)).findForPhotoAlbumImageDataNotDeleted(photoAlbum);
	}
}
