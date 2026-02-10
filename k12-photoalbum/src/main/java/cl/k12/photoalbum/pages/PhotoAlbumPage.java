package cl.k12.photoalbum.pages;

import org.apache.tapestry5.annotations.Property;

import cl.k12.photoalbum.entities.PhotoAlbum;
import cl.k12.photoalbum.ipages.IPhotoAlbumPage;

public class PhotoAlbumPage implements IPhotoAlbumPage {
	
	@SuppressWarnings("unused")
	@Property(write=false)
	private PhotoAlbum photoAlbum;

	/* (non-Javadoc)
	 * @see cl.k12.photoalbum.pages.IDocumentPage#setDocument(cl.k12.photoalbum.entities.Document)
	 */
	public void setPhotoAlbum(PhotoAlbum photoAlbum) {
		this.photoAlbum = photoAlbum;
	}
}
