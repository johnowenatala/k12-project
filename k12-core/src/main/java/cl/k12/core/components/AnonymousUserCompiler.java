/**
 * $Id: AnonymousUserCompiler.java 2569 2010-12-10 21:47:52Z raul $
 */
package cl.k12.core.components;

import java.io.Serializable;

import org.apache.tapestry5.ComponentAction;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.services.FormSupport;

import cl.k12.core.model.entities.AnonymousUser;

/**
 * 
 */
public class AnonymousUserCompiler {
	
	private AnonymousUser anonymousUser;
	
	@Environmental
	private FormSupport formSupport;
	
	static class SetupAnonymousUserCompiler implements ComponentAction<AnonymousUserCompiler>, Serializable {

		private static final long serialVersionUID = 8070483528438237257L;

		/* (non-Javadoc)
		 * @see org.apache.tapestry5.ComponentAction#execute(java.lang.Object)
		 */
		@Override
		public void execute(AnonymousUserCompiler component) {
			component.processSubmission();
		}
		
	}
	
	private static SetupAnonymousUserCompiler compilation = new SetupAnonymousUserCompiler();
	
	void setupRender() {
		formSupport.storeAndExecute(this, compilation);
	}
	
	/**
	 * @return the anonymousUser
	 */
	public AnonymousUser getAnonymousUser() {
		return anonymousUser;
	}
	
	protected void processSubmission() {
		anonymousUser = new AnonymousUser();
	}
}
