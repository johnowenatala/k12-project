package cl.k12.core.components.notifications;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteNotification;
import cl.k12.core.services.NotificationManager;

public class ViewSiteNotificationReadStatus {

	@Inject
	private NotificationManager notificationManager;
	
	@Inject
	private Messages messages;

	private SiteNotification siteNotification;

	@Property
	private Site site;

	public void setSiteNotification(SiteNotification siteNotification) {
		this.siteNotification = siteNotification;
	}

	public SiteNotification getSiteNotification() {
		return this.siteNotification;
	}

	public List<Site> getRecipientList() {
		Set<Site> recipients = siteNotification.getDestinataries();
		List<Site> recipientsList = new ArrayList<Site>(recipients);
		Collections.sort(recipientsList, new Comparator<Site>() {

			@Override
			public int compare(Site o1, Site o2) {
				return o1.getName().toLowerCase().compareTo(o2.getName().toLowerCase());
			}});
		return recipientsList;
	}

	public String getSiteReadStatus() {
		if (notificationManager.isNotificationReadBySite(siteNotification, site)) {
			return messages.get("read");
		} else {
			return messages.get("unread");
		}
	}

}
