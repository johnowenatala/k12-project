package cl.k12.core.components.notifications;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Checkbox;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.model.dao.SiteDAO;
import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteNotification;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.NotificationManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.SafeCast;

@Import(library="WriteSiteNotification.js")
public class WriteSiteNotification {

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private UserManager userManager;

	@Inject
	private NotificationManager notificationManager;

	@Inject
	private DAOFactory factory;

	private List<SiteRow> possibleRecipients;

	@SuppressWarnings("unused")
	@Property
	private SiteRow siteRow;

	@Property
	private String message;

	@Property
	private String subject;

	@SuppressWarnings("unused")
	@Property
	private boolean allSitesChecked;

	@SuppressWarnings("unused")
	@Property
	private SiteNotification sentNotification;

	@SuppressWarnings("unused")
	@Property
	private SiteNotificationInfo siteNotificationInfo;

	@Property
	private boolean publicNotification;

	@InjectComponent
	private Form writeNotification;

	@InjectComponent
	private Checkbox selectAllCheckbox;

	@Inject
	private Messages messageCatalog;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@SuppressWarnings("unused")
	@Property
	private ValueEncoder<SiteRow> siteEncoder = new ValueEncoder<SiteRow>() {

		@Override
		public SiteRow toValue(String clientValue) {
			try {
				Integer key = Integer.parseInt(clientValue);
				for (SiteRow siteRow : possibleRecipients) {
					if (siteRow.getSite().getId() == key.intValue()) {
						return siteRow;
					}
				}
			} catch (NumberFormatException e) {
			}
			return null;
		}

		@Override
		public String toClient(SiteRow value) {
			return "" + value.getSite().getId();
		}
	};

	public class SiteNotificationInfo {
		private Site site;
		private boolean read;

		public SiteNotificationInfo(Site site, boolean read) {
			this.site = site;
			this.read = read;
		}

		public Site getSite() {
			return site;
		}

		public boolean isRead() {
			return read;
		}

	}

	public class SiteRow {
		private Site site;
		private boolean checked;

		public SiteRow(Site site, boolean checked) {
			this.site = site;
			this.checked = checked;
		}

		public Site getSite() {
			return site;
		}

		public void setSite(Site site) {
			this.site = site;
		}

		public boolean isChecked() {
			return checked;
		}

		public void setChecked(boolean checked) {
			this.checked = checked;
		}
	}

	boolean setupRender() {
		Site site = siteLoader.getThisSite();
		if(SafeCast.is(site, School.class)) {
			return false;
		}
		return true;
	}

	void afterRender() {
		String selectAllCheckboxId = selectAllCheckbox.getClientId();

		javaScriptSupport.addScript("WriteSiteNotification.init('%s')", selectAllCheckboxId);

	}

	void onPrepareFromWriteNotification() {
		Site site = siteLoader.getThisSite();
		SiteDAO siteDAO = factory.getSiteDAO();
		List<Site> children = siteDAO.findDescendantSites(site);
		possibleRecipients = new ArrayList<SiteRow>(children.size());
		for (Site recipientSite : children) {
			SiteRow siteRow = new SiteRow(recipientSite, false);
			possibleRecipients.add(siteRow);
		}
	}

	@Log
	void onSuccessFromWriteNotification() {
		SiteNotification siteNotification = new SiteNotification();

		siteNotification.setFrom(userManager.getCurrentUser());
		siteNotification.setOwner(siteLoader.getThisSite());
		siteNotification.setMessage(message);
		siteNotification.setSubject(subject);
		siteNotification.setDestinataries(getRecipientSites(possibleRecipients));
		siteNotification.setSentAt(new Date());
		siteNotification.setIsPublicNotification(publicNotification);

		notificationManager.sendNotificationToSite(siteNotification);

	}

	void onValidateFormFromWriteNotification() {
		boolean oneSiteChecked = false;
		for (SiteRow localsiteRow : possibleRecipients) {
			oneSiteChecked = localsiteRow.isChecked();
			if (oneSiteChecked) {
				break;
			}
		}
		if (!oneSiteChecked) {
			writeNotification.recordError(messageCatalog.get("selected-site-required"));
		}
	}

	public List<SiteRow> getPossibleRecipients() {
		Collections.sort(possibleRecipients, new Comparator<SiteRow>() {

			@Override
			public int compare(SiteRow o1, SiteRow o2) {
				return o1.getSite().getName().toLowerCase().compareTo(o2.getSite().getName().toLowerCase());
			}
		});
		return possibleRecipients;
	}

	private Set<Site> getRecipientSites(List<SiteRow> possibleRecipients) {
		Set<Site> recipients = new HashSet<Site>();

		for (SiteRow siteRow : possibleRecipients) {
			if (siteRow.isChecked()) {
				recipients.add(siteRow.getSite());
			}
		}

		return recipients;
	}

}
