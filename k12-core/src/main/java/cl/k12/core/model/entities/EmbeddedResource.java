package cl.k12.core.model.entities;

import static javax.persistence.FetchType.LAZY;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

/**
 * @author John Owen
 *
 */
@Entity
@Inheritance(strategy=InheritanceType.JOINED)
public class EmbeddedResource implements Cloneable {

	@Id
	@GeneratedValue
	private long id;
	
	@Transient
	private long sourceId = 0;
	
	@Basic()
	private long size;
	
	@ManyToOne(fetch=LAZY,optional=false)
	private Site site;

	@ManyToOne(fetch=LAZY,optional=false)
	@JoinColumn(nullable=false)
	private EmbeddedResourceType type;
	
	@ManyToOne(optional=true)
	private EmbeddedResourceContainer embeddedResourceContainer;
	
	@Column(name="embeddedResourceIndex")
	private int embeddedResourceIndex;
	
	@ManyToOne(optional=false)
	private Resource resource;
	
	public long getId() {
		return id;
	}
	@Transient
	public long getSourceId() {
		return sourceId;
	}

	public Site getSite() {
		return site;
	}
	
	public void setSite(Site site) {
		this.site = site;
	}

	public EmbeddedResourceType getType() {
		return type;
	}
	
	public EmbeddedResourceContainer getEmbeddedResourceContainer() {
		return embeddedResourceContainer;
	}
	public void setEmbeddedResourceContainer(EmbeddedResourceContainer embeddedResourceContainer) {
		this.embeddedResourceContainer = embeddedResourceContainer;
	}

	public int getEmbeddedResourceIndex() {
		return embeddedResourceIndex;
	}
	public void setEmbeddedResourceIndex(int embeddedResourceIndex) {
		this.embeddedResourceIndex = embeddedResourceIndex;
	}
	
	public Resource getResource() {
		return resource;
	}
	
	public void setResource(Resource resource) {
		this.resource = resource;
	}
	
	public long getSize() {
		return size;
	}

	public void setSize(long size) {
		this.size = size;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		EmbeddedResource other = (EmbeddedResource) super.clone();
		other.sourceId = this.id;
		other.id = 0;
		other.embeddedResourceContainer = null;
		other.embeddedResourceIndex = -1;
		return other;
	}

	public void setType(EmbeddedResourceType type) {
		this.type = type;
	}
	
}
