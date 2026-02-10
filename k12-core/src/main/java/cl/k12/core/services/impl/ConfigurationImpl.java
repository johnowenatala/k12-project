package cl.k12.core.services.impl;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tapestry5.ioc.ServiceResources;

import cl.k12.core.annotations.Error;
import cl.k12.core.exceptions.CantCheckActionSecurityException;
import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.CoreException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.NoSuchAdapterException;
import cl.k12.core.exceptions.WrongSiteConfigurationException;
import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.EmbeddedResourceExtension;
import cl.k12.core.extensions.Extension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.AccessLevel;
import cl.k12.core.model.Action;
import cl.k12.core.model.Type;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Menu;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteConfiguration;
import cl.k12.core.model.entities.Skin;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ExtensionRegistry;

public class ConfigurationImpl implements Configuration, Cloneable {

	private SiteConfiguration configuration;
	
	private ServiceResources serviceResources;
	private ResourceExtension resourceExtensionError;
	private DAOFactory factory;
	private ExtensionRegistry extensionRegitry;
	
	private Map<String,String> adapterName2embeddedResourceAdaptersIds;
	
	private Map<ResourceType,String> resourceType2ResourceExtensionIds;
	
	private Map<EmbeddedResourceType,String> embeddedResourceType2EmbeddedResourceExtensionIds;
	
	private Map<Action,String> action2AccessControlExtensionIds;
	
	public ConfigurationImpl(
			ServiceResources serviceResources,
			@Error ResourceExtension resourceExtensionError,
			DAOFactory factory,
			ExtensionRegistry extensionRegitry
	) {
		this.serviceResources = serviceResources;
		this.resourceExtensionError = resourceExtensionError;
		this.factory = factory;
		this.extensionRegitry = extensionRegitry;
		resourceType2ResourceExtensionIds = new HashMap<ResourceType, String>();
		embeddedResourceType2EmbeddedResourceExtensionIds = new HashMap<EmbeddedResourceType, String>();
		adapterName2embeddedResourceAdaptersIds = new HashMap<String,String>();
		action2AccessControlExtensionIds = new HashMap<Action, String>();
	}
	public void setSiteConfiguration(SiteConfiguration configuration) throws WrongSiteConfigurationException {
		if (configuration == null) {
			throw new WrongSiteConfigurationException("Null site configuration", configuration);
		}
		this.configuration = configuration;
	}
	
	public void loadTransientData() throws CoreException {
		try {
			Map<ResourceType,Boolean> types = configuration.getSite().getResourceTypes();
			Map<String,Short> adaptersVersions = new HashMap<String, Short>();
			for (ExtensionHeader header : configuration.getSite().getExtensions()) {
				//TODO: verificar dependencias entre extensiones
				ExtensionType extensionType = header.getExtension();
				Extension extension = extensionRegitry.getExtension(header);
				
				switch (extensionType) {
					case ResourceExtension:
						for (ResourceType type : ((ResourceExtension)extension).types()) {
							if (!resourceType2ResourceExtensionIds.containsKey(type) && types.get(type) == Boolean.TRUE) {
								resourceType2ResourceExtensionIds.put(type, extension.getServiceId());
							}
						}
						break;
					case EmbeddedResourceExtension:
						for (EmbeddedResourceType type : ((EmbeddedResourceExtension)extension).types()) {
							if (!embeddedResourceType2EmbeddedResourceExtensionIds.containsKey(type)) {
								embeddedResourceType2EmbeddedResourceExtensionIds.put(type, extension.getServiceId());
							}
						}
						break;
				}
			}
			for (ExtensionType nonSiteFilteredExtensionType : ExtensionType.siteNonFilteredValues()) {					
				for (ExtensionHeader header : extensionRegitry.getExtensions(nonSiteFilteredExtensionType)) {
					//TODO: verificar dependencias entre extensiones
					ExtensionType extensionType = header.getExtension();
					Extension extension = extensionRegitry.getExtension(header);
					switch (extensionType) {
						case EmbeddedResourceAdapter:
							if (!adapterName2embeddedResourceAdaptersIds.containsKey(extension.name())
									|| extension.version() > adaptersVersions.get(extension.name())) {
								adaptersVersions.put(extension.name(), extension.version());
								adapterName2embeddedResourceAdaptersIds.put(extension.name(), extension.getServiceId());
							}
							break;
						case AccessControlExtension:
							for (Action action : ((AccessControlExtension)extension).actions()) {
								if (!action2AccessControlExtensionIds.containsKey(action)) {
									action2AccessControlExtensionIds.put(action, extension.getServiceId());
								}
							}
							break;
					}
				}
			}
		} catch( Exception e) {
			throw new CoreException(e);
		}
	}
	
