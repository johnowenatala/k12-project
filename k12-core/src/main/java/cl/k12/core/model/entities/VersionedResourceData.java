package cl.k12.core.model.entities;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;

@Entity
@Inheritance(strategy=InheritanceType.JOINED)
public class VersionedResourceData implements Cloneable {

	@Id
	@GeneratedValue
    private long id;
    
	@Column(nullable=false)
	private long size;

    public long getSize () {
        return size;
    }

    public void setSize (long size) {
        this.size = size;
    }

    public long getId () {
        return id;
    }

    public void setId (long id) {
        this.id = id;
    }

//    public String toString() {
//    	return id + ":" + size;
//    }
    
    @Override
    public Object clone() throws CloneNotSupportedException {
    	VersionedResourceData otherVRD = (VersionedResourceData)super.clone();
    	otherVRD.id = 0;
    	return otherVRD;
    }
}

