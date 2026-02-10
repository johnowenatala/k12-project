package cl.k12.contactform;

import java.util.Arrays;
import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.runtime.Component;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.services.PageRenderLinkSource;

import cl.k12.contactform.dao.ContactFormDAO;
import cl.k12.contactform.entities.ContactForm;
import cl.k12.contactform.ipages.IContactFormPage;
import cl.k12.contactform.pages.ContactFormPage;
import cl.k12.contactform.pages.EditContactForm;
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

public class ContactFormExtension extends AbstractUnversionedResourceExtension
		implements ResourceExtension {

	public static final String name = "ContactFormExtension";
	public static final short version = 1;
	
	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.ResourceExtension); 

	public static final List<ResourceType> types = Arrays.asList(ResourceTypes.contactFormType);

	private ContactFormDAO contactFormDAO;
	private PageRenderLinkSource pageRenderLinkSource;

	public ContactFormExtension(LocalizedMessages localizedMessages,
			ContactFormDAO documentDAO, 
			ServiceResources serviceResources,
			ComponentSource componentSource, 
			ComponentClassResolver resolver, 
			DAOFactory factory,
			PageRenderLinkSource pageRenderLinkSource) {
		super(localizedMessages, serviceResources,componentSource,resolver,factory);
		this.contactFormDAO = documentDAO;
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
	
	public Object getResponse(ResourceExtensionAction action, Resource resource)  throws ResourceException {
		Component page = getPage(ContactFormPage.class);
		try {
			ContactForm contactForm = (ContactForm)resource;
			IContactFormPage contactFormPage = IContactFormPage.class.cast(page);
			contactFormPage.setContactForm(contactForm);
		} catch (Exception e) {
			e.printStackTrace();
		}
		switch (action) {
			case VIEW:
				return page.getComponentResources().getBlock("view");
			case EDIT:
				return pageRenderLinkSource.createPageRenderLinkWithContext(EditContactForm.class, resource.getId());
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
		ContactForm contactForm = (ContactForm) super.createNew(type);
		Messages messages = localizedMessages.forClass(ContactFormExtension.class);
		contactForm.setTitle(messages.get("defaultTitle"));
		contactForm.setDescription(messages.get("defaultDescription"));
		return contactForm;
	}
	
	public void delete(Resource resource) {
		// TODO: hay q hacerlo!!
	}
	
	@Override
	protected Class<? extends Resource> getClass(ResourceType type) {
		if (ResourceTypes.contactFormType.equals(type)) {
			return ContactForm.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends Resource> SitedGenericDAO<T, Long> getDAO(
			Class<T> clazz) {
		if(clazz.equals(ContactForm.class)) {
			return (SitedGenericDAO<T, Long>) contactFormDAO;
		}
		return null;
	}


}
