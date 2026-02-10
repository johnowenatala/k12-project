package cl.k12.core.components;

import org.apache.tapestry5.ComponentEventCallback;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.components.MultipleToggle.MultipleToggleResponse;
import cl.k12.core.exceptions.CommentsException;
import cl.k12.core.model.Commentable;
import cl.k12.core.model.CommentsState;
import cl.k12.core.model.entities.CommentsContainer;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.CommentsService;
import cl.k12.core.services.DAOFactory;

public class CommentsSettings {

	@Inject
	@Property(write=false)
	private Messages messages;
	
	@Inject
	private CommentsService service;
	
	@Inject
	private DAOFactory factory;
	
	@Inject
	private ComponentResources resources;
	
	@Property
	@Parameter(required=true, allowNull=false)
	private Commentable _for;

	@Property(write=false)
	private CommentsContainer comments;

	boolean setupRender() {
		try {
			comments = service.getOrCreateCommentsFor(_for);
			return true;
		} catch (CommentsException e) {
			// simplemente no mostraremos settings de comentarios…
			return false;
		}
	}

	MultipleToggleResponse onValueToggled(long commentableId, CommentsState newState) {
		resources.triggerEvent("loadCommentable", new Long[]{commentableId}, new ComponentEventCallback<Commentable>() {

			@Override
			public boolean handleResult(Commentable result) {
				comments = service.getCommentsFor(result);
				return true;
			}
			
		});
		
		comments.setState(newState);
		RenderDecorator rd = null;
		try {
			factory.commit();
		} catch (Exception e) {
			factory.rollback();
			rd = new RenderDecorator().error(messages.get("errorOcurred"));
			newState = null;
		}
		return new MultipleToggleResponse(rd, newState);
	}
}
