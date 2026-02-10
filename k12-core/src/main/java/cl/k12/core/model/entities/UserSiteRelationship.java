package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import cl.k12.core.model.UserSiteRelationshipType;

@Entity
@Table(uniqueConstraints= {@UniqueConstraint(columnNames={UserSiteRelationship.USER_COLUMN,UserSiteRelationship.SITE_COLUMN})})
public final class UserSiteRelationship {

	static final String USER_COLUMN = "user_id";
	static final String SITE_COLUMN = "site_id";

	@Id
	@GeneratedValue
	private int id;
	
	@ManyToOne(fetch=FetchType.EAGER,optional=false)
	@JoinColumn(name=USER_COLUMN)
	private User user;
	
	@ManyToOne(fetch=FetchType.LAZY,optional=false)
	@JoinColumn(name=SITE_COLUMN)
	private Site site;
	
	@Enumerated(EnumType.ORDINAL)
	private UserSiteRelationshipType type;
	
	@OneToMany(fetch=FetchType.EAGER,mappedBy="userSiteRelationship",cascade={CascadeType.ALL})
	@OrderBy
	private List<Profile> profiles;

	public UserSiteRelationship() {
		profiles = new ArrayList<Profile>();
	}
	
	
	
	/**
	 * @param user
	 * @param site
	 * @param type
	 */
	public UserSiteRelationship(User user, Site site, UserSiteRelationshipType type) {
		this();
		this.user = user;
		this.site = site;
		this.type = type;
	}



	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Site getSite() {
		return site;
	}

	public void setSite(Site site) {
		this.site = site;
	}

	public List<Profile> getProfiles() {
		return profiles;
	}

	public UserSiteRelationshipType getType() {
		if (type == null) {
			return UserSiteRelationshipType.NONE;
		}
		return type;
	}

	public void setType(UserSiteRelationshipType type) {
		if (type == UserSiteRelationshipType.NONE) {
			type = null;
		}
		this.type = type;
	}
	
}
