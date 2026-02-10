package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToMany;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import org.apache.tapestry5.beaneditor.NonVisual;
import org.apache.tapestry5.beaneditor.Validate;

import cl.k12.core.util.Encrypter;

/**
 * El usuario NO DEBE extenderse
 * @author john
 *
 */
@Entity
@Inheritance(strategy=InheritanceType.JOINED)
public class User implements Comparable<User>, Cloneable {
	
	@SuppressWarnings("unchecked")
	public static final User ANONYMOUS = new User("invitado","nobody@k12.cl",false,false,"Invitado",(Set<Group>)Collections.EMPTY_SET) {

		
		@Override
		public int hashCode() {
			return -1;
		}
		@Override
		public boolean equals(Object user) {
			return user == this;
		}
		@Override
		public String toString() {
			return getUsername();
		}
		
		@Override
		public void setId(int id) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setUsername(String username) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setEmail(String email) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setRut(String rut) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setPlainPassword(String plainPassword) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setActive(boolean active) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setModifiable(boolean modifiable) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setDisplayName(String displayName) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setFirstName(String firstName) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setLastName(String lastName) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setSecondLastName(String secondLastName) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setBirthday(Date birthday) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void setGroups(Set<Group> groups) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void addGroup(Group group) {
			throw new UnsupportedOperationException();
		}
		@Override
		public void removeGroup(Group group) {
			throw new UnsupportedOperationException();
		}
//		@Override
//		public void setSite(Site site) {
//			throw new UnsupportedOperationException();
//		}
	};
	
	@Id
	@GeneratedValue
	@NonVisual
	private int id;
	
	@Column(unique=true,nullable=false)
	private String username;

	@Column(unique=true)
	private String email;

	@Column(unique=true)
	@Validate("rut")
	private String rut;
	
	@Transient
	private String plainPassword;
	
	@Basic(optional=false,fetch=FetchType.LAZY)
	@NonVisual
	private String password;

	@Basic(optional=false)
	private boolean active = true;

	@Basic(optional=false)
	private boolean modifiable = true;
	
	@NonVisual
	private Boolean advanced;

	@Basic
	private String displayName;
	
	@Basic
	@Validate("required")
	private String firstName;

	@Basic
	@Validate("required")
	private String lastName;

	@Basic
	private String secondLastName;
	
	@Basic
	@Column(length=20)
	@Validate("phoneNumber")
	private String phoneNumber;
	
	@Basic
	@Column(length=20)
	@Validate("phoneNumber")
	private String cellNumber;

	@Temporal(TemporalType.DATE)
	private Date birthday;

	@ManyToMany(mappedBy="users",fetch=FetchType.LAZY)
	private Set<Group> groups = new HashSet<Group>();

//	@ManyToOne(fetch=FetchType.LAZY)
//	private Site site;
	
	@OneToMany(fetch=FetchType.LAZY,mappedBy="user")
	@OrderBy("site asc")
	private List<UserSiteRelationship> profiles;

	public User() {
//		this(0,"",null,null,
//				null,"",true,
//				true,null,null,
//				null,null,null,
//				new HashSet<Group>(),null);
		this.profiles = new ArrayList<UserSiteRelationship>();
	}
	
	private User(String username, String email, boolean active,
			boolean modifiable, String displayName, Set<Group> groups) {
		this(0,username,email,null,
				null,"",active,
				modifiable,displayName,null,
				null,null,null,
				groups);
	}

