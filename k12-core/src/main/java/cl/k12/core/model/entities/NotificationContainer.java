package cl.k12.core.model.entities;

import java.util.List;
import java.util.Map;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class NotificationContainer<T> {

	@Id
	@GeneratedValue
	private long id;

	@Basic
	protected long unreadCount = 0;

	public long getId() {
		return id;
	}	

	public void setId(long id) {
		this.id = id;
	}

	public long getUnreadCount() {
		return unreadCount;
	}

	public abstract Map<Notification<T>, Boolean> getReceivedNotifications();

	public abstract void setReceivedNotifications(Map<Notification<T>, Boolean> receivedNotifications);

	public abstract List<Notification<T>> getSentNotifications();

	public abstract void setSentNotifications(List<Notification<T>> sentNotifications);

	public abstract T getOwner();

	public abstract void setOwner(T owner);

	public abstract void addSentNotification(Notification<T> notification);

	public abstract void addReceivedNotification(Notification<Site> notification);
}
