package cl.k12.core.model.dao.impl;

import java.io.Serializable;

import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.chenillekit.hibernate.daos.GenericDAO;
import org.chenillekit.hibernate.factories.AbstractHibernateDAOFactory;
import org.slf4j.Logger;

import cl.k12.core.extensions.folder.dao.FolderDAO;
import cl.k12.core.extensions.folder.services.FolderModule;
import cl.k12.core.model.dao.EmbeddedResourceDAO;
import cl.k12.core.model.dao.EmbeddedResourceTypeDAO;
import cl.k12.core.model.dao.ExtensionHeaderDAO;
import cl.k12.core.model.dao.FileDAO;
import cl.k12.core.model.dao.GeneratedAssetDAO;
import cl.k12.core.model.dao.GroupDAO;
import cl.k12.core.model.dao.MenuDAO;
import cl.k12.core.model.dao.MenuItemDAO;
import cl.k12.core.model.dao.MessageBoxDAO;
import cl.k12.core.model.dao.MessageDAO;
import cl.k12.core.model.dao.ModerationInfoDAO;
import cl.k12.core.model.dao.ProfileDAO;
import cl.k12.core.model.dao.RegistryDAO;
import cl.k12.core.model.dao.ResourceDAO;
import cl.k12.core.model.dao.ResourceIndexDAO;
import cl.k12.core.model.dao.ResourceTypeDAO;
import cl.k12.core.model.dao.SchoolInformationDAO;
import cl.k12.core.model.dao.SiteDAO;
import cl.k12.core.model.dao.SiteNotificationContainerDAO;
import cl.k12.core.model.dao.SiteNotificationDAO;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.dao.SkinDAO;
import cl.k12.core.model.dao.UserDAO;
import cl.k12.core.model.dao.VersionedResourceDataIndexDAO;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.SiteLoader;

public final class DAOFactoryImpl extends AbstractHibernateDAOFactory implements DAOFactory {

	private SiteLoader siteLoader;
	
	private HibernateSessionManager hsm;
	
    public DAOFactoryImpl (Logger serviceLog, HibernateSessionManager sessionManager, org.hibernate.Session session, SiteLoader siteLoader) {
    	super(serviceLog,session);
    	this.siteLoader = siteLoader;
    	this.hsm = sessionManager;
    }

    public void commit() {
		hsm.commit();
	}
    
    public void flush() {
		hsm.getSession().flush();
	}

	public EmbeddedResourceDAO getEmbeddedResourceDAO() {
		return (EmbeddedResourceDAO)instantiateDAO(EmbeddedResourceHibernateDAO.class);
	}

	public EmbeddedResourceTypeDAO getEmbeddedResourceTypeDAO () {
		return (EmbeddedResourceTypeDAO)instantiateDAO(EmbeddedResourceTypeHibernateDAO.class);
	}

	public ExtensionHeaderDAO getExtensionHeaderDAO() {
    	return (ExtensionHeaderDAO)instantiateDAO(ExtensionHeaderHibernateDAO.class);
    }
	
	public FileDAO getFileDAO () {
	    return (FileDAO)instantiateDAO(FileHibernateDAO.class);
	}

	public FolderDAO getFolderDAO () {
		return FolderModule.buildDAO(this);
	}
	
	public GeneratedAssetDAO getGeneratedAssetDAO() {
		return (GeneratedAssetDAO)instantiateDAO(GeneratedAssetHibernateDAO.class);
	}
	
	public GroupDAO getGroupDAO() {
		return (GroupDAO)instantiateDAO(GroupHibernateDAO.class);
	}

    public MenuDAO getMenuDAO() {
		return (MenuDAO)instantiateDAO(MenuHibernateDAO.class);
	}
    
    public MenuItemDAO getMenuItemDAO() {
		return (MenuItemDAO)instantiateDAO(MenuItemHibernateDAO.class);
	}
    
    public MessageDAO getMessageDAO() {
    	return (MessageDAO)instantiateDAO(MessageHibernateDAO.class);
    }

	public MessageBoxDAO getMessageBoxDAO() {
		return (MessageBoxDAO)instantiateDAO(MessageBoxHibernateDAO.class);
	}
	
	public ModerationInfoDAO getModerationInfoDAO() {
		return (ModerationInfoDAO)instantiateDAO(ModerationInfoHibernateDAO.class);
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.services.DAOFactory#getProfileDAO()
	 */
	@Override
	public ProfileDAO getProfileDAO() {
		return (ProfileDAO)instantiateDAO(ProfileHibernateDAO.class);
	}
	
	public RegistryDAO getRegistryDAO() {
		return (RegistryDAO)instantiateDAO(RegistryHibernateDAO.class);
	}
	
	public ResourceDAO getResourceDAO() {
		return (ResourceDAO)instantiateDAO(ResourceHibernateDAO.class);
	}
	
	public ResourceIndexDAO getResourceIndexDAO() {
		return (ResourceIndexDAO)instantiateDAO(ResourceIndexHibernateDAO.class);
	}

	public ResourceTypeDAO getResourceTypeDAO () {
        return (ResourceTypeDAO)instantiateDAO(ResourceTypeHibernateDAO.class);
    }

	public SchoolInformationDAO getSchoolInformationDAO() {
		return (SchoolInformationDAO)instantiateDAO(SchoolInformationHibernateDAO.class);
	}
	
	public SiteDAO getSiteDAO() {
        return (SiteDAO)instantiateDAO(SiteHibernateDAO.class);
    }
	
	@SuppressWarnings("unchecked")
	public <T extends SitedGenericDAO<E, ID>,E,ID extends Serializable> T getSitedDAO(Class<? extends AbstractHibernateSitedDAO<E, ID>> clazz) {
		return (T)instantiateDAO(clazz);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends GenericDAO<E, ID>, E, ID extends Serializable> T getGenericDAO(
			Class<? extends AbstractHibernateDAO<E, ID>> clazz) {
		return (T) instantiateDAO(clazz);
	}

	@Override
	public SiteNotificationContainerDAO getSiteNotificationContainerDAO() {
		return (SiteNotificationContainerDAO)instantiateDAO(SiteNotificationContainerHibernateDAO.class);
	}

	@Override
	public SiteNotificationDAO getSiteNotificationDAO() {
		return (SiteNotificationDAO)instantiateDAO(SiteNotificationHibernateDAO.class);
	}

	public SkinDAO getSkinDAO() {
    	return (SkinDAO)instantiateDAO(SkinHibernateDAO.class);
    }

	public UserDAO getUserDAO() {
		return (UserDAO)instantiateDAO(UserHibernateDAO.class);
	}

	public VersionedResourceDataIndexDAO getVersionedResourceDataIndexDAO() {
		return (VersionedResourceDataIndexDAO)instantiateDAO(VersionedResourceDataIndexHibernateDAO.class);
	}

	@SuppressWarnings("unchecked")
	protected org.chenillekit.hibernate.daos.AbstractHibernateDAO instantiateDAO(Class clazz) {
		
		org.chenillekit.hibernate.daos.AbstractHibernateDAO dao = super.instantiateDAO(clazz);
		
		if (AbstractHibernateDAO.class.isAssignableFrom(clazz)) {
			((AbstractHibernateDAO)dao).setParentFactory(this);
		}
		
		if (AbstractHibernateSitedDAO.class.isAssignableFrom(clazz)) {
			((AbstractHibernateSitedDAO)dao).setSite(siteLoader.getThisSite());
		}
		
		return dao; 
	}

	public void rollback() {
		hsm.abort();
	}
}

