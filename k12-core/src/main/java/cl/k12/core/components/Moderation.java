package cl.k12.core.components;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.apache.commons.lang.time.DateUtils;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.Moderable;
import cl.k12.core.model.ModerationAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.ModerationHistory;
import cl.k12.core.model.entities.ModerationInfo;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.ModerationManager;
import cl.k12.core.services.ResourceManager;

public class Moderation {

	@Parameter(allowNull=false,required=true,defaultPrefix=BindingConstants.PROP, name="for",principal=true)
	private Object moderableObject;
	
	@Parameter(defaultPrefix=BindingConstants.LITERAL,value="false")
	private boolean onlyModerated;
	
	@Parameter(defaultPrefix=BindingConstants.LITERAL,value="false")
	private boolean onlyModerator;
	
	@Parameter(defaultPrefix=BindingConstants.LITERAL,value="",allowNull=false)
	private String attachedMessage;
	
	private Object loadedModerableObject;
	
	@Property
	private ModerationInfo info;
	
	@Property
	private ModerationHistory history;
	
	@Property
	private boolean moderator = false;
	
	@Property
	private String message;
	
	@SuppressWarnings("unused")
	@Property
	private String responseMessage;
	
	@SuppressWarnings("unused")
	@Property
	private boolean showActions;
	
	@Property
	private Resource resource;
	
	private Moderable moderable;
	
	@Inject
	private ModerationManager manager;
	
	@Inject
	private AccessControlManager accessControlManager;

	@Inject
	private LocalizedMessages localizedMessages;
	
	@Inject
	private Messages messages;
	
	@Inject
	private Block moderationFormBlock;
	
	private ModerationAction action;
	
	private Date now;
	
