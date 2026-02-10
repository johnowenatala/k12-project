package cl.k12.core.model.entities;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity
public final class Registry {

	@Id
	@GeneratedValue
	private long id;
	
	@ManyToOne(optional=false)
	private Site site;
	
	@ManyToOne(fetch=FetchType.LAZY,optional=true)
	private User user;
	
	@Column(nullable=false)
	@Temporal(TemporalType.TIMESTAMP)
	private Date datetime;
	
	@Basic(optional=false)
	private String resource;
	
	@Basic(optional=false)
	private String actionName;
	
	@Basic(optional=false)
	private String actionRequiredAccessLevel;
	
	@Basic(optional=false)
	private String actionExtension;
	
	@Basic(optional=false)
	private String relatedObjects;

	@ManyToOne(optional=true)
	private Resource resourceReference;

	@ManyToOne(optional=true)
	private ExtensionHeader actionExtensionReference;

	public Registry() {
	}

	public Registry(Site site, User user, Date datetime, String resource,
			String actionName, String actionRequiredAccessLevel,
			String actionExtension, String relatedObjects,
			Resource resourceReference, ExtensionHeader actionExtensionReference) {
		this.site = site;
		this.user = user;
		this.datetime = datetime;
		this.resource = resource;
		this.actionName = actionName;
		this.actionRequiredAccessLevel = actionRequiredAccessLevel;
		this.actionExtension = actionExtension;
		this.relatedObjects = relatedObjects;
		this.resourceReference = resourceReference;
		this.actionExtensionReference = actionExtensionReference;
	}

	public long getId() {
		return id;
	}

	public Site getSite() {
		return site;
	}

	public User getUser() {
		return user;
	}

	public Date getDatetime() {
		return datetime;
	}

	public String getResource() {
		return resource;
	}

	public String getActionName() {
		return actionName;
	}

	public String getActionRequiredAccessLevel() {
		return actionRequiredAccessLevel;
	}

	public String getActionExtension() {
		return actionExtension;
	}

	public String getRelatedObjects() {
		return relatedObjects;
	}

	public Resource getResourceReference() {
		return resourceReference;
	}

	public ExtensionHeader getActionExtensionReference() {
		return actionExtensionReference;
	}

}
