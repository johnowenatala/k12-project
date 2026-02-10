/**
 * $Id: Person.java 3017 2011-05-06 14:04:06Z raul $
 */
package cl.k12.core.model.entities;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToOne;

/**
 * @author raul
 *
 */
@Entity
public class Person {

	@Id
	@GeneratedValue
	private long id;
	
	@OneToOne
	private User user;
	
	@OneToOne
	private AnonymousUser anonymousUser;
	
	public Person() {
	}
	
	public Person(User user) {
		this.user = user;
	}
	
	public Person(AnonymousUser anonymousUser) {
		this.anonymousUser = anonymousUser;
	}
	
	/**
	 * @return the id
	 */
	public long getId() {
		return id;
	}
	
	public boolean isUser() {
		return user != null;
	}
	
	public boolean isAnonymousUser() {
		return anonymousUser != null;
	}
	
	public String getCompleteName() {
		if (isUser()) {
			return user.getCompleteName();
		}
		if (isAnonymousUser()) {
			return anonymousUser.getName();
		}
		return null;
	}
	
	public String getEmail() {
		if (isUser()) {
			return user.getEmail();
		}
		if (isAnonymousUser()) {
			return anonymousUser.getEmailAddress();
		}
		return null;
	}
	
	/**
	 * @return the anonymousUser
	 */
	public AnonymousUser getAnonymousUserObject() {
		return anonymousUser;
	}
	
	/**
	 * @return the user
	 */
	public User getUserObject() {
		return user;
	}
	
}
