package cl.k12.core.model.entities;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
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
import javax.persistence.MapKeyJoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.OrderColumn;
import javax.persistence.Transient;

import org.hibernate.search.annotations.Field;

import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.SiteStatus;

@Entity
@Inheritance(strategy=InheritanceType.JOINED)
public abstract class Site {

	@Id
	@GeneratedValue
	private int id;

	@Field //indexado en school information
	@Column(nullable = false)
	private String name;
	
	@Enumerated(EnumType.STRING)
	private SiteStatus status;

	@Column(nullable = false, unique = true,updatable=false)
	private String webTrackingCode;
	
	@ElementCollection
	@JoinTable(name = "SiteHostname")
	@Column(name = "hostname", unique = true)
	@OrderColumn(name = "siteHostnameIndex")
	private String[] hostnames;

	@SuppressWarnings("unused")
	@OneToOne(optional = true, fetch = FetchType.LAZY)
	private SiteConfiguration currentConfiguration;

//	@CollectionOfElements(targetElement = Boolean.class, fetch = FetchType.LAZY)
//	@MapKeyManyToMany(targetEntity = Site.class, joinColumns = @JoinColumn(name = "friendSite"))
//	@Column(name = "trustedSite")
//	@JoinTable(name = "SiteFriend", joinColumns = @JoinColumn(name = "site"))
//	private Map<Site, Boolean> friendSites = new HashMap<Site, Boolean>();

	@ElementCollection(fetch = FetchType.LAZY)
	@MapKeyJoinColumn(name = "resourceType")
	@Column(name = "active")
	@JoinTable(name = "SiteResourceType", joinColumns = @JoinColumn(name = "site"))
	private Map<ResourceType,Boolean> availableResourceTypes = new HashMap<ResourceType, Boolean>();
	
	@ManyToMany(fetch=FetchType.LAZY)
	private Set<ExtensionHeader> availableExtensions = new HashSet<ExtensionHeader>();
	
	@OneToOne(fetch=FetchType.LAZY)
	private Folder rootFolder;
	
	@OneToOne(fetch=FetchType.LAZY)
	private Folder trashFolder;
	
//	@OneToOne
//	private Group adminGroup;
//	
//	@OneToOne
//	private Group moderatorGroup;
//	
//	@OneToOne
//	private Group moderatedGroup;
	
	public Site() {
	}
	
	public Site(String name, String[] hostnames) {
		this.name = name;
		this.hostnames = hostnames;
	}

//	public void setGroups(Group admin, Group moderator, Group moderated) {
//		adminGroup = admin;
//		moderatorGroup = moderator;
//		moderatedGroup = moderated;
//	}
	public void setConfiguration(SiteConfiguration config) {
		currentConfiguration = config;
	}
	public void setRootFolder(Folder rootFolder) {
		this.rootFolder = rootFolder;
	}
	public void setTrashFolder(Folder trashFolder) {
		this.trashFolder = trashFolder;
	}


	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
	
	/**
	 * @return the status
	 */
	public SiteStatus getStatus() {
		return status != null ? status : SiteStatus.getDefault();
	}

	public String getWebTrackingCode() {
		return webTrackingCode;
	}
	public void setWebTrackingCode(String webTrackingCode) {
		this.webTrackingCode = webTrackingCode;
	}
	
	public String[] getHostnames() {
		return hostnames;
	}
	
	public Folder getRootFolder() {
		return rootFolder;
	}
	
	public Folder getTrashFolder() {
		return trashFolder;
	}
	
//	public Group getAdminGroup() {
//		return adminGroup;
//	}
//	
//	public Group getModeratorGroup() {
//		return moderatorGroup;
//	}
//	
//	public Group getModeratedGroup() {
//		return moderatedGroup;
//	}
	
//	public void addFriend(Site friend, boolean trusted) {
//		synchronized (friendSites) {
//			friendSites.put(friend, trusted);
//		}
//	}
//
//	public void changeTrust(Site friend, boolean trusted) {
//		synchronized (friendSites) {
//			friendSites.put(friend, trusted);
//		}
//	}
//
//	public void removeFriend(Site friend) {
//		synchronized (friendSites) {
//			friendSites.remove(friend);
//		}
//	}
//
//	public Map<Site, Boolean> getFriendSites() {
//		synchronized (friendSites) {
//			return Collections.unmodifiableMap(friendSites);
//		}
//	}
	
	public Map<ResourceType,Boolean> getResourceTypes() {
		synchronized (availableResourceTypes) {
			return Collections.unmodifiableMap(availableResourceTypes);
		}
	}
	
	public ResourceType addResourceType(ResourceType resourceType) {
		synchronized (availableResourceTypes) {
			for (ResourceType oldResourceType : availableResourceTypes.keySet()) {
				if (oldResourceType.getName().equals(resourceType.getName())) {
					Boolean oldValue = availableResourceTypes.remove(oldResourceType);
					availableResourceTypes.put(resourceType, oldValue);
					return resourceType;
				}
			}
			availableResourceTypes.put(resourceType, false);
		}
		return resourceType;
	}

	public void removeResourceType(ResourceType resourceType) {
		synchronized (availableResourceTypes) {
			availableResourceTypes.remove(resourceType);
		}
	}
	
	public void activate(ResourceType resourceType) {
		synchronized (availableResourceTypes) {
			if (availableResourceTypes.containsKey(resourceType)) {
				availableResourceTypes.put(resourceType, true);
			}
		}
	}
	public void deactivate(ResourceType resourceType) {
		synchronized (availableResourceTypes) {
			if (availableResourceTypes.containsKey(resourceType)) {
				availableResourceTypes.put(resourceType, false);
			}
		}
	}

	public Set<ExtensionHeader> getExtensions() {
		synchronized (availableExtensions) {
			return Collections.unmodifiableSet(availableExtensions);
		}
	}

	public void addExtension(ExtensionHeader extensionInfo) {
		synchronized (availableExtensions) {
			for (ExtensionHeader oldExtensionInfo : availableExtensions) {
				if (oldExtensionInfo.getName().equals(extensionInfo.getName())) {
					availableExtensions.remove(oldExtensionInfo);
					break;
				}
			}
			availableExtensions.add(extensionInfo);
		}
	}

	public void removeExtension(ExtensionHeader extensionInfo) {
		synchronized (availableExtensions) {
			availableExtensions.remove(extensionInfo);
		}
	}

	@Override
	public String toString() {
		return id + ":" + name;
	}

//	@Override
//	public int hashCode() {
//		if (id == 0) {
//			return super.hashCode();
//		}
//		final int prime = 31;
//		int result = 1;
//		result = prime * result + id;
//		return result;
//	}

//	@Override
//	public boolean equals(Object obj) {
//		if (this == obj) {
//			return true;
//		}
//		if (obj == null) {
//			return false;
//		}
//		if (!(obj instanceof Site)) {
//			return false;
//		}
//		Site other = (Site) obj;
//		if (id != 0 && id == other.id) {
//			return true;
//		}
//		return false;
//	}
	
	
}
