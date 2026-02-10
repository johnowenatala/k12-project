/**
 * $Id: NonRichTextPrinter.java 2715 2011-01-14 15:34:41Z raul $
 */
package cl.k12.core.components.utils;

import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Parameter;

/**
 * @author raul
 * 
 */
public class NonRichTextPrinter {

	@Parameter(required = true)
	private String text;
	
	private int index = 0;
	
	private StringBuilder segment;
	
	void beginRender(MarkupWriter writer) {
		if (text == null) {
			return;
		}
		segment = new StringBuilder();
		for (index = 0; index < text.length(); index++) {
			char c = text.charAt(index);
			switch (c) {
			case '\r':
				break;
			case '\n':
				writer.write(segment.toString());
				segment.setLength(0);
				writer.writeRaw("<br />");
				break;
			default:
				segment.append(c);
				break;
			}
		}
		writer.write(segment.toString());
	}
}