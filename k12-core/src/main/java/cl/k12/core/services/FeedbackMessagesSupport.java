/**
 * $Id: FeedbackMessagesSupport.java 2360 2010-09-28 23:50:30Z raul $
 */
package cl.k12.core.services;

import cl.k12.core.model.FeedbackMessage;


/**
 * 
 */
public interface FeedbackMessagesSupport {

	public void info(String text);

	public void info(String text, short secondsToShow);

	public void success(String text);

	public void success(String text, short secondsToShow);
	
	public void warn(String text);

	public void warn(String text, short secondsToShow);
	
	public void error(String text);
	
	public void error(String text, short secondsToShow);
	
	public void send(FeedbackMessage feedbackMessage);
	
}
