/**
 * $Id: CommentsException.java 3019 2011-05-06 14:57:39Z raul $
 */
package cl.k12.core.exceptions;

/**
 * @author raul
 *
 */
public class CommentsException extends CoreException {

	private static final long serialVersionUID = 2888221315721074447L;

	public CommentsException() {
		super();
	}

	public CommentsException(String message, Throwable cause) {
		super(message, cause);
	}

	public CommentsException(String message) {
		super(message);
	}

	public CommentsException(Throwable cause) {
		super(cause);
	}

}
