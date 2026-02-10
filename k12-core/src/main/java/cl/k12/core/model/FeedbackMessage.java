/**
 * $Id: FeedbackMessage.java 2642 2010-12-30 21:33:11Z raul $
 */
package cl.k12.core.model;

import java.io.Serializable;

import org.apache.tapestry5.json.JSONObject;

public class FeedbackMessage implements Serializable {
	
	public enum MessageType {
		ERROR, INFO, SUCCESS, WARNING
	}

	private static final long serialVersionUID = 4405730560785151645L;

	private static short DEFAULT_SECONDS_TO_SHOW = 7;
	
	private short secondsToShow;
	private String text;
	private MessageType type;

	public FeedbackMessage(MessageType type, String text) {
		this.type = type;
		this.text = text;
		this.secondsToShow = DEFAULT_SECONDS_TO_SHOW;
	}

	public FeedbackMessage(MessageType type, String text, short secondsToShow) {
		this.type = type;
		this.text = text;
		this.secondsToShow = secondsToShow;
	}

	public JSONObject toJSON() {
		return new JSONObject().put("type", type.toString()).put("text", text).put("secondsToShow", secondsToShow);
	}

	/**
	 * @return the secondsToShow
	 */
	public short getSecondsToShow() {
		return secondsToShow;
	}

	/**
	 * @return the text
	 */
	public String getText() {
		return text;
	}

	/**
	 * @return the type
	 */
	public MessageType getType() {
		return type;
	}

}