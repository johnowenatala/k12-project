package cl.k12.core.model.entities;

import java.io.Serializable;

import javax.persistence.Embeddable;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

import cl.k12.core.extensions.folder.entities.Folder;

@Entity
public final class ResourceIndex {

	@Id
	@Embedded
	private Index index;
	
	@Embeddable
	public static class Index implements Serializable {
		private static final long serialVersionUID = -5478352963100015662L;
		
		@ManyToOne
		private Resource resource;
		@ManyToOne
		private Folder ancestor;
		
		public Index() {
		}
		public Index(Resource resource, Folder ancestor) {
			this.resource = resource;
			this.ancestor = ancestor;
		}
	}
	
	public ResourceIndex() {
		this.index = new Index();
	}
	public ResourceIndex(Resource resource, Folder ancestor) {
		this.index = new Index(resource,ancestor);
	}
	public Resource getResource() {
		return index.resource;
	}
	public Folder getAncestor() {
		return index.ancestor;
	}
}
