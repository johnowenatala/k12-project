package cl.k12.core.model.entities;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToOne;

@Entity
@Inheritance(strategy=InheritanceType.JOINED)
public abstract class Profile {

	@Id
	@GeneratedValue
	private int id;
	
	@ManyToOne(fetch=FetchType.EAGER,optional=false)
	private UserSiteRelationship userSiteRelationship;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public UserSiteRelationship getUserSiteRelationship() {
		return userSiteRelationship;
	}
	public void setUserSiteRelationship(UserSiteRelationship userSiteRelationship) {
		this.userSiteRelationship = userSiteRelationship;
	}

	@Override
	public int hashCode() {
		if (id == 0) {
			return super.hashCode();
		}
		final int prime = 31;
		int result = 1;
		result = prime * result + id;
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		//
//		if (getClass() != obj.getClass()) {
//			return false;
//		}
		if (!(obj instanceof Profile)) {
			return false;
		}
		Profile other = (Profile) obj;
		if (id != 0 && id == other.id) {
			return true;
		}
		return false;
	}
	
	
}
