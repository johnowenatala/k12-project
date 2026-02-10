package cl.k12.core.components.noie;

import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/***
 * Clase para mostrar un mensaje de actualización cuando el usuario use Internet
 * Explorer 6, cuyo User-Agent es
 * "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.0)"
 */
@Import(stylesheet="context:css/noie6.css", library="${core.js}/noie.js")
public class NoIE {

	private static final String NO_IE6 = "noIE6";

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	public String getClientId() {
		return NO_IE6;
	}

	void afterRender() {
		javaScriptSupport.addScript(String.format("new NoIE(\"%s\");", getClientId()));
	}
}