	boolean setupRender() {
		showActions = false;
		loadedModerableObject = moderableObject;
		loadObject();
		if (resource != null) {
			moderator = accessControlManager.hasAccess(CoreAction.MODERATE_RESOURCE.toAction(), resource);
			if (!moderator && !accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE_MODERATED.toAction(), resource)) {
				//no podria hacer nada, asi que no tiene importancia uqe le mostremos la informacion de moderacion
				return false;
			}
			if ((moderator && !onlyModerated)
					|| (!moderator && !onlyModerator)) {
				showActions = true;
			}
			loadModerationInfo(resource);
		} else if (moderable != null) {
			moderator = accessControlManager.hasAccess(CoreAction.MODERATE_MODERABLE.toAction(), moderable.getParentResource(),moderable);
			if (!moderator && !accessControlManager.hasAccess(CoreAction.PUBLISH_MODERABLE_MODERATED.toAction(), moderable.getParentResource(),moderable)) {
				//no podria hacer nada, asi que no tiene importancia uqe le mostremos la informacion de moderacion
				return false;
			}
			if ((moderator && !onlyModerated)
					|| (!moderator && !onlyModerator)) {
				showActions = true;
			}
			loadModerationInfo(moderable);
		}
		if (info != null) {
			now = new Date();
			return true;
		}
		return false;
	}
	
	private void loadModerationInfo(Resource resource) {
		info = manager.findModerationInfo(resource);
		if (info == null && !moderator) {
			info = manager.createModerationInfo(resource);
		}
	}
	
	private void loadModerationInfo(Moderable moderable) {
		info = manager.findModerationInfo(moderable);
		if (info == null && !moderator) {
			info = manager.createModerationInfo(moderable);
		}
	}
	
	public void loadObject() {
		if (loadedModerableObject instanceof Resource) {
			resource = (Resource)loadedModerableObject;
			moderable = null;
		} else if (loadedModerableObject instanceof Moderable) {
			resource = null;
			moderable = (Moderable)loadedModerableObject;
		}
	}
	
	@Inject
	private ResourceManager resourceManager;
	
	public Resource reload(Resource r) {
		try {
			return resourceManager.get(r.getId(), ResourceVersion.NEXT);
		} catch (UnhandleableException e) {
			e.printStackTrace();
		} catch (DatabaseException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public String getHistoryDate() {
		Date date = history.getDatetime();
		if (DateUtils.isSameDay(now, date)) {
			return new SimpleDateFormat("HH:mm:ss").format(date);
		} else {
			return new SimpleDateFormat("dd/MMM/y HH:mm").format(date);
		}
	}
	
	public String getHistoryAction() {
		return history.getAction().getLocalizedName(localizedMessages);
	}
	
	public String getObjectDescription() {
		return history.getAction().getLocalizedName(localizedMessages);
	}
	
	public boolean isModerationRequired() {
		return info.getHistory() != null &&
			info.getHistory().size() > 0 &&
			info.getHistory().get(info.getHistory().size()-1).getAction() == ModerationAction.REQUIRE_PUBLISH;
	}
	
	void onSelectedFromAcceptPublish() {
		action = ModerationAction.PUBLISH;
	}
	
	void onSelectedFromRejectPublish() {
		action = ModerationAction.REJECT_PUBLISH;
	}
	
	void onSelectedFromComment() {
		action = ModerationAction.COMMENT;
	}
	
	void onSelectedFromRequirePublish() {
		action = ModerationAction.REQUIRE_PUBLISH;
	}
	
	void onSelectedFromCancelPublish() {
		action = ModerationAction.CANCEL_REQUIREMENT;
	}
	
	Object onSuccessFromModerationForm(Long resourceId) {
		try {
			loadedModerableObject = resourceManager.get(resourceId, ResourceVersion.NEXT);
			loadObject();
			String fullMessage = (message == null || message.trim().isEmpty()) ? "" : message;
			fullMessage += (attachedMessage == null || attachedMessage.trim().isEmpty()) ? "" : " " + attachedMessage;
			if (fullMessage.isEmpty()) {
				fullMessage = null;
			}
			if (resource != null) {
				resource = reload(resource);
				switch (action) {
					case PUBLISH:
						responseMessage = messages.get("publish");
						accessControlManager.check(CoreAction.MODERATE_RESOURCE.toAction(), resource,action);
						break;
					case REJECT_PUBLISH:
						responseMessage = messages.get("reject-publish");
						accessControlManager.check(CoreAction.MODERATE_RESOURCE.toAction(), resource,action);
						break;
					case COMMENT:
						responseMessage = messages.get("comment");
						accessControlManager.check(CoreAction.MODERATE_RESOURCE.toAction(), resource,action);
						break;
					case REQUIRE_PUBLISH:
						responseMessage = messages.get("require-publish");
						accessControlManager.check(CoreAction.PUBLISH_RESOURCE_MODERATED.toAction(), resource,action);					
						break;
					case CANCEL_REQUIREMENT:
						responseMessage = messages.get("cancel-publish");
						accessControlManager.check(CoreAction.PUBLISH_RESOURCE_MODERATED.toAction(), resource,action);					
						break;
				}
				manager.doAction(action, resource, fullMessage);
			} else {
				switch (action) {
					case PUBLISH:
						responseMessage = messages.get("publish");
						accessControlManager.check(CoreAction.MODERATE_MODERABLE.toAction(), moderable.getParentResource(),action,moderable.getId(),moderable.getEntityClass().getCanonicalName());
						break;
					case REJECT_PUBLISH:
						responseMessage = messages.get("reject-publish");
						accessControlManager.check(CoreAction.MODERATE_MODERABLE.toAction(), moderable.getParentResource(),action,moderable.getId(),moderable.getEntityClass().getCanonicalName());
						break;
					case COMMENT:
						responseMessage = messages.get("comment");
						accessControlManager.check(CoreAction.MODERATE_MODERABLE.toAction(), moderable.getParentResource(),action,moderable.getId(),moderable.getEntityClass().getCanonicalName());
						break;
					case REQUIRE_PUBLISH:
						responseMessage = messages.get("require-publish");
						accessControlManager.check(CoreAction.PUBLISH_MODERABLE_MODERATED.toAction(), 
								moderable.getParentResource(),
								action,moderable.getId(),
								moderable.getEntityClass().getCanonicalName());					
						break;
					case CANCEL_REQUIREMENT:
						responseMessage = messages.get("cancel-publish");
						accessControlManager.check(CoreAction.PUBLISH_MODERABLE_MODERATED.toAction(), moderable.getParentResource(),action,moderable.getId(),moderable.getEntityClass().getCanonicalName());					
						break;
				}
				manager.doAction(action, moderable, fullMessage);
			}
		} catch (Exception e) {
			e.printStackTrace();
			responseMessage = e.getLocalizedMessage();
		}
		if (setupRender()) {
			return moderationFormBlock;
		}
		return null;
	}

}
