/**
 * $Id: FeedbackMessagesSupportImpl.java 2360 2010-09-28 23:50:30Z raul $
 */
package cl.k12.core.services.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.model.FeedbackMessage;
import cl.k12.core.model.FeedbackMessage.MessageType;
import cl.k12.core.services.FeedbackMessagesSupport;

/**
 * 
 */
public class FeedbackMessagesSupportImpl implements FeedbackMessagesSupport {

	
	private final List<FeedbackMessage> feedbackMessages;
	
	private final JavaScriptSupport javaScriptSupport;
	
	/**
	 * @param renderSupport
	 */
	public FeedbackMessagesSupportImpl(JavaScriptSupport javaScriptSupport) {
		feedbackMessages = new ArrayList<FeedbackMessage>();
		this.javaScriptSupport = javaScriptSupport;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FeedbackMessagesSupport#info(java.lang.String)
	 */
	@Override
	public void info(String message) {
		feedbackMessages.add(new FeedbackMessage(MessageType.INFO, message));
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FeedbackMessagesSupport#info(java.lang.String, short)
	 */
	@Override
	public void info(String message, short secondsToShow) {
		feedbackMessages.add(new FeedbackMessage(MessageType.INFO, message, secondsToShow));
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FeedbackMessagesSupport#success(java.lang.String)
	 */
	@Override
	public void success(String message) {
		feedbackMessages.add(new FeedbackMessage(MessageType.SUCCESS, message));
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FeedbackMessagesSupport#success(java.lang.String, short)
	 */
	@Override
	public void success(String message, short secondsToShow) {
		feedbackMessages.add(new FeedbackMessage(MessageType.SUCCESS, message, secondsToShow));
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FeedbackMessagesSupport#warn(java.lang.String)
	 */
	@Override
	public void warn(String message) {
		feedbackMessages.add(new FeedbackMessage(MessageType.WARNING, message));
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FeedbackMessagesSupport#warn(java.lang.String, short)
	 */
	@Override
	public void warn(String message, short secondsToShow) {
		feedbackMessages.add(new FeedbackMessage(MessageType.WARNING, message, secondsToShow));
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.services.FeedbackMessagesSupport#error(java.lang.String)
	 */
	@Override
	public void error(String message) {
		feedbackMessages.add(new FeedbackMessage(MessageType.ERROR, message));
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FeedbackMessagesSupport#error(java.lang.String, short)
	 */
	@Override
	public void error(String message, short secondsToShow) {
		feedbackMessages.add(new FeedbackMessage(MessageType.ERROR, message, secondsToShow));
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.FeedbackMessagesSupport#send(cl.k12.core.model.FeedbackMessage)
	 */
	@Override
	public void send(FeedbackMessage feedbackMessage) {
		feedbackMessages.add(feedbackMessage);
	}

	public void commit() {
		for (FeedbackMessage feedbackMessage : feedbackMessages) {
			javaScriptSupport.addInitializerCall("feedbackMessage", feedbackMessage.toJSON());
		}
	}

}
