package cl.k12.core.model.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import cl.k12.core.model.Type;

@Entity
@Table(
		uniqueConstraints=
			@UniqueConstraint(columnNames={"name","version"})
			)
public final class EmbeddedResourceType extends Type {

	public EmbeddedResourceType() {
		super();
	}
	public EmbeddedResourceType(String name, 
			short version) {
		super(name,version);
	}
	public EmbeddedResourceType(String name, 
			short version, 
			String humanName,
			String iconPath) {
		super(name,version,humanName,iconPath);
	}

	@Id
	@GeneratedValue
	public int getId() {
		return super.getId();
	}
	@Basic
	public String getName() {
		return super.getName();
	}
	@Basic
	public short getVersion() {
		return super.getVersion();
	}
}
