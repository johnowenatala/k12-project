package cl.k12.core.resultprocessors;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.json.JSONObject;

import cl.k12.core.util.Defense;

public class JavaScriptOnlyUpdate implements Serializable {

	private static final long serialVersionUID = 8749014757037034925L;

	private static class FeedbackMessage implements Serializable {
		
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
			JSONObject result = new JSONObject();
			result.put("type", type.toString());
			result.put("text", text);
			result.put("secondsToShow", secondsToShow);
			return result;
		}

	}

	private enum MessageType {
		ERROR, INFO, SUCCESS, WARNING
	}

	private List<FeedbackMessage> feedbackMessagesList;

	private List<String> scriptLinks;

	private List<String> scripts;

	public JavaScriptOnlyUpdate success(String text) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.SUCCESS, text));
		return this;
	}

	public JavaScriptOnlyUpdate success(String text, short secondsToShow) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.SUCCESS, text, secondsToShow));
		return this;
	}

	public JavaScriptOnlyUpdate info(String text) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.INFO, text));
		return this;
	}

	public JavaScriptOnlyUpdate info(String text, short secondsToShow) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.INFO, text, secondsToShow));
		return this;
	}

	public JavaScriptOnlyUpdate warn(String text) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.WARNING, text));
		return this;
	}

	public JavaScriptOnlyUpdate warn(String text, short secondsToShow) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.WARNING, text, secondsToShow));
		return this;
	}

	public JavaScriptOnlyUpdate error(String text) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.ERROR, text));
		return this;
	}

	public JavaScriptOnlyUpdate error(String text, short secondsToShow) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.ERROR, text, secondsToShow));
		return this;
	}

	public JavaScriptOnlyUpdate addScript(String script) {
		Defense.notBlank(script, "script");
		getScripts().add(script);
		return this;
	}

	public JavaScriptOnlyUpdate addScript(String format, Object... arguments) {
		Defense.notNull(format, "format");
		addScript(String.format(format, arguments));
		return this;
	}

	public JavaScriptOnlyUpdate addScriptLink(Asset... scriptAssets) {
		for (Asset asset : scriptAssets) {
			Defense.notNull(asset, "scriptAsset");
			String scriptLink = asset.toClientURL();
			addOneScriptLink(scriptLink);
		}
		return this;
	}

	public JavaScriptOnlyUpdate addScriptLink(String... scriptURLs) {
		for (String url : scriptURLs) {
			addOneScriptLink(url);
		}
		return this;
	}

	public JSONObject getJSONResult() {
		JSONObject response = new JSONObject();
		if(scriptLinks != null) {
			for(String scriptUrl : scriptLinks) {
				response.append("scripts", scriptUrl);
			}
		}
		response.put("script", getScriptCode() + getJavaScriptInstructionsForMessages());
		return response;
	}
	
	public String getScriptCode() {
		StringBuilder scriptCodeBuffer = new StringBuilder();
		if(scripts != null) {
			for(String scriptCode : scripts) {
				scriptCodeBuffer.append(scriptCode);
				scriptCodeBuffer.append("\n");
			}
		}
		return scriptCodeBuffer.toString();
	}

	public String getJavaScriptInstructionsForMessages() {
		StringBuilder javaScript = new StringBuilder();
		for (FeedbackMessage feedbackMessage : getFeedbackMessages()) {
			javaScript.append("new K12.FeedbackMessage(" + feedbackMessage.toJSON() + ");");
			javaScript.append("\n");
		}
		return javaScript.toString();
	}

	private void addOneScriptLink(String url) {
		if (url != null && !url.isEmpty() && !scriptLinks.contains(url)) {
			getScriptLinks().add(url);
		}
	}

	private List<FeedbackMessage> getFeedbackMessages() {
		if (feedbackMessagesList == null) {
			feedbackMessagesList = new ArrayList<FeedbackMessage>();
		}
		return feedbackMessagesList;
	}

	private List<String> getScriptLinks() {
		if (scriptLinks == null) {
			scriptLinks = new ArrayList<String>();
		}
		return scriptLinks;
	}

	private List<String> getScripts() {
		if (scripts == null) {
			scripts = new ArrayList<String>();
		}
		return scripts;
	}

}
