package cl.k12.photoalbum.dao.impl;

import java.util.List;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.file.entities.EmbeddedFile;
import cl.k12.photoalbum.dao.PhotoAlbumDAO;
import cl.k12.photoalbum.entities.PhotoAlbum;
import cl.k12.photoalbum.entities.PhotoAlbumImageData;

public class PhotoAlbumHibernateDAO extends AbstractHibernateSitedDAO<PhotoAlbum, Long> implements
		PhotoAlbumDAO {

	public PhotoAlbumHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	private String findForPhotoAlbumImageDataNotDeleted_hql = "SELECT file " +
	"FROM PhotoAlbumImageData imageData, PhotoAlbum album " +
	"join album.images file " +
	"WHERE album = :album AND " +
	"imageData in elements(album.imagesData) AND " +
	"imageData.deleted = false AND " +
	"imageData.image = file " +
	"ORDER BY index(file) ASC";
	/* (non-Javadoc)
	 * @see cl.k12.photoalbum.dao.PhotoAlbumDAO#findForPhotoAlbumImageDataNotDeleted(cl.k12.photoalbum.entities.PhotoAlbum)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<EmbeddedFile> findForPhotoAlbumImageDataNotDeleted(PhotoAlbum pa) {
		return session.createQuery(findForPhotoAlbumImageDataNotDeleted_hql).setEntity("album", pa).list();
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.photoalbum.dao.PhotoAlbumDAO#findPhotoData(cl.k12.photoalbum.entities.PhotoAlbum, long)
	 */
	@Override
	public PhotoAlbumImageData findPhotoData(PhotoAlbum album, long photoDataId) {
		
		return (PhotoAlbumImageData)session.createQuery("SELECT paid FROM PhotoAlbumImageData AS paid, PhotoAlbum AS pa WHERE paid.id = :pid AND pa = :album AND paid IN elements(pa.imagesData)").setLong("pid", photoDataId).setEntity("album", album).uniqueResult();
		
	}
	
	
}
