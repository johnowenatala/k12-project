/**
 * 
 */
package cl.k12.core.services;

import cl.k12.core.exceptions.CantCheckActionSecurityException;
import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.NoSuchAdapterException;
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

/**
 * @author raul
 *
 */
public interface Configuration {

	public Site getSite();
	
	public boolean loaded();
	
	/**
	 * Retorna la extension que maneja el tipo de recurso entregado. Si no se encuentra ninguna
	 * preferencia, se etregara la extension "default". De no haber extension default, se entregara
	 * una extension que mostrara un mensaje de error siempre.
	 * @param type el tipo de recurso para el cual se desea obtener la extension asociada
	 * @return la extension asociada al tipo de recurso
	 */
	public ResourceExtension getExtension(ResourceType type);
	
	public EmbeddedResourceExtension getExtension(EmbeddedResourceType type) throws CantHandleEmbeddedResourceTypeException;

	public AccessControlExtension getExtension(Action action) throws CantCheckActionSecurityException;
	
	public EmbeddedResourceAdapter getLatestAvailableAdapter(String adapterName) throws NoSuchAdapterException;
	
	public EmbeddedResourceType getEmbeddedResourceTypeIfAvailable(String name, short version);
	
	public EmbeddedResourceType getLatestAvailableEmbeddedResourceType(String name);
	
	public ResourceType getResourceTypeIfAvailable(String name, short version);
	
	public ResourceType getLatestAvailableResourceType(String name);
	
	public Action getActionIfAvailable(String name);
	
	public Resource getIndexResource();
	
	public Folder getRootFolder();
	
	public Folder getTrashFolder();
	
	public Skin getSkin();

	public Menu getMainMenu();
	
//	public boolean isFriendSite(Site anotherSite);
//	
//	public boolean isTrustedFriendSite(Site anotherSite);
	
	public SiteConfiguration getSiteConfigurationEntity();
}