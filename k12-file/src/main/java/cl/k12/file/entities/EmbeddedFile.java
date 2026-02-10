package cl.k12.file.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.Transient;

import cl.k12.core.model.entities.EmbeddedResource;

@Entity
public class EmbeddedFile extends EmbeddedResource {
	
	@Basic(optional=false)
	private long fileId;
	
	@Transient
	private long sourceFileId;
		
	public long getFileId() {
		return fileId;
	}
	public void setFileId(long fileId) {
		this.fileId = fileId;
	}
	public long getSourceFileId() {
		return sourceFileId;
	}
		
	@Override
	public Object clone() throws CloneNotSupportedException {
		EmbeddedFile other = (EmbeddedFile)super.clone();
		other.fileId = 0;
		other.sourceFileId = fileId;
		return other;
	}
}
