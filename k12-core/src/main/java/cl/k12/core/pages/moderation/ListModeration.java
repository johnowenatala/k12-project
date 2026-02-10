package cl.k12.core.pages.moderation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.time.DateUtils;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.hibernate.HibernateException;
import org.hibernate.Session;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.Moderable;
import cl.k12.core.model.ModerationAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.ModerationHistory;
import cl.k12.core.model.entities.ModerationInfo;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.ModerationManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.ModerationManager.ModerableType;

public class ListModeration {

	@Inject
	private ModerationManager manager;
	
	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private HibernateSessionManager hsm;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	@InjectPage
	private ResourceHandlingError errorPage;
	
	@Inject
	private LocalizedMessages localizedMessages;
	
	@Property
	private List<ModerationInfo> list;
	
	@Property
	private Map<ModerationInfo, Object> objectsList;
	
	@Property
	private ModerationInfo info;
	
	private Date now;
	
	Object onActivate() {
		try {
			accessControlManager.check(CoreAction.MODERATE_RESOURCE.toAction(), null);
		} catch (ActionCheckFailureException e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return null;
	}
	
	void setupRender() {
		now = new Date();
		list = new ArrayList<ModerationInfo>();
		objectsList = new HashMap<ModerationInfo, Object>();
		List<ModerationInfo> unfilteredList = manager.listModerables();
		Session session = hsm.getSession();
		for (ModerationInfo moderationInfo : unfilteredList) {
			try {
				if (moderationInfo.getHistory() != null && moderationInfo.getHistory().size() > 0) {
					if (moderationInfo.getType() == ModerableType.RESOURCE) {
						Resource resource = resourceManager.get(moderationInfo.getId(),ResourceVersion.NEXT);
						if (resource != null && accessControlManager.hasAccess(CoreAction.MODERATE_RESOURCE.toAction(), resource)) {
							list.add(moderationInfo);
							objectsList.put(moderationInfo, resource);
						}
					} else if (moderationInfo.getType() == ModerableType.MODERABLE) {
						Moderable moderable = (Moderable)session.load(moderationInfo.getEntityClass(), moderationInfo.getId());
						if (moderable != null && accessControlManager.hasAccess(CoreAction.MODERATE_MODERABLE.toAction(), moderable.getParentResource(),moderable)) {
							list.add(moderationInfo);
							objectsList.put(moderationInfo, moderable);
						}
					}
				}
			} catch (UnhandleableException e) {
				e.printStackTrace();
			} catch (HibernateException e) {
				e.printStackTrace();
			} catch (DatabaseException e) {
				e.printStackTrace();
			} catch (Exception e) {
				e.printStackTrace();
			}
		}
	}
	
	private ModerationInfo lastHistoryInfo = null;
	private ModerationHistory lastHistory = null; 
	
	public ModerationHistory getLastHistory() {
		if (lastHistoryInfo != info) {
			List<ModerationHistory> history = info.getHistory();
			lastHistoryInfo = info;
			lastHistory = history.get(history.size()-1);
		}
		return lastHistory;
	}
	
	public String getRowClass() {
		ModerationAction lastAction = getLastHistory().getAction();
		switch (lastAction) {
			case PUBLISH:
				return "approving";
			case REJECT_PUBLISH:
				return "rejecting";
			case REQUIRE_PUBLISH:
				return "outstanding";
			default:
//			case COMMENT:
//			case CANCEL_REQUIREMENT:
				return "";
		}
	}
	
	public String getName() {
		Object object = objectsList.get(info);
		if (info.getType() == ModerableType.RESOURCE) {
			return ((Resource)object).getName();
		}
		return ((Moderable)object).getLocalizedName(localizedMessages);
	}
	
	public String getDate() {
		ModerationHistory history = getLastHistory();
		Date date = history.getDatetime();
		if (DateUtils.isSameDay(now, date)) {
			return new SimpleDateFormat("HH:mm:ss").format(date);
		} else {
			return new SimpleDateFormat("dd/MMM/y HH:mm").format(date);
		}
	}
	
	public boolean isResource() {
		return info.getType() == ModerableType.RESOURCE;
	}
	
	@SuppressWarnings("unchecked")
	public List getLinkContext() {
		return Arrays.asList(ModerableType.RESOURCE.name(),info.getId());
	}
}
