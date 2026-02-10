package cl.k12.docrequest.components;

import java.text.Format;

import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;

import cl.k12.core.model.UserSessionState;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.util.FormatUtils;
import cl.k12.docrequest.components.base.AbstractDocRequestMessages;
import cl.k12.docrequest.model.RequestState;
import cl.k12.docrequest.model.entities.DocRequest;
import cl.k12.docrequest.pages.ReviewDocRequest;
import cl.k12.docrequest.services.DocRequestManager;

@Import(library="${docrequest.js}/DocRequest.js")
public class ReviewAction extends AbstractDocRequestMessages {

	private final String DOCREQUESTDETAIL = "DocRequestDetail";

	@Property
	@Parameter(required = true, allowNull = false, principal = true)
	private DocRequest docRequest;

	@Inject
	private DocRequestManager docRequestManager;

	@Inject
	private UserSessionState userSessionState;
	
	@Inject
	private Request request;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private Messages messages;

	@InjectComponent
	private Zone docRequestDetailsZone;

	private RequestState nextState;

	/**
	 * Revisa que el DocRequest sobre el cual se está trabajando efectivamente exista. Si no existe, entonces se envía
	 * un mensaje de error al usuario, pues no se puede completar el submit del formulario.
	 * 
	 * @param docRequest
	 * @return
	 */
	@Log
	Object onPrepareForSubmit(DocRequest docRequest) {
		if (docRequest == null) {
			return new RenderDecorator().error(messages.get("no-docRequest-found"));
		}
		this.docRequest = docRequest;
		return null;
	}

	void onSelectedFromPending() {
		nextState = RequestState.PENDING;
	}

	void onSelectedFromProcessing() {
		nextState = RequestState.PROCESSING;
	}

	void onSelectedFromResolved() {
		nextState = RequestState.RESOLVED;
	}

	void onSelectedFromRejected() {
		nextState = RequestState.REJECTED;
	}

	@CommitAfter
	@Log
	Object onSubmit() {
		RenderDecorator dr = new RenderDecorator(docRequestDetailsZone.getBody());
		boolean userHasAccess = docRequestManager.canUserProcessRequests(userSessionState.getCurrentUser(),
				siteLoader.getThisSite());

		if (userHasAccess) {

			docRequest.setRequestState(nextState);

			docRequestManager.saveDocRequest(docRequest, userSessionState.getCurrentUser());

			dr.success(messages.get("state-change-success"));
		}
		else {
			dr.error(messages.format("user-cant-process-docRequest", userSessionState.getCurrentUser().getDisplayName()));
		}
		
		if(request.isXHR()) {
			return dr;
		}
		else {
			return ReviewDocRequest.class;
		}
	}

	public Format getDateFormat() {
		return FormatUtils.getShortDateFormat();
	}

	public String getDocTypeName() {
		return docRequest.getDocRequestType().getName();
	}

	public String getRequestState() {
		return messages.get(docRequest.getRequestState().name());
	}

	public String getDocRequestDetailId() {
		return DOCREQUESTDETAIL + "-" + docRequest.getId();
	}

	public boolean isDocRequestPending() {
		return RequestState.PENDING == docRequest.getRequestState();
	}

	public boolean isDocRequestProcessing() {
		return RequestState.PROCESSING == docRequest.getRequestState();
	}

	public boolean isDocRequestResolved() {
		return RequestState.RESOLVED == docRequest.getRequestState();
	}

	public boolean isDocRequestRejected() {
		return RequestState.REJECTED == docRequest.getRequestState();
	}
}
