/**
 * $Id: RenderDecorator.java 3230 2011-10-26 21:42:52Z raul $
 */
package cl.k12.core.resultprocessors;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.ajax.MultiZoneUpdate;

import cl.k12.core.model.FeedbackMessage;
import cl.k12.core.model.FeedbackMessage.MessageType;

/**
 * 
 */
public class RenderDecorator {

	private final List<FeedbackMessage> feedbackMessagesList = new ArrayList<FeedbackMessage>(0);
	
	private Object renderingObject;

	private final StringBuilder script = new StringBuilder();

	private final List<String> scriptLinks = new ArrayList<String>(0);
	
	private final Map<String, String> customValues = new HashMap<String, String>();

	public RenderDecorator() {
		
	}

	public RenderDecorator(Block renderingObject) {
		this.renderingObject = renderingObject;
	}

	public RenderDecorator(MultiZoneUpdate renderingObject) {
		this.renderingObject = renderingObject;
	}

	public RenderDecorator addScript(String script) {
		assert script != null;
		script = script.trim();
		getScript().append(script);
		if (!script.endsWith(";")) {
			getScript().append(';');
		}
		return this;
	}

	public RenderDecorator addScript(String format, Object... arguments) {
		assert format != null;
		addScript(String.format(format, arguments));
		return this;
	}

	public RenderDecorator addCustomValue(String key, String value) {
		customValues.put(key, value);
		return this;
	}
	
	public Set<Entry<String,String>> getCustomValues() {
		return customValues.entrySet();
	}
	
//	public DecoratedRender addScriptLink(Asset... scriptAssets) {
//		throw new UnsupportedOperationException("Not yet implemented");
//		assert scriptAssets != null;
//		for (Asset asset : scriptAssets) {
//			if (asset != null) {
//				String scriptLink = asset.toClientURL();
//				addOneScriptLink(scriptLink);
//			}
//		}
//		return this;
//	}

//	public DecoratedRender addScriptLink(String... scriptURLs) {
//		throw new UnsupportedOperationException("Not yet implemented");
//		for (String url : scriptURLs) {
//			addOneScriptLink(url);
//		}
//		return this;
//	}

	public List<FeedbackMessage> getFeedbackMessages() {
		return feedbackMessagesList;
	}

	/**
	 * @return the renderingObject
	 */
	public Object getRenderingObject() {
		return renderingObject;
	}

	public StringBuilder getScript() {
		return script;
	}

	public List<String> getScriptLinks() {
		return scriptLinks;
	}

	/**
	 * @param renderingObject the renderingObject to set
	 */
	public void setRenderingObject(Block renderingObject) {
		this.renderingObject = renderingObject;
	}

	/**
	 * @param renderingObject the renderingObject to set
	 */
	public void setRenderingObject(MultiZoneUpdate renderingObject) {
		this.renderingObject = renderingObject;
	}

	public RenderDecorator error(String text) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.ERROR, text));
		return this;
	}

	public RenderDecorator error(String text, short secondsToShow) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.ERROR, text, secondsToShow));
		return this;
	}

	public RenderDecorator warn(String text) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.WARNING, text));
		return this;
	}

	public RenderDecorator warn(String text, short secondsToShow) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.WARNING, text, secondsToShow));
		return this;
	}

	public RenderDecorator info(String text) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.INFO, text));
		return this;
	}

	public RenderDecorator info(String text, short secondsToShow) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.INFO, text, secondsToShow));
		return this;
	}

	public RenderDecorator success(String text) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.SUCCESS, text));
		return this;
	}

	public RenderDecorator success(String text, short secondsToShow) {
		getFeedbackMessages().add(new FeedbackMessage(MessageType.SUCCESS, text, secondsToShow));
		return this;
	}
	
//	private void addOneScriptLink(String url) {
//		if (url != null && !url.isEmpty() && !scriptLinks.contains(url)) {
//			getScriptLinks().add(url);
//		}
//	}
	
}