	public void checkConfiguration() throws CoreException {
		
		List<Folder> rootFolders = Collections.emptyList();
		Folder folder;
		try {
			rootFolders = factory.getFolderDAO().findRootFoldersOnThisSite();
		} catch (Exception e) {
			throw new CoreException(new DatabaseException(e));
		}
		folder = configuration.getSite().getRootFolder();
		if (folder == null) {			
			throw new CoreException("Wrong configuration: missing root folder for this site!");
		}
		if (!rootFolders.contains(folder)) {
			throw new CoreException("Wrong configuration: rootFolder is not a valid root folder for it site!");
		}
		folder = configuration.getSite().getTrashFolder();
		if (folder == null) {			
			throw new CoreException("Wrong configuration: missing trash folder for this site!");
		}
		if (!rootFolders.contains(folder)) {
			throw new CoreException("Wrong configuration: trashFolder is not a valid trash folder for it site!");
		}
//		Group group = configuration.getSite().getAdminGroup();
//		if (group == null) {
//			throw new CoreException("Wrong configuration: missing system group administrators for this site!");
//		}
//		if (!group.isSystem()) {
//			throw new CoreException("Wrong configuration: administrators group must be a system group!");
//		}
//		if (group.getJoinPolicy()!= JoinPolicy.CONTROLLED) {
//			throw new CoreException("Wrong configuration: system group administrators must be a fully controlled group!");
//		}
//		group = configuration.getSite().getModeratorGroup();
//		if (group == null) {
//			throw new CoreException("Wrong configuration: missing system group moderators for this site!");
//		}
//		if (!group.isSystem()) {
//			throw new CoreException("Wrong configuration: moderators group must be a system group!");
//		}
//		if (group.getJoinPolicy()!= JoinPolicy.CONTROLLED) {
//			throw new CoreException("Wrong configuration: system group moderators must be a fully controlled group!");
//		}
//		group = configuration.getSite().getModeratedGroup();
//		if (group == null) {
//			throw new CoreException("Wrong configuration: missing system group moderated users for this site!");
//		}
//		if (!group.isSystem()) {
//			throw new CoreException("Wrong configuration: moderated users group must be a system group!");
//		}
//		if (group.getJoinPolicy()!= JoinPolicy.CONTROLLED) {
//			throw new CoreException("Wrong configuration: system group moderated users must be a fully controlled group!");
//		}
	}
	/* (non-Javadoc)
	 * @see cl.k12.core.services.Configuration#getExtension(cl.k12.core.resource.ResourceType)
	 */
	public ResourceExtension getExtension(ResourceType type) {
		try {
			String extensionServiceId = resourceType2ResourceExtensionIds.get(type);
			return serviceResources.getService(extensionServiceId, ResourceExtension.class);
		} catch (RuntimeException e) {
			return resourceExtensionError;
		}		
	}

	public EmbeddedResourceExtension getExtension(EmbeddedResourceType type) throws CantHandleEmbeddedResourceTypeException {
		try {
			String extensionServiceId = embeddedResourceType2EmbeddedResourceExtensionIds.get(type);
			return serviceResources.getService(extensionServiceId, EmbeddedResourceExtension.class);
		} catch (RuntimeException e) {
			throw new CantHandleEmbeddedResourceTypeException(type,e);
		}
	}
	
	public AccessControlExtension getExtension(Action action) throws CantCheckActionSecurityException {
		try {
			String extensionServiceId = action2AccessControlExtensionIds.get(action);
			AccessControlExtension extension = serviceResources.getService(extensionServiceId, AccessControlExtension.class);
			if (extension == null) {				
				throw new CantCheckActionSecurityException(action);
			}
			return extension;
		} catch (RuntimeException e) {
			throw new CantCheckActionSecurityException(action,e);
		}
	}
	
