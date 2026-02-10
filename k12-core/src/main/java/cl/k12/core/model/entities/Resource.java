package cl.k12.core.model.entities;

import static javax.persistence.FetchType.LAZY;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.ResourceVersion;

/**
 * @author John Owen
 *
 */
@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"site_id","name","parent_id"}))
@Inheritance(strategy=InheritanceType.JOINED)
public class Resource implements Cloneable {
	
	@Id
	@GeneratedValue
	private long id;
	
	@ManyToOne(fetch=LAZY,optional=false)
	private Site site;

	@Column(nullable=false)
	private String name;
	
	@ManyToOne(fetch=LAZY,optional=true)
	@JoinColumn(nullable=true)
	private Folder parent;
	
	@Column(nullable=false,updatable=false)//,insertable=false,columnDefinition=" TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private Date createdAt;

	@Column(nullable=false)
    private Date lastModified;

	@Column(nullable=true)
    private Date publishedDate;
	
	@ManyToOne(fetch=LAZY,optional=false)
	@JoinColumn(nullable=false)
	private ResourceType type;
	
	@OneToOne(fetch=LAZY,cascade=CascadeType.ALL,optional=false)
	private ResourcePermission permission;
    
	@Basic()
	private boolean dirty = false;
	
	@Transient
	private VersionedResourceData versionedResourceData;
	
	@Transient
	private ResourceVersion version;
	
    public Resource () {
    }

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Folder getParent() {
		return parent;
	}

	public void setParent(Folder parent) {
		this.parent = parent;
	}

	public Date getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	public Date getLastModified() {
		return lastModified;
	}

	public void setLastModified(Date lastModified) {
		this.lastModified = lastModified;
	}

	public Date getPublishedDate() {
		return publishedDate;
	}

	public void setPublishedDate(Date publishedDate) {
		this.publishedDate = publishedDate;
	}
	
	public ResourceType getType() {
		return type;
	}
	
	public void setType(ResourceType type) {
		this.type = type;
	}

	public Site getSite() {
		return site;
	}

	public void setSite(Site site) {
		this.site = site;
	}
	
	@Transient
	public VersionedResourceData getVersionedResourceData() {
		return versionedResourceData;
	}
	
	public void setVersionedResourceData(
			VersionedResourceData versionedResourceData) {
		this.versionedResourceData = versionedResourceData;
	}
	
	@Transient
	public ResourceVersion getVersion() {
		return version;
	}
	
	public void setVersion(ResourceVersion version) {
		this.version = version;
	}
	
	public boolean isDirty() {
		return dirty;
	}
	
	public void setDirty(boolean dirty) {
		this.dirty = dirty;
	}
	
	public boolean isVersioned() {
		return true;
	}
	
	public ResourcePermission getPermission() {
		return permission;
	}
	
	public void setPermission(ResourcePermission permission) {
		this.permission = permission;
	}
	
	public String getHumanSize() {
		if (versionedResourceData == null) {
			return "0";
		}
		String[] units = {"B","KB","MB","GB"};
		int currentUnit = 0;
		double size = versionedResourceData.getSize();
		while(size > 1024 && currentUnit < units.length) {
			size /= 1024;
			currentUnit++;
		}
		return Math.round(size*100)/100.0 + " " + units[currentUnit];
	}
	
	@Override
	public String toString() {
		return getId()+":"+getName();
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		Resource other = (Resource)super.clone();
		other.id = 0;
		other.createdAt = (Date)createdAt.clone();
		other.lastModified = (Date)lastModified.clone();
		other.publishedDate = (publishedDate == null) ? null : (Date)publishedDate.clone();
		other.permission = (ResourcePermission)permission.clone();
		other.versionedResourceData = null;
		return other;
	}
}

