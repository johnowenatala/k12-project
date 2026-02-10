package cl.k12.core.model.entities;

import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToOne;
import javax.persistence.MapKeyJoinColumn;

import org.hibernate.annotations.Sort;
import org.hibernate.annotations.SortType;

import cl.k12.core.model.AccessLevel;

@Entity
public final class ResourcePermission implements Cloneable {

	@Id
	@GeneratedValue
	private long id;
	

	@Column(nullable=false)
	@Enumerated(EnumType.ORDINAL)
	private AccessLevel everyoneAccess;

	@Column(nullable=false)
	@Enumerated(EnumType.ORDINAL)
	private AccessLevel usersAccess;

	@ElementCollection(fetch = FetchType.LAZY)
	@MapKeyJoinColumn(name = "user")
	@Column(name = "accessLevel")
	@JoinTable(name = "UserAccessLevel", joinColumns = @JoinColumn(name = "resourcePermission"))
//	@Sort(type=SortType.NATURAL)
	private Map<User,AccessLevel> userAccessLevel;
//	private SortedMap<User,AccessLevel> userAccessLevel;

	@ElementCollection(fetch = FetchType.LAZY)
	@MapKeyJoinColumn(name = "`group`")
	@Column(name = "accessLevel")
	@JoinTable(name = "GroupAccessLevel", joinColumns = @JoinColumn(name = "resourcePermission"))
	@Sort(type=SortType.NATURAL)
	private SortedMap<Group,AccessLevel> groupAccessLevel;
	
	@ManyToOne(optional=false)
	private User owner;
	
	public ResourcePermission() {
		everyoneAccess = AccessLevel.NONE;
		usersAccess = AccessLevel.VIEW;
		userAccessLevel = new TreeMap<User, AccessLevel>();
		groupAccessLevel = new TreeMap<Group, AccessLevel>();
	}
	
	
	public ResourcePermission(AccessLevel everyoneAccess,
			AccessLevel usersAccess, User owner) {
		this();
		this.everyoneAccess = everyoneAccess;
		this.usersAccess = usersAccess;
		this.owner = owner;
	}


	public AccessLevel getEveryoneAccess() {
		return everyoneAccess;
	}

	public void setEveryoneAccess(AccessLevel everyoneAccess) {
		if (everyoneAccess == null) {
			this.everyoneAccess = AccessLevel.NONE;
		} else {
			this.everyoneAccess = everyoneAccess;
		}
	}

	public AccessLevel getUsersAccess() {
		return usersAccess;
	}

	public void setUsersAccess(AccessLevel usersAccess) {
		if (usersAccess == null) {
			this.usersAccess = AccessLevel.NONE;
		} else {
			this.usersAccess = usersAccess;
		}
	}
	public Map<User, AccessLevel> getUserAccessLevel() {
		return userAccessLevel;
	}
	public Map<Group, AccessLevel> getGroupAccessLevel() {
		return groupAccessLevel;
	}
	
	public User getOwner() {
		return owner;
	}
	public void setOwner(User owner) {
		this.owner = owner;
	}
		
	@Override
	public Object clone() throws CloneNotSupportedException {
		ResourcePermission other = (ResourcePermission) super.clone();
		other.id = 0;
		other.userAccessLevel = new TreeMap<User, AccessLevel>(userAccessLevel);
		other.groupAccessLevel = new TreeMap<Group, AccessLevel>(groupAccessLevel);
		return other;
	}
	
	@Override
	public String toString() {
		return getClass()+":"+id;
	}
}
