package cl.k12.contactform.components;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.commons.mail.MailAccount;
import cl.k12.commons.mail.SimpleMessage;
import cl.k12.commons.mail.services.EmailService;
import cl.k12.contactform.entities.ContactForm;

@Import(stylesheet="${contactform.css}/contactForm.css")
public class ContactUserForm {

	@Parameter
	@Property
	private ContactForm contactForm;

	@Property
	private String name;

	@Property
	private String email;

	@Property
	private String phone;

	@Property
	private String subject;

	@Property
	private String message;

	@SuppressWarnings("unused")
	@Inject
	@Path("${core.images}/ajax-loader.gif")
	@Property(write=false)
	private Asset ajaxLoader;
	
	@Inject
	private Block userForm;
	@Inject
	private Block userFormBlocked;
	@Inject
	private Block formSended;
	
	@Inject
	private Messages messages;
	
	@Inject
	private EmailService emailService;

	@SuppressWarnings("unused")
	@Property
	private String resultMessage;
	
	Object onSuccess() {
		if (isFormSendable()) {
			if(sendEmail()) {
				resultMessage = messages.get("successSendMessage");
			} else {
				resultMessage = messages.get("failureSendMessage");
			}
			return formSended;
		} else {
			return userFormBlocked;
		}
	}

	Object onActionFromResend() {
		return userForm;
	}
	
	public boolean isFormSendable() {
		if (contactForm.getDestinationEmail() != null && contactForm.getDestinationEmail().length() > 0) {
			return true;
		}
		return false;
	}

	private boolean sendEmail() {
		
		try {
			StringBuilder content = new StringBuilder();
			content.append("Se ha enviado una solicitud en el formulario de contacto \"");
			content.append(contactForm.getTitle());
			content.append("\".\n\n");
			content.append("\n\nLos datos de contacto son los sgtes.:\n");
			content.append(messages.get("name-label"));
			content.append(": ");
			content.append((name != null ? name : messages.get("not_entered")));
			content.append("\n");
			content.append(messages.get("email-label"));
			content.append(": ");
			content.append((email != null ? email : messages.get("not_entered")));
			content.append("\n");
			content.append(messages.get("phone-label"));
			content.append(": ");
			content.append((phone != null ? phone : messages.get("not_entered")));
			content.append("\n");
			content.append("\nEl mensaje enviado fue el siguiente:\n\n");
			content.append("Asunto: ");
			content.append(subject);
			content.append("\n-----------------------\n");
			content.append(this.message);
			content.append("\n-----------------------\n");
			content.append("\n\n\n");
			content.append("Saludos,\n");
			content.append("Equipo k12.");
			
			SimpleMessage message = new SimpleMessage();
			message.setSubject(contactForm.getTitle() + "::" + subject);
			message.setContent(content.toString());
			//message.setFrom(new InternetAddress("formulariocontacto@k12.cl"));
			message.setReplyTo(email);
			message.addTO(contactForm.getDestinationEmail());
			
			emailService.sendMail(message, MailAccount.CONTACT_FORM);
			return true;
		} catch (Exception e) {
			return false;
		}

	}
}
