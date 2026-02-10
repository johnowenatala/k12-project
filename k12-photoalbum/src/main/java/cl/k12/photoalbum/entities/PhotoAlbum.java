package cl.k12.photoalbum.entities;

import java.util.List;
import java.util.Map;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.MapKey;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;

import org.apache.tapestry5.beaneditor.Validate;
import org.hibernate.annotations.Filter;

import cl.k12.core.model.entities.Resource;
import cl.k12.file.entities.EmbeddedFile;

@Entity
public class PhotoAlbum extends Resource {
	
	@Validate("required,maxLength=200")
	@Basic(optional=false)
	private String title;
	
	@Validate("required,maxLength=255")
	private String description;
	
	@OneToMany
	@OrderColumn(name="embeddedResourceIndex")
	private List<EmbeddedFile> images;
	
	@OneToMany(cascade=CascadeType.ALL,orphanRemoval=true)
	@MapKey(name="image")
	private Map<EmbeddedFile, PhotoAlbumImageData> imagesData;
	
	private boolean supportComments = true;
	
	private boolean supportAnonymousComments = false;
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
	
	@Override
	public boolean isVersioned() {
		return false;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Map<EmbeddedFile, PhotoAlbumImageData> getImagesData() {
		return imagesData;
	}

	public void setImagesData(Map<EmbeddedFile, PhotoAlbumImageData> imagesData) {
		this.imagesData = imagesData;
	}

	public List<EmbeddedFile> getImages() {
		return images;
	}

	public boolean isSupportComments() {
		return supportComments;
	}

	public void setSupportComments(boolean supportComments) {
		this.supportComments = supportComments;
	}

	public boolean isSupportAnonymousComments() {
		return supportAnonymousComments;
	}

	public void setSupportAnonymousComments(boolean supportAnonymousComments) {
		this.supportAnonymousComments = supportAnonymousComments;
	}
}
