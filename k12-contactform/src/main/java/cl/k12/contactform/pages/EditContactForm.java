package cl.k12.contactform.pages;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.contactform.entities.ContactForm;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.EventReturnConstants;

@Import(stylesheet="${contactform.css}/contactForm.css")
public class EditContactForm {
	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private DAOFactory factory;
	
	@Property
	private ContactForm contactForm;
	
	@SuppressWarnings("unused")
	@Property
	private String infoMessage;
	@SuppressWarnings("unused")
	@Property
	private String warningMessage;
	@SuppressWarnings("unused")
	@Property
	private String errorMessage;
	@SuppressWarnings("unused")
	@Property
	private String successMessage;
	
	@Inject
	private AccessControlManager accessControlManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	
	Object onActivate(long contactFormId) {
		try {
			contactForm = (ContactForm)resourceManager.get(contactFormId,ResourceVersion.NEXT);
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		try {
			accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), contactForm);
			if (!accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), contactForm)) {
				warningMessage = messages.get("noModeratedEditing");
			}
		} catch (ActionCheckFailureException e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}
	
	Object onActivate() {
		return errorPage.setMessage(messages.get("noContactForm"));
	}
	
	Object onPassivate() {
		if(contactForm != null) {
			return contactForm.getId();
		} else {
			return null;
		}
	}
	
	@Inject
	private Messages messages;
	
	@Inject
	private Block editContactFormBlock;
	
	Object onSuccessFromEditContactFormData() {

		try {
			accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), contactForm);
			factory.commit();
			successMessage = messages.get("successEditing");
		} catch (ActionCheckFailureException e) {
			errorMessage = e.getLocalizedMessage();
		}
		return editContactFormBlock;
	}
	
}
