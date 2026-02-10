package cl.k12.core.services;

import java.util.List;

import org.apache.tapestry5.hibernate.annotations.CommitAfter;

import cl.k12.core.model.entities.Notification;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteNotification;
import cl.k12.core.model.entities.User;

public interface NotificationManager {

	public static final int MESSAGE_PREVIEW_SIZE = 160;

	@CommitAfter
	public void sendNotificationToSite(SiteNotification notification);

	/***
	 * Entrega la lista de notificaciones enviadas por el sitio
	 * 
	 * @param site
	 * @return
	 */
	public List<SiteNotification> getSentNotificationsFromSite(Site site);

	/***
	 * Revisa el estado de la notificacion para el sitio: Si esta fue leida o
	 * no.
	 * 
	 * @param notification
	 * @param site
	 * @return
	 */
	boolean isNotificationReadBySite(Notification<Site> notification, Site site);

	@CommitAfter
	public void markAsReadBySite(Notification<Site> notification, Site site);

	@CommitAfter
	public void markasUnreadBySite(Notification<Site> notification, Site site);

	/***
	 * Obtiene la cantidad de notificaciones marcadas como no leidas para el
	 * sitio, ya sea publicas o privadas.
	 * 
	 * @param site
	 * @return
	 */
	long getUnreadCountForSite(Site site);

	/***
	 * Entrega la lista de notificaciones que el usuario puede ver para ese
	 * sitio
	 * 
	 * @param site
	 * @param user
	 * @return La lista de notificaciones.
	 */
	List<SiteNotification> getNotificationsForSite(Site site, User user);

	/***
	 * Obtiene la cantidad de notificaciones publicas no leidas para este sitio.
	 * 
	 * @param site
	 * @return
	 */
	long getPublicNotificationCountForSite(Site site);

	/***
	 * Obtiene la cantidad de notificaciones privadas no leidas para el sitio
	 * 
	 * @param site
	 * @return
	 */
	long getPrivateNotificationCountForSite(Site site);

	/***
	 * Obtiene la notificacion pedida desde el contenedor del sitio, o null si
	 * es que este no contiene a la notificación.
	 * 
	 * @param id
	 * @param site
	 * @return
	 */
	Notification<Site> getSiteNotification(long id, Site site);

	/***
	 * Retorna el mensaje cortado
	 * 
	 * @param notification
	 * @return
	 */
	String getMessagePreview(Notification<?> notification);

	/**
	 * Dada una notificación y un estado (true=leido, false=no leido), retorna
	 * la cantidad de sitios que tienen esa notificación como estado.
	 * 
	 * @param notification
	 * @param readStatus
	 * @return
	 */
	long getSitesCount(SiteNotification notification, boolean readStatus);
}
