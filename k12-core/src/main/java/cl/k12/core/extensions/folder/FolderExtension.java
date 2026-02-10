package cl.k12.core.extensions.folder;

import java.util.Arrays;
import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.runtime.Component;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.services.PageRenderLinkSource;

import cl.k12.core.extensions.AbstractUnversionedResourceExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.extensions.folder.dao.FolderDAO;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.extensions.folder.ipages.IFolderPage;
import cl.k12.core.extensions.folder.pages.FolderPage;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.pages.ResourceAdministrator;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;

public final class FolderExtension extends AbstractUnversionedResourceExtension implements ResourceExtension {

	public static final String name = "FolderExtension";
	public static final short version = 1;
	
	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.ResourceExtension);
	
	private static final List<ResourceType> types = Arrays.asList(ResourceTypes.folderType);
	
	private FolderDAO dao;
	
	private PageRenderLinkSource pageRenderLinkSource;
	
	public FolderExtension(LocalizedMessages localizedMessages, 
			ServiceResources serviceResources, 
			ComponentSource componentSource,
			ComponentClassResolver resolver,
			FolderDAO dao,
			DAOFactory factory,
			PageRenderLinkSource pageRenderLinkSource
			) {
		super(localizedMessages,serviceResources,componentSource,resolver,factory);
		this.localizedMessages = localizedMessages;
		this.dao = dao;
		this.resolver = resolver;
		this.pageRenderLinkSource = pageRenderLinkSource;
	}
	
	public String name() {
		return name;
	}
	
	public List<ResourceType> types() {
		return types;
	}
	
	public short version() {
		return version;
	}
	
	public ExtensionHeader getHeader() {
		return header;
	}
	
	public Object getResponse(ResourceExtensionAction action, Resource resource) {
		Component page = getPage(FolderPage.class);
		try {
			Folder folder = (Folder)resource;
			IFolderPage folderPage = IFolderPage.class.cast(page);
			folderPage.setFolder(folder);
		} catch (Exception e) {
			e.printStackTrace();
		}
		switch (action) {
			case VIEW:
				return page.getComponentResources().getBlock("view");
			case EDIT:
				return pageRenderLinkSource.createPageRenderLinkWithContext(ResourceAdministrator.class, resource.getId());
			default: 
				throw new UnsupportedOperationException("Not supported.");
		}
	}
	
	@Override
	public ResponseType getResponseType(ResourceExtensionAction action,
			Resource resource) {
		switch (action) {
			case EDIT:
				return ResponseType.PAGE;
		}
		return super.getResponseType(action, resource);
	}

	@Override
	public void delete(Resource resource) {
		// TODO Auto-generated method stub
	}
	
	@Override
	protected Class<? extends Resource> getClass(ResourceType type) {
		if (ResourceTypes.folderType.equals(type)) {
			return Folder.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends Resource> SitedGenericDAO<T, Long> getDAO(Class<T> clazz) {
		if (clazz.equals(Folder.class)) {
			return (SitedGenericDAO<T, Long>)dao;
		}
		return null;
	}
}
