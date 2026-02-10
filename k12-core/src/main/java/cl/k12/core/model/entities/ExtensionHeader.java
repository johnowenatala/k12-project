package cl.k12.core.model.entities;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import cl.k12.core.extensions.ExtensionType;

@Entity
@Table(
		uniqueConstraints=
@UniqueConstraint(columnNames={"extension","name","version"})
)
public final class ExtensionHeader {
	
	@Id
	@GeneratedValue
    private int id;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable=false)
	private ExtensionType extension;
	
	@Column(nullable=false,length=30)
    private String name;
	
	@Column(nullable=false)
	private short version;
	
	public ExtensionHeader() {
		this(0,null,(short)0,null);
	}
	public ExtensionHeader(String name, short version, ExtensionType extension) {
		this(0,name,version, extension);
	}
	public ExtensionHeader(int id, String name, short version, ExtensionType extension) {
		this.id = id;
		this.name = name;
		this.version = version;
		this.extension = extension;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getName() {
		return name;
	}
	public short getVersion() {
		return version;
	}
	public ExtensionType getExtension() {
		return extension;
	}
	@Override
	public boolean equals(Object obj) {
		if (obj == this) {
			return true;
		}
		if (obj == null || !(obj instanceof ExtensionHeader)) {
			return false;
		}
		ExtensionHeader other = (ExtensionHeader) obj;
		return (name == null ? other.name == null : name.equals(other.name))
			&& (version == other.version) && (extension == other.extension);
	}
	@Override
	public int hashCode() {
		return (extension+":"+name+","+version).hashCode();
	}
	
	@Override
	public String toString() {
		return "ExtensionHeader{"+id+","+extension+","+name+","+version+"}";
	}
}
