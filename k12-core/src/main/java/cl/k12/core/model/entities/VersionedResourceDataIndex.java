package cl.k12.core.model.entities;

import java.io.Serializable;

import javax.persistence.CascadeType;
import javax.persistence.Embeddable;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

import cl.k12.core.model.ResourceVersion;

@Entity
public final class VersionedResourceDataIndex {

	@Id
	@Embedded
	private Index index;
	
	@Embeddable
	public static class Index implements Serializable {
		
		private static final long serialVersionUID = -1470784760484313354L;

		@ManyToOne(optional=false)
		private Resource resource;
		
		@Enumerated(EnumType.ORDINAL)
		private ResourceVersion version;
		
		public Index() {
		}
		public Index(Resource resource, ResourceVersion version) {
			this.resource = resource;
			this.version = version;
		}
	}
	
	@OneToOne(optional=false,cascade={CascadeType.MERGE,CascadeType.PERSIST,CascadeType.REFRESH})
	private VersionedResourceData versionedResourceData;

	public VersionedResourceDataIndex() {
		index = new Index();
	}
	public VersionedResourceDataIndex(Resource resource, 
			ResourceVersion version, 
			VersionedResourceData versionedResourceData) {
		index = new Index(resource,version);
		this.versionedResourceData = versionedResourceData;
	}
	

	public Resource getResource() {
		return index.resource;
	}

	public void setResource(Resource resource) {
		index.resource = resource;
	}

	public ResourceVersion getVersion() {
		return index.version;
	}

	public void setVersion(ResourceVersion version) {
		index.version = version;
//		index = new Index(index.resource,version);
	}

	public VersionedResourceData getVersionedResourceData() {
		return versionedResourceData;
	}

	public void setVersionedResourceData(VersionedResourceData versionedResourceData) {
		this.versionedResourceData = versionedResourceData;
	}
	
	
}
