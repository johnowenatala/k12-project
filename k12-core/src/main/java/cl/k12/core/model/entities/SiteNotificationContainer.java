package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinTable;
import javax.persistence.MapKeyJoinColumn;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;

@Entity
public class SiteNotificationContainer extends NotificationContainer<Site> {

	@OneToOne(fetch = FetchType.LAZY)
	private Site owner;

	@ElementCollection(fetch = FetchType.LAZY)
	@JoinTable
	@MapKeyJoinColumn(name = "notification")
	@Column(name = "readStatus")
	private Map<Notification<Site>, Boolean> receivedNotifications = new HashMap<Notification<Site>, Boolean>();

	@OneToMany(fetch = FetchType.LAZY)
	private List<Notification<Site>> sentNotifications = new ArrayList<Notification<Site>>();

	@Override
	public void setOwner(Site owner) {
		this.owner = owner;
	}

	@Override
	public Site getOwner() {
		return owner;
	}

	@Override
	public Map<Notification<Site>, Boolean> getReceivedNotifications() {
		return receivedNotifications;
	}

	@Override
	public List<Notification<Site>> getSentNotifications() {
		return sentNotifications;
	}

	@Override
	public void setSentNotifications(List<Notification<Site>> sentNotifications) {
		this.sentNotifications = sentNotifications;
	}

	@Override
	public void setReceivedNotifications(Map<Notification<Site>, Boolean> receivedNotifications) {
		this.receivedNotifications = receivedNotifications;
	}

	@Override
	public void addSentNotification(Notification<Site> notification) {
		sentNotifications.add(notification);
	}

	@Override
	public void addReceivedNotification(Notification<Site> notification) {
		receivedNotifications.put(notification, false);
		unreadCount++;
	}

	public void markSiteNotificationAsRead(Notification<Site> notification) {
		if (receivedNotifications.containsKey(notification)) {
			receivedNotifications.put(notification, true);
			unreadCount--;
		}
	}

	public void markSiteNotificationAsUnread(Notification<Site> notification) {
		if (receivedNotifications.containsKey(notification)) {
			receivedNotifications.put(notification, false);
			unreadCount++;
		}
	}
}
