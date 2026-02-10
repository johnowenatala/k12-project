/**
 * $Id: LikeButton.java 2720 2011-01-17 15:05:45Z john $
 */
package cl.k12.core.mixins;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.InjectContainer;
import org.apache.tapestry5.annotations.MixinAfter;
import org.apache.tapestry5.corelib.base.AbstractLink;
import org.apache.tapestry5.dom.Element;
import org.apache.tapestry5.ioc.annotations.Inject;

/**
 * @author raul
 *
 */
@MixinAfter
public class LikeButton {

	@Inject
    private ComponentResources resources;
	
	@InjectContainer
	private AbstractLink container;
	
	void beforeRenderTemplate(MarkupWriter writer) {
		if (container.isDisabled()) {
			Element anchor = writer.element("a", "class", "button disabled");
			anchor.forceAttributes("href", "javascript:void(0);");
			anchor.attribute("title", resources.getContainerResources().getInformalParameter("title", String.class));
		}
		writer.element("span", "class", "button");
		String cssClass = resources.getContainerResources().getInformalParameter("class", String.class);
		if(cssClass != null) {
			cssClass = "buttonImg " + cssClass;
		} else {
			cssClass = "buttonImg";
		}
		writer.element("span", "class", cssClass);
		writer.end();
		writer.element("span", "class", "innerButton");
	}
	
	void afterRenderTemplate(MarkupWriter writer) {
		writer.end();
		writer.end();
	}

    void afterRender(MarkupWriter writer) {
    	if (container.isDisabled()) {
    		writer.end();
    		return;
    	}
        writer.getElement().forceAttributes("class", "button");
    }
	
}
