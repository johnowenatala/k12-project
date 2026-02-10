package cl.k12.formbox;

import java.util.Arrays;
import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.runtime.Component;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.services.PageRenderLinkSource;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.extensions.AbstractUnversionedResourceExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.impl.Messages;
import cl.k12.formbox.dao.FormBoxDAO;
import cl.k12.formbox.entities.FormBox;
import cl.k12.formbox.ipages.IFormBoxPage;
import cl.k12.formbox.pages.EditFormBox;
import cl.k12.formbox.pages.FormBoxPage;

public class FormBoxExtension extends AbstractUnversionedResourceExtension implements ResourceExtension {

	public static final String name = "FormBoxExtension";
	public static final short version = 1;

	public static final ExtensionHeader header = new ExtensionHeader(name, version, ExtensionType.ResourceExtension);

	public static final List<ResourceType> types = Arrays.asList(ResourceTypes.formBoxType);

	private FormBoxDAO formBoxDAO;

	private PageRenderLinkSource pageRenderLinkSource;

	public FormBoxExtension(LocalizedMessages localizedMessages,
			FormBoxDAO formBoxDAO,
			ServiceResources serviceResources,
			ComponentSource componentSource,
			ComponentClassResolver resolver,
			DAOFactory factory,
			PageRenderLinkSource pageRenderLinkSource) {
		super(localizedMessages, serviceResources, componentSource, resolver, factory);
		this.formBoxDAO = formBoxDAO;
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

	public Object getResponse(ResourceExtensionAction action, Resource resource) throws ResourceException {
		Component page = getPage(FormBoxPage.class);
		try {
			FormBox formBox = (FormBox) resource;
			IFormBoxPage formBoxPage = IFormBoxPage.class.cast(page);
			formBoxPage.setFormBox(formBox);
		} catch (Exception e) {
			e.printStackTrace();
		}
		switch (action) {
		case VIEW:
			return page.getComponentResources().getBlock("view");
		case EDIT:
			return pageRenderLinkSource.createPageRenderLinkWithContext(EditFormBox.class, resource.getId());
		default:
			throw new UnsupportedOperationException("Not supported.");
		}
	}

	@Override
	public ResponseType getResponseType(ResourceExtensionAction action, Resource resource) {
		if (ResourceExtensionAction.EDIT.equals(action)) {
			return ResponseType.PAGE;
		}
		return super.getResponseType(action, resource);
	}

	public Resource createNew(ResourceType type) throws CantHandleResourceTypeException {
		FormBox formBox = (FormBox) super.createNew(type);
		Messages messages = localizedMessages.forClass(FormBoxExtension.class);
		formBox.setTitle(messages.get("defaultTitle"));
		formBox.setInstructions(messages.get("defaultInstructions"));
		return formBox;
	}

	@Override
	public void delete(Resource resource) {
		// TODO: Agregar instrucciones para eliminar los archivos asociados a
		// este recurso.
		super.delete(resource);
	}

	@Override
	protected Class<? extends Resource> getClass(ResourceType type) {
		if (ResourceTypes.formBoxType.equals(type)) {
			return FormBox.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends Resource> SitedGenericDAO<T, Long> getDAO(Class<T> clazz) {
		if (clazz.equals(FormBox.class)) {
			return (SitedGenericDAO<T, Long>) formBoxDAO;
		}
		return null;
	}

}