	public EmbeddedResourceAdapter getLatestAvailableAdapter(String adapterName) throws NoSuchAdapterException {
		try {
			String adapterId = adapterName2embeddedResourceAdaptersIds.get(adapterName);
			if (adapterId == null) {
				throw new NoSuchAdapterException();
			}
			EmbeddedResourceAdapter adapter = serviceResources.getService(adapterId, EmbeddedResourceAdapter.class);
			if (adapter == null) {
				throw new NoSuchAdapterException("Adapter service error!");
			}
			return adapter;
		} catch (Exception e) {
			throw new NoSuchAdapterException(e);
		}
	}
	
	public Action getActionIfAvailable(String name) {
		Action searching = new Action(name,AccessLevel.NONE);
		for (Action action : action2AccessControlExtensionIds.keySet()) {
			if (action.equals(searching)) {
				return action;
			}
		}
		return null;
	}
	
	public EmbeddedResourceType getEmbeddedResourceTypeIfAvailable(String name, short version) {
		return getTypeIfAvailable(name, version, embeddedResourceType2EmbeddedResourceExtensionIds.keySet(),EmbeddedResourceType.class);
	}
	
	public EmbeddedResourceType getLatestAvailableEmbeddedResourceType(String name) {
		return getLatestAvailableType(name, embeddedResourceType2EmbeddedResourceExtensionIds.keySet(),EmbeddedResourceType.class);
	}
	
	public ResourceType getResourceTypeIfAvailable(String name,
			short version) {
		return getTypeIfAvailable(name, version, resourceType2ResourceExtensionIds.keySet(),ResourceType.class);
	}
	
	public ResourceType getLatestAvailableResourceType(String name) {
		return getLatestAvailableType(name, resourceType2ResourceExtensionIds.keySet(),ResourceType.class);
	}
	
	<T extends Type> T getTypeIfAvailable(String name, short version, Collection<T> types, Class<T> clazz) {
		if (types.isEmpty()) {
			return null;
		}
		try {
			T searching = clazz.newInstance();
			searching.setName(name);
			searching.setVersion(version);
			for (T type : types) {
				if (type.equals(searching)) {
					return type;
				}
			}
		} catch (InstantiationException e) {
		} catch (IllegalAccessException e) {
		}
		return null;
	}
	
	<T extends Type> T getLatestAvailableType(String name, Collection<T> types, Class<T> clazz) {
		short latestVersion = -1;
		T latestAvailable = null;
		for (T type : types) {
			if (type.getName().equals(name) && type.getClass().equals(clazz) && type.getVersion() > latestVersion) {
				latestAvailable = type;
				latestVersion = type.getVersion();
			}
		}
		return latestAvailable;
	}
	
	public Resource getIndexResource() {
		return configuration.getIndexResource();
	}

	public boolean loaded() {
		return true;
	}

	public Site getSite() {
		return configuration.getSite();
	}
	
	public Skin getSkin() {
		return configuration.getSkin();
	}

	public Menu getMainMenu() {
		return configuration.getMainMenu();
	}
	
	public Folder getRootFolder() {
		return configuration.getSite().getRootFolder();
	}

	public Folder getTrashFolder() {
		return configuration.getSite().getTrashFolder();
	}
	
//	public Group getAdminGroup() {
//		return configuration.getSite().getAdminGroup();
//	}
//	
//	public Group getModeratedGroup() {
//		return configuration.getSite().getModeratedGroup();
//	}
//	
//	public Group getModeratorGroup() {
//		return configuration.getSite().getModeratorGroup();
//	}

	
//	public boolean isFriendSite(Site anotherSite) {
//		return isFriendSite(configuration.getSite(),anotherSite);
//	}
//	
//	public static boolean isFriendSite(Site thisSite, Site anotherSite) {
//		return thisSite.equals(anotherSite) || thisSite.getFriendSites().containsKey(anotherSite);
//	}
//	
//	public boolean isTrustedFriendSite(Site anotherSite) {
//		return isTrustedFriendSite(configuration.getSite(),anotherSite);
//	}
//	
//	public static boolean isTrustedFriendSite(Site thisSite, Site anotherSite) {
//		return thisSite.equals(anotherSite) || thisSite.getFriendSites().get(anotherSite) == Boolean.TRUE;
//	}

	public SiteConfiguration getSiteConfigurationEntity() {
		return configuration;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
}
