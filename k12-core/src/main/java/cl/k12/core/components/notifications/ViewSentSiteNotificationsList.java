package cl.k12.core.components.notifications;

import java.text.SimpleDateFormat;
import java.util.List;

import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteNotification;
import cl.k12.core.services.NotificationManager;
import cl.k12.core.services.SiteLoader;

@Import(library="ViewSentSiteNotificationsList.js")
public class ViewSentSiteNotificationsList {

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private NotificationManager notificationManager;

	@Property
	private SiteNotification siteNotification;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	void afterRender() {
		javaScriptSupport.addScript("ViewSentSiteNotificationsList.init();");
	}
	
	public String getPreviewMessage() {
		return notificationManager.getMessagePreview(siteNotification);
	}

	public List<SiteNotification> getSentNotifications() {
		Site site = siteLoader.getThisSite();

		List<SiteNotification> sentNotifications = notificationManager.getSentNotificationsFromSite(site);

		return sentNotifications;
	}

	public SimpleDateFormat getDateFormat() {
		return new SimpleDateFormat("dd'/'MMM'/'yy");
	}

	public String getCSSClass() {
		if (siteNotification.getIsPublicNotification()) {
			return "public";
		} else {
			return "private";
		}
	}

	public long getNotificationUnreadCount() {
		return notificationManager.getSitesCount(siteNotification, false);
	}

	public long getNotificationReadCount() {
		return notificationManager.getSitesCount(siteNotification, true);
	}
}
