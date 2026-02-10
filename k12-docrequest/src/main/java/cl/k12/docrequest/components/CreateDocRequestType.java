/**
 * $Id: CreateDocRequestType.java 2547 2010-12-07 14:10:07Z john $
 */
package cl.k12.docrequest.components;

import java.util.List;

import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;
import org.hibernate.HibernateException;

import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.util.SafeCast;
import cl.k12.docrequest.components.base.AbstractDocRequestMessages;
import cl.k12.docrequest.model.entities.DocRequestType;
import cl.k12.docrequest.pages.ReviewDocRequest;
import cl.k12.docrequest.services.DocRequestManager;

/**
 * @author reacuna
 */
public class CreateDocRequestType extends AbstractDocRequestMessages {

	@Inject
	private Messages messages;

	@Inject
	private DocRequestManager docRequestManager;

	@Inject
	private Request request;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private UserSessionState userSessionState;

	@Property
	private String name;

	@Property
	private DocRequestType docRequestType;

	@InjectComponent
	private Zone docRequestTypesZone;

	/**
	 * Esto revisa si es un Supporter o no. Si no es, entonces no se renderea
	 * este componente.
	 */
	boolean setupRender() {
		Site site = siteLoader.getThisSite();
		return SafeCast.is(site, Supporter.class);
	}

	@CommitAfter
	Object onSuccessFrom() {
		RenderDecorator dr = new RenderDecorator();
		Site thisSite = siteLoader.getThisSite();
		Supporter thisSiteAsSupporter = SafeCast.cast(thisSite);
		boolean userHasAccess = docRequestManager.canUserProcessRequests(userSessionState.getCurrentUser(), thisSite);
		if (userHasAccess) {
			try {

				boolean docRequestTypeExists = docRequestManager.isDocRequestTypeCreated(name, thisSiteAsSupporter);

				if (!docRequestTypeExists) {

					DocRequestType docRequestTypeCreated = docRequestManager.createDocRequestType(name,
							thisSiteAsSupporter);

					dr.success(messages.format("docRequestType-created", docRequestTypeCreated.getName()));
				} else {
					dr.warn(messages.format("docRequestType-alreadyExists", name));
				}

			} catch (HibernateException e) {
				dr.error(messages.format("docRequestType-created-error", name));
			}
		} else {
			dr.error(messages.format("user-cant-process-docRequest", userSessionState.getCurrentUser().getDisplayName()));
		}
		if (request.isXHR()) {
			dr.setRenderingObject(docRequestTypesZone.getBody());
			return dr;
		} else {
			return ReviewDocRequest.class;
		}

	}

	@CommitAfter
	Object onActivateDocRequestType(DocRequestType docRequestType) {
		RenderDecorator dr = new RenderDecorator();
		Site site = siteLoader.getThisSite();
		boolean userHasAccess = docRequestManager.canUserProcessRequests(userSessionState.getCurrentUser(), site);
		if (userHasAccess) {
			docRequestManager.activateDocRequestType(docRequestType);
			dr.success(messages.format("docRequestType-activated", docRequestType.getName()));
		} else {
			dr.error(messages.format("user-cant-process-docRequest", userSessionState.getCurrentUser().getDisplayName()));
		}

		if (request.isXHR()) {
			dr.setRenderingObject(docRequestTypesZone.getBody());
			return dr;
		} else {
			return ReviewDocRequest.class;
		}
	}

	@CommitAfter
	Object onDeactivateDocRequestType(DocRequestType docRequestType) {
		RenderDecorator dr = new RenderDecorator();
		Site site = siteLoader.getThisSite();
		boolean userHasAccess = docRequestManager.canUserProcessRequests(userSessionState.getCurrentUser(), site);
		if (userHasAccess) {
			docRequestManager.deactivateDocRequestType(docRequestType);
			dr.success(messages.format("docRequestType-deactivated", docRequestType.getName()));
		} else {
			dr.error(messages.format("user-cant-process-docRequest", userSessionState.getCurrentUser().getDisplayName()));
		}

		if (request.isXHR()) {
			dr.setRenderingObject(docRequestTypesZone.getBody());
			return dr;
		} else {
			return ReviewDocRequest.class;
		}

	}

	public List<DocRequestType> getActiveDocRequestTypes() {
		return docRequestManager.getAvailableDocRequestTypes(SafeCast.cast(siteLoader.getThisSite(), Supporter.class));
	}

	public List<DocRequestType> getDeactivatedDocRequestTypes() {
		return docRequestManager
				.getDeactivatedDocRequestTypes(SafeCast.cast(siteLoader.getThisSite(), Supporter.class));
	}

	public String getDeactivateTitle() {
		return messages.format("deactivate-docRequestType", docRequestType.getName());
	}

	public String getActivateTitle() {
		return messages.format("activate-docRequestType", docRequestType.getName());
	}
}
