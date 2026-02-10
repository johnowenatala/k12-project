package cl.k12.core.services;

import java.util.List;
import java.util.Map;
import java.util.Set;


public interface XHTMLParser {

	List<XHTMLSimpleTag> findTags(String text, String tagName, Set<String> requiredAttributes, Set<String> optionalAttributes, Body hasBody);
	
	public static final class XHTMLSimpleTag {

		public final String tagName;
		public final Map<String,String> attributes;
		public final String body;

		public XHTMLSimpleTag(String tagName, Map<String, String> attributes,
				String body) {
			this.tagName = tagName;
			this.attributes = attributes;
			this.body = body;
		}
		public String getTagName() {
			return tagName;
		}
		public Map<String, String> getAttributes() {
			return attributes;
		}
		public String getBody() {
			return body;
		}
	}
	
	public static enum Body {
		REQUIRED,
		OPCIONAL,
		NONE
	}
	
}
