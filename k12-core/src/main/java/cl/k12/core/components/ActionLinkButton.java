/**
 * $Id: ActionLinkButton.java 2673 2011-01-10 19:08:32Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.corelib.components.ActionLink;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.mixins.LikeButton;

/**
 * @deprecated Use {@link LikeButton} mixin on {@link ActionLink} instead
 */
@Deprecated
public class ActionLinkButton extends ActionLink {

	@Inject
    private ComponentResources resources;
	
	void beforeRenderBody(MarkupWriter writer) {
		writer.element("span", "class", "button");
		String cssClass = resources.getInformalParameter("class", String.class);
		if(cssClass != null) {
			cssClass = "buttonImg " + cssClass;
		} else {
			cssClass = "buttonImg";
		}
		writer.element("span", "class", cssClass);
		writer.end();
		writer.element("span", "class", "innerButton");
	}
	
	void afterRenderBody(MarkupWriter writer) {
		writer.end();
		writer.end();
	}

    void afterRenderTemplate(MarkupWriter writer)
    {
        if (isDisabled()) return;
        writer.getElement().forceAttributes("class", "button");
    }
	
}
