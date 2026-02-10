package cl.k12.photoalbum.dao;

import java.util.List;

import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.file.entities.EmbeddedFile;
import cl.k12.photoalbum.entities.PhotoAlbum;
import cl.k12.photoalbum.entities.PhotoAlbumImageData;

public interface PhotoAlbumDAO extends SitedGenericDAO<PhotoAlbum, Long> {

	public List<EmbeddedFile> findForPhotoAlbumImageDataNotDeleted(PhotoAlbum pa);
	
	public PhotoAlbumImageData findPhotoData(PhotoAlbum album, long photoDataId);
}
