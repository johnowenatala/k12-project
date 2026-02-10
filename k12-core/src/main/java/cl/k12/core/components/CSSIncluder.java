package cl.k12.core.components;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.RenderSupport;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;

public class CSSIncluder {

	@Environmental
	private RenderSupport renderSupport;

	@Parameter(required = true)
	private Asset stylesheet;

	@Parameter(required = false, allowNull = true)
	private String media = null;

	void afterRender() {
		renderSupport.addStylesheetLink(stylesheet, media);
	}

}
