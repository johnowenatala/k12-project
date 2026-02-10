/**
 * $Id: KaptchaTextify.java 2600 2010-12-21 22:22:09Z raul $
 */
package cl.k12.core.mixins;

import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.MixinAfter;

/**
 * @author raul
 *
 */
@MixinAfter
public class KaptchaTextify {

	void afterRender(MarkupWriter writer) {
		writer.getElement().find("input").forceAttributes("type", "text");
	}
}
