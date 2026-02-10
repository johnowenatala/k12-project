package cl.k12.file.entities;

import javax.persistence.Entity;

import cl.k12.core.model.entities.Resource;

@Entity
public class File extends Resource {
	
//	@Override
//	public String getName() {
//		try {
//			return ((VersionedFileData)getVersionedResourceData()).getFile().getName();
//		} catch (RuntimeException e) {
//			return super.getName();
//		}
//	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
}
