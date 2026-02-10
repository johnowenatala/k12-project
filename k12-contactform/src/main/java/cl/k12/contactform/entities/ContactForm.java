package cl.k12.contactform.entities;

import javax.persistence.Entity;

import org.apache.tapestry5.beaneditor.Validate;

import cl.k12.core.model.entities.Resource;
import cl.k12.core.util.K12Constants;

@Entity
public class ContactForm extends Resource {

	public static String DEFAULT_TITLE = "Formulario de Contacto";

	public static final String DEFAULT_DESCRIPTION = "Completa los datos a continuación y envíanos tus consultas, dudas y sugerencias, para que recibas pronta respuesta o solución a tu requerimiento.";
	
	@Validate("required,maxLength=500,regexp=" + K12Constants.EMAILS_REGEXP)
	private String destinationEmail;
	
	@Validate("maxLength=150")
	private String title;
	
	@Validate("maxLength=250")
	private String description;
	
	public ContactForm() {
		this.title = DEFAULT_TITLE;
		this.description = DEFAULT_DESCRIPTION;
	}
	
	public String getDestinationEmail() {
		return destinationEmail;
	}

	public void setDestinationEmail(String destinationEmail) {
		this.destinationEmail = destinationEmail;
	}

	public String getTitle() {
		if(title == null || title.isEmpty()) {
			return DEFAULT_TITLE;
		}
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		if(description == null || description.isEmpty()) {
			return DEFAULT_DESCRIPTION;
		}
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public boolean isVersioned() {
		return false;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}
}
