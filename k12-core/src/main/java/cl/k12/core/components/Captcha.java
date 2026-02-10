/**
 * $Id: Captcha.java 2603 2010-12-21 22:40:09Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.ValidationTracker;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.services.FeedbackMessagesSupport;

import com.howardlewisship.tapx.core.components.KaptchaField;

/**
 * @author raul
 *
 */
public class Captcha {

	@Environmental
	private FeedbackMessagesSupport feedbackMessagesSupport;
	
	@Environmental
	private ValidationTracker tracker;
	
	@Inject
	private Messages messages;
	
	@InjectComponent
	private KaptchaField captchatext;
	
	void afterRender() {
		if (tracker.inError(captchatext)) {
			feedbackMessagesSupport.error(messages.get("captchaError"));
		}
	}
}
