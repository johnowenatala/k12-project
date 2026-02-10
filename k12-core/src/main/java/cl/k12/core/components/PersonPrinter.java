/**
 * $Id: PersonPrinter.java 3017 2011-05-06 14:04:06Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;

import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.core.model.entities.Person;
import cl.k12.core.model.entities.User;

/**
 * @author raul
 * 
 */
public class PersonPrinter {

	@Parameter(allowNull = false, principal = true, required = true)
	private Person person;

	@Parameter(value="false")
	private boolean linkable;
	
	@Property(write=false)
	private boolean anonymous = false;
	
	@Property(write=false)
	private User user;
	
	@Property(write=false)
	private AnonymousUser anonymousUser;
	
	void setupRender() {
		if (person.isUser()) {
			user = person.getUserObject();
		} else {
			anonymousUser = person.getAnonymousUserObject();
			anonymous = true;
		}
	}
	
	public boolean isNotLinkable() {
		return !(linkable);
	}
	
	public String getMoreUserInfo() {
		if (user == null) {
			return "";
		}
		StringBuilder moreInfo = new StringBuilder();
		moreInfo.append(user.getUsername());
		moreInfo.append("<br />");
		moreInfo.append(user.getCompleteName());
		return moreInfo.toString();
	}
	
}
