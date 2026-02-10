/**
 * $Id: HTML2TextParserImpl.java 2671 2011-01-10 15:00:32Z john $
 */
package cl.k12.core.services.impl;

import java.io.IOException;
import java.io.StringReader;

import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;

import org.apache.commons.lang.StringEscapeUtils;

import cl.k12.core.services.HTML2TextParser;

/**
 * @author john
 *
 */
public class HTML2TextParserImpl implements HTML2TextParser {

	
//	public static void main(String[] args) {
//		String[] tests = {
//				"<p size=\"3 < 2\"> esto &amp; esto otro </p>",
//				"<b> 2 &lt; 5 </b><i> y ademas x &gt; 23 pero &aacute; &quot; &rquot; &lquot; no </i>",
//				"<span><u>hola mundo</u><!-- esto es un &comentario; &amp; --><button>click aqu&iacute;</button> o aqui o ac&aacute; &lt;p&gt;hola&lt;/p&gt;</span>"
//		};
//		HTML2TextParserImpl p = new HTML2TextParserImpl();
//		for (String string : tests) {
//			System.out.println(p.skipTagsParse(string, 32));
//		}
//		System.out.println();
//		for (String string : tests) {
//			try {
//				System.out.println(p.delegateParse(string, 32));
//			} catch (IOException e) {
//				// TODO Auto-generated catch block
//				e.printStackTrace();
//			}
//		}
//	}
	
	@Override
	public String parse(String html) {
		return parse(html,0);
	}
	
	@Override
	public String parse(String html, int maxLength) {
		/*
		 * Es posible elegir 2 estrategias:
		 * skipTagsParse: simplemente omite
		 * los tags, dejando solo el contenido y
		 * transformando algunas entidades html muy basicas
		 * delegateParse: convierte de mejor
		 * manera, pero parsea todo el html.
		 */
		return skipTagsParse(html, maxLength);
//		try {
//			return delegateParse(html, maxLength);
//		} catch (IOException e) {
//			throw new RuntimeException(e.getMessage(), e);
//		}
	}
	
	private static enum SkipTagsState {
		TEXT,
		IGNORE
	}
	private String skipTagsParse(String html, final int maxLength) {
		StringBuilder result = new StringBuilder(); 
		final StringBuilder partial = new StringBuilder();
		final boolean cutByMaxLength = maxLength > 4;
		String partialText;
		SkipTagsState state = SkipTagsState.TEXT;
		char[] cs = html.toCharArray();
		for (char c : cs) {
			switch (c) {
			case '<':
				if (state == SkipTagsState.TEXT) {
					state = SkipTagsState.IGNORE;
					partialText = partial.toString();
					partial.setLength(0);
					if (!partialText.isEmpty()) {
						partialText = StringEscapeUtils.unescapeHtml(partialText);
						result.append(partialText);
						if (cutByMaxLength && result.length() > maxLength) {
							return result.substring(0, maxLength - 3) + "...";
						}
					}
				}
				break;
			case '>':
				state = SkipTagsState.TEXT;
				break;
			default:
				if (state == SkipTagsState.TEXT) {
					partial.append(c);
				}
			}
		}
		partialText = partial.toString();
		if (!partialText.isEmpty()) {
			partialText = StringEscapeUtils.unescapeHtml(partialText);
			result.append(partialText);
			if (cutByMaxLength && result.length() > maxLength) {
				return result.substring(0, maxLength - 3) + "...";
			}
		}
		return result.toString();
	}
	
//	private void add()
	
	/*
	 * Conversion de html a texto mediante parseo del html usando swing
	 */
	@SuppressWarnings("unused")
	private String delegateParse(String html, final int maxLength) throws IOException {
		final StringBuilder s = new StringBuilder();
		final boolean cutByMaxLength = maxLength > 4;
		getParserDelegator().parse(new StringReader(html), new HTMLEditorKit.ParserCallback() {
			boolean append = true;
			/* (non-Javadoc)
			 * @see javax.swing.text.html.HTMLEditorKit.ParserCallback#handleText(char[], int)
			 */
			@Override
			public void handleText(char[] data, int pos) {
				if (append) {
					s.append(data);
					if (cutByMaxLength && s.length() > maxLength) {
						append = false;
					}
				}
			}
		}, true);
		String text = s.toString();
		if (cutByMaxLength && text.length() > maxLength) {
			text = text.substring(0, maxLength - 3) + "...";
		}
		return text;
	}
	private ParserDelegator parserDelegator;
	private ParserDelegator getParserDelegator() {
		if (parserDelegator == null) {
			parserDelegator = new ParserDelegator();
		}
		return parserDelegator;
	}
	
}

