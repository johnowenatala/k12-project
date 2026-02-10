package cl.k12.core.model.entities;

import javax.persistence.Entity;

@Entity
public final class Parent extends Profile {

	/* (non-Javadoc)
	 * @see cl.k12.core.model.entities.Profile#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		if (!(obj instanceof Parent)) {
			return false;
		}
		return super.equals(obj);
	}
	
}
