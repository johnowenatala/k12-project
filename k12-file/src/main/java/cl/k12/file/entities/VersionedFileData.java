package cl.k12.file.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.Transient;

import org.apache.tapestry5.upload.services.UploadedFile;

import cl.k12.core.model.RealFile;
import cl.k12.core.model.entities.VersionedResourceData;

@Entity
public class VersionedFileData extends VersionedResourceData {
	
	@Basic(optional=false)
	private long fileId;
	
	@Transient
	private RealFile file;
	
	@Transient
	private UploadedFile uploadedFile;
	
	public UploadedFile getUploadedFile() {
		return uploadedFile;
	}
	public void setUploadedFile(UploadedFile file) {
		uploadedFile = file;
	}
	
	public long getFileId() {
		return fileId;
	}

	public void setFileId(long fileId) {
		this.fileId = fileId;
	}
	
	public RealFile getFile() {
		return file;
	}

	public void setFile(RealFile file) {
		this.file = file;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		VersionedFileData other = (VersionedFileData)super.clone();
		other.fileId = 0;
		other.uploadedFile = null;
		return other;
	}
}
