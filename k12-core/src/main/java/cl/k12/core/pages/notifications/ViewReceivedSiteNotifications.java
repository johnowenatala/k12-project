package cl.k12.core.pages.notifications;

import java.util.List;

import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.model.entities.SiteNotification;
import cl.k12.core.services.NotificationManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;

public class ViewReceivedSiteNotifications {

	@Inject
	private NotificationManager notificationManager;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private UserManager userManager;

	public long getPublicNotificationCount() {
		return notificationManager.getPublicNotificationCountForSite(siteLoader.getThisSite());
	}

	public long getPrivateNotificationCount() {
		return notificationManager.getPrivateNotificationCountForSite(siteLoader.getThisSite());
	}

	public List<SiteNotification> getSiteNotificationList() {
		return notificationManager.getNotificationsForSite(siteLoader.getThisSite(), userManager.getCurrentUser());
	}

}
