package cl.k12.core.components.notifications;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteNotification;
import cl.k12.core.pages.notifications.ViewReceivedSiteNotifications;
import cl.k12.core.services.NotificationManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;

@Import(library="SiteNotifications.js")
public class SiteNotifications {

	@Parameter(allowNull = false)
	private Site site;

	@Inject
	private NotificationManager notificationManager;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private UserManager userManager;

	@Inject
	private ComponentResources componentResources;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;

	@Property
	private SiteNotificationController siteNotificationController;
	
	@Inject
	private Messages messages;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	public static class SiteNotificationController {

		private SiteNotification siteNotification;
		private boolean read;

		public SiteNotificationController(SiteNotification siteNotification, boolean read) {
			super();
			this.siteNotification = siteNotification;
		}

		public void setSiteNotification(SiteNotification siteNotification) {
			this.siteNotification = siteNotification;
		}

		public SiteNotification getSiteNotification() {
			return siteNotification;
		}

		public void setRead(boolean read) {
			this.read = read;
		}

		public boolean getRead() {
			return read;
		}
	}

	void setupRender() {
		if (!componentResources.isBound("site")) {
			site = siteLoader.getThisSite();
		}
	}

	void afterRender() {
		javaScriptSupport.addScript("SiteNotifications.create(\"%s\");", getGoToNotificationListEventURL());
	}

	@Log
	Object onActionFromMarkAsRead(SiteNotification notification) {
		setupRender();
		JSONObject responseValue = new JSONObject();

		String notificationDiv = "siteNotificationDiv-" + notification.getId();

		if (notificationManager.isNotificationReadBySite(notification, site)) {
			notificationManager.markasUnreadBySite(notification, site);
			responseValue.put("script", "SiteNotifications.changeClass('" + notificationDiv + "', false);");
		} else {
			notificationManager.markAsReadBySite(notification, site);
			responseValue.put("script", "SiteNotifications.changeClass('" + notificationDiv + "', true);");
		}

		return responseValue;
	}

	private String getGoToNotificationListEventURL() {
		Link link = pageRenderLinkSource.createPageRenderLink(ViewReceivedSiteNotifications.class);
		return link.toURI();
	}

	public String getUnreadCount() {
		StringBuilder builder = new StringBuilder();

		long publicNotificationCount = notificationManager.getPublicNotificationCountForSite(site);
		long privateNotications = notificationManager.getUnreadCountForSite(site) - publicNotificationCount;

		if (userManager.isAdmin()) {
			builder.append(publicNotificationCount + privateNotications);
		} else {
			builder.append(publicNotificationCount);
			if (privateNotications > 0) {
				builder.append("+");
			}
		}
		return builder.toString();
	}

	public long getPublicUnreadCount() {
		return notificationManager.getPublicNotificationCountForSite(site);
	}

	public long getPrivateUnreadCount() {
		return notificationManager.getPrivateNotificationCountForSite(site);
	}

	public String getSiteNotificationCSSClass() {
		if (siteNotificationController.getSiteNotification().getIsPublicNotification()) {
			return "public";
		} else {
			return "private";
		}
	}

	public String getSiteNotificationPublicStatus() {
		if (siteNotificationController.getSiteNotification().getIsPublicNotification()) {
			return messages.get("public");
		} else {
			return messages.get("private");
		}
	}

	/***
	 * Retorna la lista de notificaciones no leidas que el usuario actual puede
	 * ver.
	 * 
	 * @return
	 */
	public List<SiteNotificationController> getSiteNotificationList() {
		List<SiteNotification> notifications = notificationManager.getNotificationsForSite(site, userManager
				.getCurrentUser());

		List<SiteNotificationController> notificationList = new ArrayList<SiteNotificationController>(notifications
				.size());

		for (SiteNotification siteNotification : notifications) {
			if (!notificationManager.isNotificationReadBySite(siteNotification, siteLoader.getThisSite())) {
				notificationList.add(new SiteNotificationController(siteNotification, false));
			}
		}

		return notificationList;
	}

	public boolean getUserIsAdmin() {
		return userManager.isAdmin();
	}

	public SimpleDateFormat getDateFormat() {
		return new SimpleDateFormat("d 'de' MMM y");
	}

	public boolean getSiteHasPrivateNotifications() {
		return (notificationManager.getPrivateNotificationCountForSite(site)) > 0;
	}

	public String getReadStatusCSSClass() {
		SiteNotification sitenotification = siteNotificationController.getSiteNotification();
		if (notificationManager.isNotificationReadBySite(sitenotification, site)) {
			return "readNote";
		} else {
			return "unreadNote";
		}
	}

	public String getSiteNotificationMessage() {
		return notificationManager.getMessagePreview(siteNotificationController.getSiteNotification());

	}
}