	private User(int id, String username, String email, String rut,
			String plainPassword, String password, boolean active,
			boolean modifiable, String displayName, String firstName,
			String lastName, String secondLastName, Date birthday,
			Set<Group> groups) {
		this.id = id;
		this.username = username;
		this.email = email;
		this.rut = rut;
		this.plainPassword = plainPassword;
		this.password = password;
		this.active = active;
		this.modifiable = modifiable;
		this.displayName = displayName;
		this.firstName = firstName;
		this.lastName = lastName;
		this.secondLastName = secondLastName;
		this.birthday = birthday;
		this.groups = groups;
		this.profiles = new ArrayList<UserSiteRelationship>();
//		this.site = site;
	}


	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}
	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}

	public String getRut() {
		return rut;
	}
	public void setRut(String rut) {
		this.rut = rut;
	}

	public String getPlainPassword() {
		return plainPassword;
	}

	public void setPlainPassword(String plainPassword) {
		this.plainPassword = plainPassword;
		String encryptedPassword = Encrypter.SHA256(plainPassword); 
		if(encryptedPassword != null) {
			this.password = encryptedPassword;
		}
	}

	public String getPassword() {
		return password;
	}
	
	public boolean isActive() {
		return active;
	}
	public void setActive(boolean active) {
		this.active = active;
	}

	public boolean isModifiable() {
		return modifiable;
	}
	public void setModifiable(boolean modifiable) {
		this.modifiable = modifiable;
	}
	
	public boolean isAdvanced() {
		return advanced == null ? false : advanced; 
	}

	public String getDisplayName() {
		if(displayName == null || displayName.isEmpty()) {
			return username;
		}
		return displayName;
	}
	public void setDisplayName(String displayName) {
		this.displayName = displayName;
	}

	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getSecondLastName() {
		return secondLastName;
	}
	public void setSecondLastName(String secondLastName) {
		this.secondLastName = secondLastName;
	}

	/**
	 * @return the phoneNumber
	 */
	public String getPhoneNumber() {
		return phoneNumber;
	}
	/**
	 * @param phoneNumber the phoneNumber to set
	 */
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	/**
	 * @return the cellNumber
	 */
	public String getCellNumber() {
		return cellNumber;
	}
	/**
	 * @param cellNumber the cellNumber to set
	 */
	public void setCellNumber(String cellNumber) {
		this.cellNumber = cellNumber;
	}
	
	public Date getBirthday() {
		return birthday;
	}
	public void setBirthday(Date birthday) {
		this.birthday = birthday;
	}
	
	public Set<Group> getGroups() {
		//TODO: a ver si esto de los grupos se puede simplificar
		return Collections.unmodifiableSet(groups);
	}
	public void setGroups(Set<Group> groups) {
		//TODO: a ver si esto de los grupos se puede simplificar
		Set<Group> toEliminate = new HashSet<Group>();
		for(Group group : this.groups) {
			if(!groups.contains(group)) {
				toEliminate.add(group);
			}
		}
		for(Group group : toEliminate) {			
				this.groups.remove(group);
				group.getUsers().remove(this);
		}
		for(Group group : groups) {
			if(!this.groups.contains(group)) {
				this.groups.add(group);
				group.getUsers().add(this);
			}
		}
	}
	@Transient
	public void addGroup(Group group) {
		//TODO: a ver si esto de los grupos se puede simplificar
		if(groups.contains(group)) return;
		groups.add(group);
		group.getUsers().add(this);
	}
	@Transient
	public void removeGroup(Group group) {
		//TODO: a ver si esto de los grupos se puede simplificar
		if(!groups.contains(group)) return;
		groups.remove(group);
		group.getUsers().remove(this);
	}

//	public Site getSite() {
//		return site;
//	}
//	public void setSite(Site site) {
//		this.site = site;
//	}
	
	public List<UserSiteRelationship> getProfiles() {
		return profiles;
	}
	
	@Override
	public String toString() {
		return getId() + ":" + getUsername();
	}
	
//	@Override
//	public boolean equals(Object user) {
//		if(this == user) return true;
//		if(user == null || !(user instanceof User)) return false;
//		return (((User)user).getId() == getId() && getId() != 0 );
//	}
//
//	@Override
//	public int hashCode() {
//		return getId() != 0 ? 97^getId() : super.hashCode();
//	}

	@Override
	public int hashCode() {
		if (getId() == 0) {
			return super.hashCode();
		}
		final int prime = 31;
		int result = 1;
		result = prime * result + getId();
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
		if (!(obj instanceof User)) {
			return false;
		}
		User other = (User) obj;
		if (getId() != 0 && getId() == other.getId()) {
			return true;
		}
		return false;
	}
	
	
	public int compareTo(User o) {
		if (this.equals(o)) {
			return 0;
		}
		//hay 4 casos en que son distintos:
		//a) ambos tienen id 0
		if (o.getId() == getId() && getId() == 0) {
			return hashCode() - o.hashCode();
		}
		//b) uno tiene id 0
		if (getId() == 0) {
			return -1;
		}
		//c) otro tiene id 0
		if (o.getId() == 0) {
			return 1;
		}
		//d) ninguno tiene id 0, pero tienen ids distintos.
		//en este caso, ordenamos por displayName
		int displayCompare = getDisplayName().compareTo(o.getDisplayName());
		//ok, ordenamos por displayName
		if (displayCompare != 0) {
			return displayCompare;
		}
		//ups, su displayName dicen que son iguales, pero son distintos. ordenamos por id no+
		return getId() - o.getId();
	}
	
	/***
	 * Retorna el nombre completo del usuario, en orden Nombre, Primer Apellido,
	 * Segundo Apellido, si es que estos existen.
	 * 
	 * @return
	 */
	@Transient
	public String getCompleteName() {
		String completeName = (firstName != null ? firstName : "")
				+ " "
				+ (lastName != null ? lastName : "")
				+ " "
				+ (secondLastName != null ? secondLastName : "");
		completeName.replaceAll(" {2,}", " ");
		completeName = completeName.trim();
		if (completeName.isEmpty()) {
			return getDisplayName();
		}
		return completeName;
	}
	
	@Override
	protected Object clone() {
		throw new UnsupportedOperationException("To clone a User is not allowed");
//		return new User(0,username,email,rut,
//				"","",active,
//				modifiable,displayName,firstName,
//				lastName,secondLastName,birthday,
//				new HashSet<Group>(groups));
	}
	
}

