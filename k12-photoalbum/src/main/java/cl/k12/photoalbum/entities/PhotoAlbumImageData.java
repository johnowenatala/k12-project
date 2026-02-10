package cl.k12.photoalbum.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

import cl.k12.core.model.Commentable;
import cl.k12.core.model.entities.AbstractTimestampEntity;
import cl.k12.core.model.entities.User;
import cl.k12.file.entities.EmbeddedFile;

@Entity
public class PhotoAlbumImageData extends AbstractTimestampEntity implements Commentable {
	
	@Id
	@GeneratedValue
	private long id;
	
	@Basic
	@Lob
	private String description;

	private int height;
	
	private int width;
	
	@OneToOne(optional=false)
	private EmbeddedFile image;

	@ManyToOne(optional=false)
	private User author;
	
	@Basic(optional=false)
	private boolean deleted;
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public EmbeddedFile getImage() {
		return image;
	}

	public void setImage(EmbeddedFile image) {
		this.image = image;
	}
	
	public int getHeight() {
		return height;
	}

	public void setHeight(int height) {
		this.height = height;
	}

	public int getWidth() {
		return width;
	}

	public void setWidth(int width) {
		this.width = width;
	}

	/**
	 * @return the author
	 */
	public User getAuthor() {
		return author;
	}

	/**
	 * @param author the author to set
	 */
	public void setAuthor(User author) {
		this.author = author;
	}

	/**
	 * @return the deleted
	 */
	public boolean isDeleted() {
		return deleted;
	}

	/**
	 * @param deleted the deleted to set
	 */
	public void setDeleted(boolean deleted) {
		this.deleted = deleted;
	}

	public Class<?> getCommentableClass() {
		return PhotoAlbumImageData.class;
	}
}
