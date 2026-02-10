package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;

@Entity
@Inheritance(strategy=InheritanceType.JOINED)
public class EmbeddedResourceContainer implements Cloneable {
	
	@Id
	@GeneratedValue
	private long id;
	
	@OneToMany(cascade=CascadeType.ALL,mappedBy="embeddedResourceContainer")
	@OrderColumn(name="embeddedResourceIndex")
	private List<EmbeddedResource> embeddedResources = new ArrayList<EmbeddedResource>();
	
	public long getId() {
		return id;
	}
	
	public List<EmbeddedResource> getEmbeddedResources() {
		return embeddedResources;
	}
	public void setEmbeddedResources(List<EmbeddedResource> embeddedResources) {
		this.embeddedResources = embeddedResources;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		EmbeddedResourceContainer other = (EmbeddedResourceContainer) super.clone();
		other.id = 0;
		other.embeddedResources = new ArrayList<EmbeddedResource>(embeddedResources.size());
		int index = 0;
		for (EmbeddedResource embeddedResource : embeddedResources) {
			EmbeddedResource newEmbeddedResource = (EmbeddedResource)embeddedResource.clone();
			newEmbeddedResource.setEmbeddedResourceContainer(other);
			newEmbeddedResource.setEmbeddedResourceIndex(index);
			other.embeddedResources.add(newEmbeddedResource);
			index++;
		}
		return other;
	}
}
