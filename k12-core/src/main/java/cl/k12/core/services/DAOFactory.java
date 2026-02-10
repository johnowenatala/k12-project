package cl.k12.core.services;

import java.io.Serializable;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.extensions.folder.dao.FolderDAO;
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
import cl.k12.core.model.dao.impl.AbstractHibernateDAO;
import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;


public interface DAOFactory {
	
	public void commit();
	
	public void flush();
	
	public EmbeddedResourceDAO getEmbeddedResourceDAO();

	public EmbeddedResourceTypeDAO getEmbeddedResourceTypeDAO();
	
	public ExtensionHeaderDAO getExtensionHeaderDAO();
	
	public FileDAO getFileDAO();
	
	public FolderDAO getFolderDAO();
	
	public GeneratedAssetDAO getGeneratedAssetDAO();
	
	public GroupDAO getGroupDAO();
	
	public MenuDAO getMenuDAO();

    public MenuItemDAO getMenuItemDAO();
    
    public MessageDAO getMessageDAO();
    
    public MessageBoxDAO getMessageBoxDAO();
    
    public ModerationInfoDAO getModerationInfoDAO();
    
    public ProfileDAO getProfileDAO();
    
    public RegistryDAO getRegistryDAO();
    
    public ResourceDAO getResourceDAO();

	public ResourceIndexDAO getResourceIndexDAO();
	
	public ResourceTypeDAO getResourceTypeDAO();

	public SchoolInformationDAO getSchoolInformationDAO();
	
	public SiteDAO getSiteDAO();

	public <T extends SitedGenericDAO<E, ID>,E,ID extends Serializable> T getSitedDAO(Class<? extends AbstractHibernateSitedDAO<E, ID>> clazz);
	
	public <T extends GenericDAO<E, ID>,E,ID extends Serializable> T getGenericDAO(Class<? extends AbstractHibernateDAO<E, ID>> clazz);
	
	public SiteNotificationContainerDAO getSiteNotificationContainerDAO();
	
	public SiteNotificationDAO getSiteNotificationDAO();
	
	public SkinDAO getSkinDAO();
	
	public UserDAO getUserDAO();
	
	public VersionedResourceDataIndexDAO getVersionedResourceDataIndexDAO();
	
	
	public void rollback();
}

