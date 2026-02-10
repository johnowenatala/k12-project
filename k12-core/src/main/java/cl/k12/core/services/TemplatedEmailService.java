/**
 * $Id: TemplatedEmailService.java 3009 2011-05-02 21:10:32Z john $
 */
package cl.k12.core.services;

import java.util.Map;

import javax.mail.MessagingException;

import org.apache.tapestry5.ioc.Resource;

import cl.k12.commons.mail.MailAccount;
import cl.k12.commons.mail.SimpleMessage;
import cl.k12.commons.mail.services.EmailService;

/**
 * @author john
 *
 */
public interface TemplatedEmailService extends EmailService {

	public boolean sendMailWithTemplate(SimpleMessage message, 
			MailAccount account,
			Resource template,
			Map<String,Object> templateParams) throws MessagingException;
}
