/**
 * 
 */
package cl.k12.core.services.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.ioc.ServiceResources;
import org.hibernate.Query;
import org.hibernate.Session;

import cl.k12.core.exceptions.CantCheckActionSecurityException;
import cl.k12.core.exceptions.CoreException;
import cl.k12.core.exceptions.NoSuchAdapterException;
import cl.k12.core.exceptions.WrongSiteConfigurationException;
import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.EmbeddedResourceExtension;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.Action;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.Menu;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteConfiguration;
import cl.k12.core.model.entities.Skin;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.ConfigurationFactory;
import cl.k12.core.services.TypesRegistry;

/**
 * @author Raul Montes
 * @author John Owen
 */
public final class ConfigurationFactoryImpl implements ConfigurationFactory {
	
	private ServiceResources serviceResources;
	private HibernateSessionManager sessionManager;
	private static final Map<String, ConfigurationImpl> configurations = new HashMap<String, ConfigurationImpl>();
	private Configuration emptyConfiguration = new EmptyConfiguration();

	public ConfigurationFactoryImpl(ServiceResources serviceResources, 
			HibernateSessionManager sessionManager, 
			TypesRegistry typesRegistry) {
		this.serviceResources = serviceResources;
		this.sessionManager = sessionManager;
	}
	
	public synchronized Configuration getConfiguration(String hostName) throws WrongSiteConfigurationException {
		ConfigurationImpl config = configurations.get(hostName);
		if(config == null) {
			try {
				config = load(hostName);
			} catch (WrongSiteConfigurationException e) {
				//en realidad actualmente el unico caso
				//conocido de que pase esto es que el sitio haya sido dado de baja
				throw e;
			} catch (CoreException e) {
				//esto no pasa en ningun caso conocido. 
				//Mejor que falle completamente, asi quedara un log al respecto
				throw new RuntimeException(e);
			}
			if (config != null) {
				configurations.put(hostName, config);
			} else {
				return emptyConfiguration;
			}
		} else {
			update(config,hostName);
		}
		try {
			return (Configuration)config.clone();
		} catch (CloneNotSupportedException e) {
			//esto no pasa en ningun caso conocido. 
			//Mejor que falle completamente, asi quedara un log al respecto
			throw new RuntimeException(e);
		}
	}
	
	@Deprecated
	public boolean hasConfigurationFor(String hostName) {
		if (configurations.containsKey(hostName)) {
			return true;
		}
		
		Session session = sessionManager.getSession();
		Query query;
		query = session.createQuery("SELECT count(site.currentConfiguration) " +
				"FROM Site as site " +
				"WHERE :hostname in elements(site.hostnames)");
		query.setParameter("hostname",hostName);
		long config = (Long)query.uniqueResult();
		if (config > 0) {
			return true;
		}
		if (hostName.endsWith("x")) {
			return false;
		}
		return hasConfigurationFor(hostName+"x");
	}
	public Site getSiteFor(String hostName) {
		
		Session session = sessionManager.getSession();
		Query query;
		query = session.createQuery("SELECT site " +
				"FROM Site as site " +
				"WHERE :hostname in elements(site.hostnames) " +
		"AND site.currentConfiguration is not null");
		query.setParameter("hostname",hostName);
		List results = query.list();
		if (results.isEmpty()) {
			return null;
		}
		Site status = (Site)results.get(0);
//		if (status == null) {
//			return SiteStatus.getDefault();
//		}
		return status;
	}
	
	private ConfigurationImpl load(String hostName) throws CoreException {
		ConfigurationImpl config = serviceResources.autobuild(ConfigurationImpl.class);
		config.setSiteConfiguration(getEntity(hostName));
		config.loadTransientData();
		config.checkConfiguration();
		return config;
	}
	
	private void update(ConfigurationImpl config, String hostName) throws WrongSiteConfigurationException {
		config.setSiteConfiguration(getEntity(hostName));
	}
	
	private SiteConfiguration getEntity(String hostName) {
		Session session = sessionManager.getSession();
		Query query;
		query = session.createQuery("SELECT site.currentConfiguration FROM Site as site WHERE :hostname in elements(site.hostnames)");
		query.setParameter("hostname",hostName);
		return (SiteConfiguration)query.uniqueResult();
	}
	
	private class EmptyConfiguration implements Configuration {

		@Override
		public ResourceExtension getExtension(ResourceType type) {
			return null;
		}

		@Override
		public EmbeddedResourceExtension getExtension(EmbeddedResourceType type) {
			return null;
		}

		@Override
		public Resource getIndexResource() {
			return null;
		}

		@Override
		public boolean loaded() {
			return false;
		}

		@Override
		public Site getSite() {
			return null;
		}

		@Override
		public Folder getRootFolder() {
			return null;
		}

		@Override
		public Folder getTrashFolder() {
			return null;
		}

		@Override
		public Skin getSkin() {
			return null;
		}

		@Override
		public EmbeddedResourceType getEmbeddedResourceTypeIfAvailable(String name, short version) {
			return null;
		}

		@Override
		public EmbeddedResourceType getLatestAvailableEmbeddedResourceType(String name) {
			return null;
		}

		@Override
		public ResourceType getLatestAvailableResourceType(String name) {
			return null;
		}

		@Override
		public ResourceType getResourceTypeIfAvailable(String name, short version) {
			return null;
		}

		@Override
		public EmbeddedResourceAdapter getLatestAvailableAdapter(String adapterName) throws NoSuchAdapterException {
			throw new NoSuchAdapterException();
		}

		@Override
		public AccessControlExtension getExtension(Action action) throws CantCheckActionSecurityException {
			throw new CantCheckActionSecurityException(action);
		}

		@Override
		public Action getActionIfAvailable(String name) {
			return null;
		}

		@Override
		public Menu getMainMenu() {
			return null;
		}

		@Override
		public SiteConfiguration getSiteConfigurationEntity() {
			return null;
		}
	}

}

