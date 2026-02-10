/**
 * 
 */
package cl.k12.core.pages.error;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.ioc.annotations.Inject;

/**
 * 
 */
public class ResourceHandlingError {

	@Persist(PersistenceConstants.FLASH)
	private String message;
	
	@Inject
	private Block errorBlock;

	public ResourceHandlingError setMessage(String message) {
		this.message = message;
		return this;
	}

	public String getMessage() {
		return message;
	}
	
	public Block getErrorBlock() {
		return errorBlock;
	}
}
