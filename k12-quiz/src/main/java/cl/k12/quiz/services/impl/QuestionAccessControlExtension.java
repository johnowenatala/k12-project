/**
 * $Id: QuestionAccessControlExtension.java 2546 2010-12-07 12:17:33Z john $
 */
package cl.k12.quiz.services.impl;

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
import cl.k12.core.model.entities.User;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.impl.Messages;
import cl.k12.core.util.SafeCast;
import cl.k12.quiz.model.entities.Question;

/**
 * @author john
 *
 */
public class QuestionAccessControlExtension extends AbstractExtension implements AccessControlExtension {

	public static enum QuestionAction {
		VIEW_QUESTION_FOR_EDIT(AccessLevel.NONE),
		EDIT_QUESTION(AccessLevel.NONE),
		;
		
		private Action action;
		
		private QuestionAction(AccessLevel accessLevel){
			this.action = new Action(this.name(), accessLevel);
		}
		
		public static QuestionAction valueOf(Action action) {
			String name = action.getName();
			return valueOf(name);
		}
		
		public Action toAction(){
			return action;
		}
	}
	
	public static final String name = "QuestionAccessControl";
	public static final short version = (short)1;
	public static final ExtensionHeader header = new ExtensionHeader(name, version, ExtensionType.AccessControlExtension);
	

	/**
	 * @param localizedMessages
	 * @param serviceResources
	 */
	public QuestionAccessControlExtension(LocalizedMessages localizedMessages, ServiceResources serviceResources) {
		super(localizedMessages, serviceResources);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.extensions.AccessControlExtension#actions()
	 */
	@Override
	public List<Action> actions() {
		QuestionAction[] questionActions = QuestionAction.values();
		List<Action> actions = new ArrayList<Action>(questionActions.length);
		for (QuestionAction questionAction : questionActions) {
			actions.add(questionAction.toAction());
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

		Question question = null;
		
		try {
			if(params.length == 1 && SafeCast.is(params[0], Question.class)) {
				question = SafeCast.cast(params[0]);
			}
			else {
				throw new ActionCheckFailureException(action, messages.format("wrong-arguments", action.getLocalizedName(localizedMessages)));
			}
		} catch (ClassCastException e) {
			throw new ActionCheckFailureException(action, messages.format("wrong-arguments", action.getLocalizedName(localizedMessages)), e);
		} catch (NullPointerException e) {
			throw new ActionCheckFailureException(action, messages.format("missing-arguments", action.getLocalizedName(localizedMessages)), e);
			
		}

		
		QuestionAction questionAction = QuestionAction.valueOf(action);
		switch (questionAction) {
		case VIEW_QUESTION_FOR_EDIT:
			//TODO: cuando haya banco de preguntas, podria querer ver preguntas de otros autores.
			if (question.getId() != 0 && !user.equals(question.getAuthor()) ) {
				throw new ActionCheckFailureException(action, messages.get("only-author-can-edit"));
			}	
			break;
		case EDIT_QUESTION:
			//si el id es 0, entonces se esta creando. Filo el autor
			if (question.getId() != 0 && !user.equals(question.getAuthor()) ) {
				throw new ActionCheckFailureException(action, messages.get("only-author-can-edit"));
			}
			if (question.isClosed()) {
				throw new ActionCheckFailureException(action, messages.get("question-closed"));
			}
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
	
//	private void canReviewRequests(User user, Action action, Site site) throws ActionCheckFailureException {
//		if(!docRequestManager.canUserProcessRequests(user, site)) {
//			Messages messages = localizedMessages.forClass(getClass());
//			throw new ActionCheckFailureException(action, messages.get("cant-review-requests"));
//		}
//	}
//	
//	private void canCreateRequests(User user, Action action, Site site) throws ActionCheckFailureException{
//		if(!docRequestManager.canUserCreateRequests(user, site)) {
//			Messages messages = localizedMessages.forClass(getClass());
//			throw new ActionCheckFailureException(action, messages.get("cant-create-requests"));
//		}
//	}

}
