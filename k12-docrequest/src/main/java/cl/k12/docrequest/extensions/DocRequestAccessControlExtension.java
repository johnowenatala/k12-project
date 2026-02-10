/**
 * $Id: DocRequestAccessControlExtension.java 1956 2010-04-13 03:58:05Z reacuna $
 */
package cl.k12.docrequest.extensions;

import java.util.ArrayList;
import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.extensions.AbstractExtension;
import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.model.AccessLevel;
import cl.k12.core.model.Action;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.impl.Messages;
import cl.k12.core.util.SafeCast;
import cl.k12.docrequest.services.DocRequestManager;

/**
 * 
 */
public class DocRequestAccessControlExtension extends AbstractExtension implements AccessControlExtension {
	
	public enum DocRequestAction {
		CREATE_DOC_REQUEST(AccessLevel.NONE),
		REVIEW_DOC_REQUEST(AccessLevel.NONE),
		;
		
		private Action action;
		
		private DocRequestAction(AccessLevel accessLevel){
			this.action = new Action(this.name(), accessLevel);
		}
		
		public static DocRequestAction valueOf(Action action) {
			String name = action.getName();
			return valueOf(name);
		}
		
		public Action toAction(){
			return action;
		}
	}
	
	public static final String name = "DocRequestAccessControl";
	public static final short version = (short)1;
	public static final ExtensionHeader header = new ExtensionHeader(name, version, ExtensionType.AccessControlExtension);
	
	private DocRequestManager docRequestManager;

	/**
	 * @param localizedMessages
	 * @param serviceResources
	 */
	public DocRequestAccessControlExtension(LocalizedMessages localizedMessages, ServiceResources serviceResources, DocRequestManager docRequestManager) {
		super(localizedMessages, serviceResources);
		this.docRequestManager = docRequestManager;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.AccessControlExtension#actions()
	 */
	@Override
	public List<Action> actions() {
		DocRequestAction[] docRequestActions = DocRequestAction.values();
		List<Action> actions = new ArrayList<Action>(docRequestActions.length);
		for (DocRequestAction docRequestAction : docRequestActions) {
			actions.add(docRequestAction.toAction());
		}
		return actions;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.AccessControlExtension#check(cl.k12.core.model.entities.User, cl.k12.core.model.Action, cl.k12.core.model.entities.Resource, java.lang.Object[])
	 */
	@Override
	public boolean check(User user, Action action, Resource resource, Object... params)
			throws ActionCheckFailureException {
		Messages messages = localizedMessages.forClass(getClass());

		Site site = null;
		
		try {
			if(params.length == 1 && SafeCast.is(params[0], Site.class)) {
				 site = SafeCast.cast(params[0]);
			}
			else {
				throw new ActionCheckFailureException(action, messages.format("wrong-arguments", action.getLocalizedName(localizedMessages)));
			}
		} catch (ClassCastException e) {
			throw new ActionCheckFailureException(action, messages.format("wrong-arguments", action.getLocalizedName(localizedMessages)), e);
		} catch (NullPointerException e) {
			throw new ActionCheckFailureException(action, messages.format("missing-arguments", action.getLocalizedName(localizedMessages)), e);
			
		}

		DocRequestAction docRequestAction = DocRequestAction.valueOf(action);
		switch (docRequestAction) {
		case REVIEW_DOC_REQUEST:
			canReviewRequests(user, action, site);
			break;
		case CREATE_DOC_REQUEST:
			canCreateRequests(user, action, site);
			break;
		default:
			return false;
		}

		return true;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.Extension#getHeader()
	 */
	@Override
	public ExtensionHeader getHeader() {
		return header;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.Extension#name()
	 */
	@Override
	public String name() {
		return name;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.Extension#version()
	 */
	@Override
	public short version() {
		return version;
	}
	
	private void canReviewRequests(User user, Action action, Site site) throws ActionCheckFailureException {
		if(!docRequestManager.canUserProcessRequests(user, site)) {
			Messages messages = localizedMessages.forClass(getClass());
			throw new ActionCheckFailureException(action, messages.get("cant-review-requests"));
		}
	}
	
	private void canCreateRequests(User user, Action action, Site site) throws ActionCheckFailureException{
		if(!docRequestManager.canUserCreateRequests(user, site)) {
			Messages messages = localizedMessages.forClass(getClass());
			throw new ActionCheckFailureException(action, messages.get("cant-create-requests"));
		}
	}

}
