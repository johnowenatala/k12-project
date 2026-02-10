/**
 * $Id: KaptchaImageUnifier.java 2606 2010-12-23 19:49:36Z raul $
 */
package cl.k12.core.mixins;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.ioc.annotations.Inject;

import com.howardlewisship.tapx.core.components.KaptchaImage;
import com.howardlewisship.tapx.core.services.KaptchaProducer;

/**
 * @author raul
 *
 */
public class KaptchaImageUnifier {

	@Inject
	private ComponentResources resources;
	
	@Inject
    private KaptchaProducer producer;
	
	boolean beginRender(MarkupWriter writer) {
		
		KaptchaImage image = (KaptchaImage)resources.getContainer();

		Link link = resources.createEventLink("image", image.getCaptchaText().hashCode());

        writer.element("img",

        "src", link.toAbsoluteURI(),

        "width", producer.getWidth(),

        "height", producer.getHeight());

        resources.renderInformalParameters(writer);

        writer.end();

        return false;
	}
	
}
