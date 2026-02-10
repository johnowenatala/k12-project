package cl.k12.core.model.entities;

import java.util.HashSet;
import java.util.Set;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import org.apache.tapestry5.beaneditor.NonVisual;

import cl.k12.core.model.JoinPolicy;

@Entity(name="`Group`")
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"name","site_id"}))
@Inheritance(strategy=InheritanceType.JOINED)
public final class Group implements Comparable<Group> {

	@Id
	@GeneratedValue
	@NonVisual
	private int id;
	
	@ManyToOne(fetch=FetchType.LAZY)
	private Site site;

	@Basic(optional=false)
	private String name;
	
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(
		uniqueConstraints= @UniqueConstraint(columnNames= {"groups_id","users_id"}),
		joinColumns=@JoinColumn(name="groups_id"),
		inverseJoinColumns= @JoinColumn(name="users_id"))
	private Set<User> users = new HashSet<User>();   
	
	//TODO: ok, hay usuarios dueños, pero... 
	//¿como un usuario sabe que es dueño de un grupo? 
	//¿un usuario que es dueño de un grupo no es también integrante del mismo?
	//el set inverso, un usuario debiera tener en la lista de sus grupos a los que pertenece y de los que es
	// dueño, ¿junto o separado? ¿como mantenerlo sincronizado? ... bueno, muchas dudas que estoy seguro
	// estarás muy feliz de resolver, Raúl.
	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(
		name = "GroupOwners",
		uniqueConstraints= @UniqueConstraint(columnNames= {"groups_id","users_id"}),
		joinColumns=@JoinColumn(name="groups_id"),
		inverseJoinColumns= @JoinColumn(name="users_id"))
	private Set<User> ownerUsers = new HashSet<User>();
	
	@Column(nullable=false)
	@Enumerated(EnumType.ORDINAL)
	private JoinPolicy joinPolicy = JoinPolicy.OPEN;
	
	@Basic(optional=false)
	private boolean system = false;

	public Group() {
	}
	public Group(JoinPolicy joinPolicy, String name, boolean system, Site site) {
		this.joinPolicy = joinPolicy;
		this.name = name;
		this.system = system;
		this.site = site;
	}
	
    public int getId() {
		return id;
	}

	public Site getSite() {
		return site;
	}
	
	public void setSite(Site site) {
		this.site = site;
	}
    
	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	public Set<User> getUsers() {
		return users;
	}
	
	public Set<User> getOwnerUsers() {
		return ownerUsers;
	}
	
	public JoinPolicy getJoinPolicy() {
		return joinPolicy;
	}

	public void setJoinPolicy(JoinPolicy joinPolicy) {
		this.joinPolicy = joinPolicy;
	}

	public boolean isSystem() {
		return system;
	}

	public void setSystem(boolean system) {
		this.system = system;
	}

	@Override
	public String toString() {
		return this.getName() + "-" + this.getId();
	}
	
	public int compareTo(Group o) {
		if (this == o) {
			return 0;
		}
		if (o.getId() == getId() && getId() == 0) {
			return hashCode() - o.hashCode();
		}
		if (getId() == 0) {
			return -1;
		}
		if (o.getId() == 0) {
			return 1;
		}
		return getName().compareTo(o.getName());
	}
}

