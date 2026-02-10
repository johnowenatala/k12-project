package cl.k12.core.services.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import cl.k12.core.model.dao.SiteNotificationContainerDAO;
import cl.k12.core.model.dao.SiteNotificationDAO;
import cl.k12.core.model.entities.Notification;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteNotification;
import cl.k12.core.model.entities.SiteNotificationContainer;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.NotificationManager;
import cl.k12.core.services.UserManager;

public class NotificationManagerImpl implements NotificationManager {

	private DAOFactory daoFactory;

	private SiteNotificationContainerDAO siteNotificationContainerDAO;

	private SiteNotificationDAO notificationDAO;

	private UserManager userManager;

	public NotificationManagerImpl(DAOFactory daoFactory, UserManager userManager) {
		this.daoFactory = daoFactory;
		this.userManager = userManager;

		this.siteNotificationContainerDAO = this.daoFactory.getSiteNotificationContainerDAO();
		this.notificationDAO = this.daoFactory.getSiteNotificationDAO();
	}

	@Override
	public void sendNotificationToSite(SiteNotification notification) {
		notificationDAO.doSave(notification);

		Set<Site> destinataries = notification.getDestinataries();
		for (Site site : destinataries) {
			SiteNotificationContainer notificationContainer = siteNotificationContainerDAO.getContainerFor(site);
			notificationContainer.addReceivedNotification(notification);
			siteNotificationContainerDAO.doSave(notificationContainer);
		}

		Site owner = notification.getOwner();
		SiteNotificationContainer ownerContainer = siteNotificationContainerDAO.getContainerFor(owner);
		ownerContainer.addSentNotification(notification);
		siteNotificationContainerDAO.doSave(ownerContainer);
	}

	@Override
	public long getUnreadCountForSite(Site site) {
		SiteNotificationContainer container = siteNotificationContainerDAO.getContainerFor(site);

		return container.getUnreadCount();
	}

	@Override
	public long getPublicNotificationCountForSite(Site site) {
		SiteNotificationContainer container = siteNotificationContainerDAO.getContainerFor(site);

		long publicCount = 0;

		for (Notification<Site> notification : container.getReceivedNotifications().keySet()) {
			if (((SiteNotification) notification).getIsPublicNotification()
					&& !isNotificationReadBySite(notification, site)) {
				publicCount++;
			}
		}

		return publicCount;
	}

	@Override
	public long getPrivateNotificationCountForSite(Site site) {
		return getUnreadCountForSite(site) - getPublicNotificationCountForSite(site);
	}

	@Override
	public List<SiteNotification> getSentNotificationsFromSite(Site site) {

		SiteNotificationContainer container = siteNotificationContainerDAO.getContainerFor(site);
		List<Notification<Site>> notifications = container.getSentNotifications();

		return getSiteNotificationList(notifications);
	}

	@Override
	public boolean isNotificationReadBySite(Notification<Site> notification, Site site) {
		SiteNotificationContainer notificationContainer = siteNotificationContainerDAO.getContainerFor(site);

		Map<Notification<Site>, Boolean> receivedNotifications = notificationContainer.getReceivedNotifications();

		Boolean read = receivedNotifications.get(notification);
		if (read == null) {

			return false;
		}
		return read.booleanValue();
	}

	@Override
	public void markAsReadBySite(Notification<Site> notification, Site site) {
		SiteNotificationContainer container = siteNotificationContainerDAO.getContainerFor(site);
		container.markSiteNotificationAsRead(notification);
		daoFactory.commit();
	}

	@Override
	public void markasUnreadBySite(Notification<Site> notification, Site site) {
		SiteNotificationContainer container = siteNotificationContainerDAO.getContainerFor(site);
		container.markSiteNotificationAsUnread(notification);
		daoFactory.commit();
	}

	@Override
	public Notification<Site> getSiteNotification(long id, Site site) {
		SiteNotificationContainer container = siteNotificationContainerDAO.getContainerFor(site);
		Notification<Site> notification = notificationDAO.doRetrieve(id, false);

		Notification<Site> containerNotification = null;
		Map<Notification<Site>, Boolean> receivedNotifications = container.getReceivedNotifications();

		if (receivedNotifications.containsKey(notification)) {
			containerNotification = notification;
		}

		return containerNotification;
	}

	@Override
	public List<SiteNotification> getNotificationsForSite(Site site, User user) {
		Map<Notification<Site>, Boolean> notifications = new HashMap<Notification<Site>, Boolean>();

		if (userManager.isAdmin(user)) {
			notifications = getReceivedNotificationsForSite(site);
		} else {
			notifications = getPublicNotificationsForSite(site);
		}

		return getSiteNotificationList(notifications.keySet());
	}

	private Map<Notification<Site>, Boolean> getReceivedNotificationsForSite(Site site) {
		SiteNotificationContainer siteNotificationContainer = siteNotificationContainerDAO.getContainerFor(site);
		return siteNotificationContainer.getReceivedNotifications();
	}

	private Map<Notification<Site>, Boolean> getPublicNotificationsForSite(Site site) {

		Map<Notification<Site>, Boolean> publicNotifications = new HashMap<Notification<Site>, Boolean>();

		for (Notification<Site> notification : getReceivedNotificationsForSite(site).keySet()) {
			if (((SiteNotification) notification).getIsPublicNotification()) {
				publicNotifications.put(notification, getReceivedNotificationsForSite(site).get(notification));
			}
		}

		return publicNotifications;
	}

	private List<SiteNotification> getSiteNotificationList(Collection<Notification<Site>> notificationCollection) {
		List<SiteNotification> notifications = new ArrayList<SiteNotification>(notificationCollection.size());

		for (Notification<Site> notification : notificationCollection) {
			SiteNotification siteNotification = (SiteNotification) notification;
			notifications.add(siteNotification);
		}

		Collections.sort(notifications, new Comparator<SiteNotification>() {

			@Override
			public int compare(SiteNotification o1, SiteNotification o2) {
				return -(o1.getSentAt().compareTo(o2.getSentAt()));
			}
		});

		return notifications;
	}

	@Override
	public String getMessagePreview(Notification<?> notification) {
		String message = notification.getMessage();

		int maxLength = MESSAGE_PREVIEW_SIZE;

		if (message.length() >= maxLength) {
			StringBuilder messageBuilder = new StringBuilder();
			messageBuilder.append(message.substring(0, maxLength));
			messageBuilder.append("...");
			message = messageBuilder.toString();
		}
		return message;
	}

	@Override
	public long getSitesCount(SiteNotification notification, boolean readStatus) {
		Set<Site> sites = notification.getDestinataries();
		long numberOfRecipients = sites.size();
		long numberOfSitesThatHaveReadTheNotification = 0;

		for (Site site : sites) {
			if (isNotificationReadBySite(notification, site)) {
				numberOfSitesThatHaveReadTheNotification++;
			}
		}
		if (readStatus) {
			return numberOfSitesThatHaveReadTheNotification;
		} else {
			return numberOfRecipients - numberOfSitesThatHaveReadTheNotification;
		}

	}

}
