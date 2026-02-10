package cl.k12.document.entities;

import javax.persistence.Entity;

import cl.k12.core.model.entities.Resource;

@Entity
public class Document extends Resource {
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
}
