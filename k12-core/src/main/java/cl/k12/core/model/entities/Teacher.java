package cl.k12.core.model.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;

@Entity
public final class Teacher extends Profile {

	@Basic(optional=true)
	private Boolean master;
	
	/**
	 * @return the master
	 */
	public boolean isMaster() {
		return Boolean.TRUE.equals(master);
	}
	/**
	 * @param master the master to set
	 */
	public void setMaster(Boolean master) {
		this.master = master;
	}
	
	/* (non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return getClass().getName()+":"+master;
	}
}
