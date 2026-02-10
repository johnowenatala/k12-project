package cl.k12.core.model.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.Enumerated;

import cl.k12.core.model.GenericProfileType;

@Entity
public final class GenericProfile extends Profile {

	@Enumerated
	@Basic(optional=false)
	private GenericProfileType type;

	public GenericProfileType getType() {
		return type;
	}

	public void setType(GenericProfileType type) {
		this.type = type;
	}
	
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return getClass().getName()+":"+type;
	}
}
