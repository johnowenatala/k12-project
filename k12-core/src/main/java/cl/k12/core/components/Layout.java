package cl.k12.core.components;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.SymbolConstants;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.model.UserSessionState;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.internal.CoreConstants;
import cl.k12.core.util.K12Utils;

@Import(stylesheet = { "classpath:/${ck.components}/window/themes/default.css","generated:css/skin.css" }, 
		library = { "classpath:/${ck.components}/window/window.js","classpath:/${ck.components}/window/window_effects.js" },
		stack = CoreConstants.K12_CORE_STACK_NAME)
public class Layout {
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@SuppressWarnings("unused")
	@Inject @Symbol(SymbolConstants.APPLICATION_VERSION)
	@Property
	private String k12version;
	
	@Inject @Symbol(SymbolConstants.PRODUCTION_MODE)
	private boolean productionMode;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	@Property(write=false)
	private UserSessionState sessionState;

	@SuppressWarnings("unused")
	@Inject
	@Path("context:favicon.ico")
	@Property
	private Asset favicon;

	/**
	 * Texto para poner en el tag &lt;title&gt;
	 */
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL, value = "")
	private String title;
	
	@SuppressWarnings("unused")
	@Property
	@Parameter(required = false, defaultPrefix = BindingConstants.LITERAL, value = "false")
	private boolean hideLogin;

	@SuppressWarnings("unused")
	@Property
	private String ieDivOpen = "<!--[if IE 6]><div id=\"IE6Root\"><![endif]--><!--[if IE 7]><div id=\"IE7Root\"><![endif]-->";

	@SuppressWarnings("unused")
	@Property
	private String ieDivClose = "<!--[if IE 6]></div><![endif]--><!--[if IE 7]></div><![endif]-->";

	void afterRender(MarkupWriter writer) {
		javaScriptSupport.addScript("K12.verifyIE6();");
	}

	public String getTitle() {
		return title;
	}

	public String getSiteName() {
		return siteLoader.getThisSite().getName();
	}
	
	public boolean isEditingMainMenu() {
		return sessionState.isEditMode() && sessionState.isEditingMenu();
	}
	
	public String getWebTrackingCode() {
		return siteLoader.getThisSite().getWebTrackingCode();
	}
	
	public boolean getHasWebTrackingCode() {
		return productionMode ? siteLoader.getThisSite().getWebTrackingCode() != null && !siteLoader.getThisSite().getWebTrackingCode().isEmpty() : false;
	}
	
	public String getServerName() {
		return K12Utils.getLocalName();
	}
}
