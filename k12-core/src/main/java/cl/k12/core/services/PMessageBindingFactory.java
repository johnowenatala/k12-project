/**
 * $Id: PMessageBindingFactory.java 2293 2010-08-25 16:20:29Z raul $
 */
package cl.k12.core.services;

import org.apache.tapestry5.Binding;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.ioc.Location;
import org.apache.tapestry5.services.BindingFactory;
import org.apache.tapestry5.services.BindingSource;

import cl.k12.core.bindings.PMessageBinding;

/**
 * 
 */
public class PMessageBindingFactory implements BindingFactory {

	private BindingSource bindingSource;
	
	/**
	 * @param bindingSource
	 */
	public PMessageBindingFactory(BindingSource bindingSource) {
		this.bindingSource = bindingSource;
	}

	/* (non-Javadoc)
	 * @see org.apache.tapestry5.services.BindingFactory#newBinding(java.lang.String, org.apache.tapestry5.ComponentResources, org.apache.tapestry5.ComponentResources, java.lang.String, org.apache.tapestry5.ioc.Location)
	 */
	@Override
	public Binding newBinding(String description, ComponentResources container, ComponentResources component,
			String expression, Location location) {
		Binding binding = bindingSource.newBinding(description, container, component,
                BindingConstants.PROP, expression, location);
		return new PMessageBinding(binding, container.getMessages(), location);
	}

}
