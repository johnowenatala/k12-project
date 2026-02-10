package cl.k12.core.components.notifications;

import java.text.DateFormat;
import java.util.Set;

import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteNotification;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.NotificationManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.FormatUtils;

@Import(library="SiteNotificationPrinter.js")
public class SiteNotificationPrinter {

	@Parameter(required = true, allowNull = false)
	private SiteNotification siteNotification;

	@Inject
	private NotificationManager notificationManager;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private UserManager userManager;
	
	@Inject
	private Messages messages;

	public void setSiteNotification(SiteNotification siteNotification) {
		this.siteNotification = siteNotification;
	}

	public SiteNotification getSiteNotification() {
		return siteNotification;
	}

	public String getPublicPrivateCSSClass() {
		if (siteNotification.getIsPublicNotification()) {
			return "publicNote";
		} else {
			return "privateNote";
		}
	}

	public DateFormat getDateFormat() {
		return (DateFormat) FormatUtils.getLongDateTimeFormat();
	}

	public String getReadUnreadCSSClass() {
		if (notificationManager.isNotificationReadBySite(siteNotification, siteLoader.getThisSite())) {
			return "readNote";
		} else {
			return "unreadNote";
		}
	}

	public String getSiteNotificationPublicStatus() {
		if (siteNotification.getIsPublicNotification()) {
			return messages.get("public");
		} else {
			return messages.get("private");
		}
	}

	public boolean getUserIsAdmin() {
		return userManager.isAdmin();
	}

	public String getReadStatus() {
		if (notificationManager.isNotificationReadBySite(siteNotification, siteLoader.getThisSite())) {
			return messages.get("read");
		} else {
			return messages.get("unread");
		}
	}

	@Log
	Object onActionFromToggleNotificationReadStatus(SiteNotification siteNotification) {
		String notificationDiv = "siteNotification-" + siteNotification.getId();

		Site site = siteLoader.getThisSite();
		String script = "";
		if (notificationManager.isNotificationReadBySite(siteNotification, site)) {
			notificationManager.markasUnreadBySite(siteNotification, site);
			script = "SiteNotificationPrinter.changeClass('" + notificationDiv + "',false);";
		} else {
			notificationManager.markAsReadBySite(siteNotification, site);
			script = "SiteNotificationPrinter.changeClass('" + notificationDiv + "',true);";
		}

		return new RenderDecorator().addScript(script);
	}

	public boolean isSentToCurrentSite() {
		Site currentSite = siteLoader.getThisSite();
		Set<Site> recipients = siteNotification.getDestinataries();

		return recipients.contains(currentSite);

	}
}
