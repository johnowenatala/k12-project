package cl.k12.contactform.pages;

import cl.k12.contactform.entities.ContactForm;
import cl.k12.contactform.ipages.IContactFormPage;

public class ContactFormPage implements IContactFormPage {
	
	private ContactForm contactForm = null;
	
	public void setContactForm(ContactForm document) {
		this.contactForm = document;
	}
	
	public ContactForm getContactForm() {
		return contactForm;
	}
	
}
