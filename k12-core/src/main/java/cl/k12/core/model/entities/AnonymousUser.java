/**
 * $Id: AnonymousUser.java 2147 2010-06-01 18:45:32Z raul $
 */
package cl.k12.core.model.entities;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

import org.apache.tapestry5.beaneditor.Validate;

import cl.k12.core.util.K12Constants;

@Entity
public class AnonymousUser implements Serializable {
	
	private static final long serialVersionUID = -4780396779438154295L;

	@GeneratedValue
	@Id
	private long id;
	
	@Column(length = 256)
	@Validate("required,regexp=" + K12Constants.EMAIL_REGEXP)
	private String emailAddress;
	
	@Column(length = 256)
	@Validate("required")
	private String name;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getEmailAddress() {
		return emailAddress;
	}

	public void setEmailAddress(String emailAddress) {
		this.emailAddress = emailAddress;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}
}
