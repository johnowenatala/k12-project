package cl.k12.core.pages.notifications;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.slf4j.Logger;

import cl.k12.core.components.notifications.ViewSentSiteNotificationsList;
import cl.k12.core.components.notifications.ViewSiteNotificationReadStatus;
import cl.k12.core.components.notifications.WriteSiteNotification;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.entities.SiteNotification;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;

@Import( library = "ViewSentSiteNotificationsStatus.js" )
public class ViewSentSiteNotificationsStatus {

	private final static String SHOW_DETAILS = "ShowDetails";
	
	private final static String ZONE_CLIENTID = "sitenoteContent";
	
	@Component
	private Zone sitenoteContent;
	
	@Component
	private WriteSiteNotification writeSiteNotification;

	@Component
	private ViewSiteNotificationReadStatus viewSiteNotificationReadStatus;

	@Component
	private ViewSentSiteNotificationsList viewSentSiteNotificationsList;

	@Inject
	private AccessControlManager accessControlManager;

	@InjectPage
	private ResourceHandlingError errorPage;

	@Inject
	private ComponentResources componentResources;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	public Object getActiveBlock() {
		return viewSentSiteNotificationsList;
	}
	
	public String getZoneId() {
		return ZONE_CLIENTID;
	}

	Object onActivate() {
		try {
			accessControlManager.check(CoreAction.SEND_SITE_NOTIFICATION.toAction(), null);
		} catch (ActionCheckFailureException e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return null;
	}
	
	@Inject
	private Logger logger;

	void afterRender() {
		Link showDetailsEventLink = componentResources.createEventLink(SHOW_DETAILS);
		
		String siteNoteContentId = sitenoteContent.getClientId();
		
		logger.debug("El Id es: " + siteNoteContentId);

		javaScriptSupport.addScript("ViewSentSiteNotificationsStatus.init('%s', '%s')", showDetailsEventLink.toURI(), siteNoteContentId);
	}

	@Log
	@OnEvent(SHOW_DETAILS)
	Object onShowDetails(SiteNotification siteNotification) {
		viewSiteNotificationReadStatus.setSiteNotification(siteNotification);
		return viewSiteNotificationReadStatus;
	}

	Object onGoBack() {
		return viewSentSiteNotificationsList;
	}

	Object onSendNew() {
		return writeSiteNotification;
	}

}
