package cl.k12.core.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.LoginFailure;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.MainSite;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.Login;
import cl.k12.core.pages.ViewCore;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.LoginManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.SafeCast;

@SupportsInformalParameters
@Import( library = { "../js/RolloverMenu.js" })
public class LoginBar {

	@SuppressWarnings("unused")
	@Property
	@Parameter(required = false, defaultPrefix = BindingConstants.PROP, value = "false")
	private boolean hideLogin;

	@Inject
	private UserManager userManager;

	@Inject
	private SiteLoader siteLoader;
	
	@Inject
	private ComponentResources resources;

	@Inject
	private AccessControlManager accessControlManager;

	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@Inject
	private Request request;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	@Property
	private UserSessionState sessionState;

	void beginRender(MarkupWriter writer) {
		writer.element(resources.getElementName("div"));
		resources.renderInformalParameters(writer);
	}

	void afterRender(MarkupWriter writer) {
		writer.end();
		if (sessionState.isLoggedIn()) {
			javaScriptSupport.addScript("new RolloverMenu($('%s'),$('%s'), -100)", getActionMenuButtonClientId(),
					getActionMenuDialogClientId());
		}
	}

	@Property
	private String username;

	@Property
	private String password;

	@Inject
	private LoginManager loginManager;
	
	Object onSuccessFromLoginForm() {
		LoginFailure lf = loginManager.loginWithTriesLimit(username, password);
		if (lf != null) {
//			return pageRenderLinkSource.createPageRenderLinkWithContext(ViewCore.class,8439);
			return pageRenderLinkSource.createPageRenderLinkWithContext(Login.class,lf.encode(),resources.getPageName(),request.getParameter("t:ac"));
		}
		return true;
		
	}

	Object onActionFromLogoutButton() {
		loginManager.logout();
		return ViewCore.class;
	}

	void onActionFromToggleEditMode() {
		if (sessionState.isLoggedIn()) {
			sessionState.setEditMode(!sessionState.isEditMode());
		} else {
			sessionState.setEditMode(false);
		}
	}

	public String getActionMenuButtonClientId() {
		return "welcome";
	}

	public String getActionMenuDialogClientId() {
		return "actionMenuDialog";
	}
	
	public User getCurrentUser() {
		return sessionState.getCurrentUser();
	}
	
	public boolean isLoggedIn() {
		return sessionState.isLoggedIn();
	}

	public String getToggleEditModeId() {
		if (sessionState.isEditMode()) {
			return "opt_editMode_on";
		} else {
			return "opt_editMode_off";
		}
	}

	public boolean getCanListUsers() {
		return accessControlManager.hasAccess(CoreAction.LIST_USERS.toAction(), null);
	}

	public boolean getCanEditConfiguration() {
		return accessControlManager.hasAccess(CoreAction.EDIT_SITE_CONFIGURATION.toAction(), null);
	}

	public boolean getCanModerate() {
		return accessControlManager.hasAccess(CoreAction.MODERATE_RESOURCE.toAction(), null);
	}

	public boolean isCanSendSiteNotification() {
		Site thisSite = siteLoader.getThisSite();

		boolean siteCanSend = false; 
		boolean userHasAccess = false; 

		siteCanSend = SafeCast.is(thisSite,Supporter.class) || SafeCast.is(thisSite, MainSite.class);
		userHasAccess = accessControlManager.hasAccess(CoreAction.SEND_SITE_NOTIFICATION.toAction(), null);
		
		return siteCanSend && userHasAccess;
	}
	
	public boolean isCanDocRequestCreate() {
		return accessControlManager.hasAccess("CREATE_DOC_REQUEST", null, siteLoader.getThisSite());
	}
	
	public boolean isCanDocRequestReview() {
		return accessControlManager.hasAccess("REVIEW_DOC_REQUEST", null, siteLoader.getThisSite());
	}

//	public String getSubmitButtonClientId() {
//		return userFormSubmit.getClientId();
//	}
}
