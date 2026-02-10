/**
 * $Id: PersonManager.java 3017 2011-05-06 14:04:06Z raul $
 */
package cl.k12.core.services;

import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.core.model.entities.Person;
import cl.k12.core.model.entities.User;

/**
 * @author raul
 *
 */
public interface PersonManager {
	
	Person getOrCreatePersonFor(User user);
	
	Person getOrCreatePersonFor(AnonymousUser anonymousUser);
	
}
