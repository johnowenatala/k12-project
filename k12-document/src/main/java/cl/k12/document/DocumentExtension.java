	package cl.k12.document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.runtime.Component;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.services.PageRenderLinkSource;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.extensions.AbstractEmbeddedResourceContainerExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.EmbeddedResourceContainer;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.SimpleTextEmbeddedResourceContainer;
import cl.k12.core.model.entities.VersionedResourceData;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.document.dao.DocumentDAO;
import cl.k12.document.dao.VersionedDocumentDataDAO;
import cl.k12.document.entities.Document;
import cl.k12.document.entities.VersionedDocumentData;
import cl.k12.document.ipages.IDocumentPage;
import cl.k12.document.pages.DocumentPage;
import cl.k12.document.pages.EditDocument;

public class DocumentExtension extends AbstractEmbeddedResourceContainerExtension
		implements ResourceExtension {

	public static final String name = "DocumentExtension";
	public static final short version = 1;
	
	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.ResourceExtension); 

	public static final List<ResourceType> types = Arrays
			.asList(ResourceTypes.documentType);

	private DocumentDAO documentDAO;
	private VersionedDocumentDataDAO vddDAO;
	private Configuration config;
	private PageRenderLinkSource pageRenderLinkSource;

	public DocumentExtension(LocalizedMessages localizedMessages,
			DocumentDAO documentDAO, 
			VersionedDocumentDataDAO vddDAO, 
			ServiceResources serviceResources,
			PageRenderLinkSource pageRenderLinkSource,
			ComponentSource componentSource, 
			ComponentClassResolver resolver, 
			EmbeddedResourceManager embeddedResourceManager,
			Configuration configuration,
			DAOFactory factory) {
		super(localizedMessages, serviceResources,componentSource,resolver, embeddedResourceManager,factory);
		this.documentDAO = documentDAO;
		this.vddDAO = vddDAO;
		this.config = configuration;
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
		Component page = getPage(DocumentPage.class);
		try {
			Document document = (Document)resource;
			IDocumentPage documentPage = IDocumentPage.class.cast(page);
			documentPage.setDocument(document);
		} catch (Exception e) {
			e.printStackTrace();
		}
		switch (action) {
			case VIEW:
				return page.getComponentResources().getBlock("view");
			case EDIT:
				return pageRenderLinkSource.createPageRenderLinkWithContext(EditDocument.class, resource.getId());
			default: 
				throw new UnsupportedOperationException("Not supported.");
		}
	}
	
	@Override
	public ResponseType getResponseType(ResourceExtensionAction action, Resource resource) {
		if(ResourceExtensionAction.EDIT.equals(action)) {
			return ResponseType.PAGE;
		}
		return super.getResponseType(action, resource);
	}

	public Resource createNew(ResourceType type)
			throws CantHandleResourceTypeException {
		Document document = (Document) super.createNew(type);
		return document;
	}
	
	@Override
	public VersionedResourceData createNew(Resource resource)
			throws UnsupportedOperationException,
			CantHandleResourceTypeException {
		VersionedDocumentData vrd = (VersionedDocumentData) super.createNew(resource);
		vrd.setTitle(localizedMessages.forClass(DocumentExtension.class).get("defaultTitle"));
		vrd.setContainer(new SimpleTextEmbeddedResourceContainer());
		return vrd;
	}

	public void delete(Resource resource) {
		// TODO: hay q hacerlo!!
	}
	
	@Override
	public String getTitle(ResourceExtensionAction action, Resource resource) {
		return ((VersionedDocumentData)resource.getVersionedResourceData()).getTitle();
	}
	
	@Override
	protected void beforeSave(VersionedResourceData versionedResourceData,
			Resource resource) {
		VersionedDocumentData versionedDocumentData = (VersionedDocumentData)versionedResourceData;
		versionedDocumentData.setSize(versionedDocumentData.getBody().length());
	}

	@Override
	protected Class<? extends Resource> getClass(ResourceType type) {
		if (ResourceTypes.documentType.equals(type)) {
			return Document.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends Resource> SitedGenericDAO<T, Long> getDAO(
			Class<T> clazz) {
		if(clazz.equals(Document.class)) {
			return (SitedGenericDAO<T, Long>) documentDAO;
		}
		return null;
	}

	@Override
	protected Class<? extends VersionedResourceData> getVersionedClass(
			ResourceType type) {
		if (ResourceTypes.documentType.equals(type)) {
			return VersionedDocumentData.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends VersionedResourceData> SitedGenericDAO<T, Long> getVersionedDAO(
			Class<T> clazz) {
		if(clazz.equals(VersionedDocumentData.class)) {
			return (SitedGenericDAO<T, Long>) vddDAO;
		}
		return null;
	}
	
	@Override
	protected List<EmbeddedResourceType> getTextEmbeddableResourceTypes(
			ResourceType type) {
		List<EmbeddedResourceType> wantedTypes = Arrays.asList(
				config.getLatestAvailableEmbeddedResourceType("Image"),
				config.getLatestAvailableEmbeddedResourceType("Flash"));
		List<EmbeddedResourceType> availableTypes = new ArrayList<EmbeddedResourceType>();
		for (EmbeddedResourceType embeddedResourceType : wantedTypes) {
			if (embeddedResourceType != null) {
				availableTypes.add(embeddedResourceType);
			}
		}
		return availableTypes;
	}
	
	@Override
	protected List<EmbeddedResourceContainer> getEmbeddedResourceContainers(
			VersionedResourceData versionedResourceData) {
		if (((VersionedDocumentData)versionedResourceData).getEmbeddedResourceContainer() == null) {
			List<EmbeddedResourceContainer> list = Collections.emptyList();
			return list;
		}
		
		return Arrays.asList(((VersionedDocumentData)versionedResourceData).getEmbeddedResourceContainer());
	}

}
