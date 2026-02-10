package cl.k12.contactform;

import cl.k12.core.model.entities.ResourceType;

public final class ResourceTypes {
	public static final ResourceType 
		contactFormType = new ResourceType("ContactForm", (short) 1, "Formulario de Contacto",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/contactForm.png");
}
