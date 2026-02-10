/**
 * $Id: PMessageBinding.java 2169 2010-06-11 00:18:59Z raul $
 */
package cl.k12.core.bindings;

import org.apache.tapestry5.Binding;
import org.apache.tapestry5.internal.bindings.AbstractBinding;
import org.apache.tapestry5.ioc.Location;
import org.apache.tapestry5.ioc.Messages;

/**
 * 
 */
public class PMessageBinding extends AbstractBinding {

	private Binding binding;
	
	private Messages messages;
	
	
	
	/**
	 * @param binding
	 * @param messages
	 */
	public PMessageBinding(Binding binding, Messages messages, Location location) {
		super(location);
		this.binding = binding;
		this.messages = messages;
	}



	/* (non-Javadoc)
	 * @see org.apache.tapestry5.Binding#get()
	 */
	@Override
	public Object get() {
		return messages.get(binding.get().toString());
	}

}
