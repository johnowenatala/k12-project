/**
 * $Id: Migration_28.java 2696 2011-01-11 18:52:52Z john $
 * Based on Migration_28.java 2695 2011-01-11 18:44:48Z john
 */
package cl.k12.migrations;

import static cl.k12.migrations.Migration_23.TABLE_QUESTION;
import static cl.k12.migrations.Migration_24.TABLE_ANSWER;

import java.io.IOException;
import java.io.StringReader;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;

import org.apache.commons.lang.StringEscapeUtils;

import cl.k12.migrations.TransactionalK12Migration;


/**
 * @author john
 * Modifica la tabla de Question para agregar plainText y Answer para agregar qualification
 */
public class Migration_28 extends TransactionalK12Migration {
	
	public void realUp() throws Exception {
		addColumn(column("plainText", VARCHAR,notnull(),length(200)), TABLE_QUESTION);
		addColumn(column("qualification", FLOAT), TABLE_ANSWER);
		
		Connection c = conn();
		PreparedStatement update = c.prepareStatement("UPDATE Question SET plainText = ? WHERE id = ?");
		ResultSet rs = c.createStatement().executeQuery("SELECT q.id as qid, c.`text` as ctext FROM SimpleTextEmbeddedResourceContainer c, Question q WHERE q.container_id = c.id");
		HTML2TextParserImpl parser = new HTML2TextParserImpl();
		while (rs.next()) {
			update.setString(1, parser.parse(rs.getString("ctext"),200));
			update.setLong(2, rs.getLong("qid"));
			update.executeUpdate();
		}
	}
	
	public void realDown() throws Exception {
		dropColumn("qualification", TABLE_ANSWER);
		dropColumn("plainText", TABLE_QUESTION);
	}
	
}

/**
 * Based on cl.k12.core.services.impl.HTML2TextParserImpl
 * rev 2649 2011-01-04 15:23:16Z john
 * Actualizado a
 * HTML2TextParserImpl.java 2671 2011-01-10 15:00:32Z john
 * @author john
 *
 */
class HTML2TextParserImpl {

	public String parse(String html) {
		return parse(html,0);
	}
	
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
