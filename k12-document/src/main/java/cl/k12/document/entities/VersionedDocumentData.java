package cl.k12.document.entities;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.OneToOne;
import javax.persistence.Transient;

import cl.k12.core.model.entities.EmbeddedResourceContainer;
import cl.k12.core.model.entities.SimpleTextEmbeddedResourceContainer;
import cl.k12.core.model.entities.VersionedResourceData;

@Entity
public class VersionedDocumentData extends VersionedResourceData {
	
	@Basic(optional=false)
	private String title;
	
	@OneToOne(optional=false,cascade=CascadeType.ALL)
	private SimpleTextEmbeddedResourceContainer container;
	
	public VersionedDocumentData() {
	}
	
	public String getTitle() {
		return title;
	}
	
	public void setTitle(String title) {
		this.title = title;
	}
	
	public String getBody() {
		return container.getText();
	}
	
	public void setBody(String body) {
		container.setText(body);
	}
	
	public void setContainer(SimpleTextEmbeddedResourceContainer container) {
		this.container = container;
	}
	
	@Transient
	public EmbeddedResourceContainer getEmbeddedResourceContainer() {
		return container;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		VersionedDocumentData other = (VersionedDocumentData)super.clone();
		other.container = (SimpleTextEmbeddedResourceContainer)container.clone();
		return other;
	}
}
