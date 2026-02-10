package cl.k12.docrequest.components;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Select;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.grid.GridDataSource;
import org.apache.tapestry5.grid.SortConstraint;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.ValueEncoderSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.components.PaginatedLoop;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.User;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.SiteLoader;
import cl.k12.docrequest.components.base.AbstractDocRequestMessages;
import cl.k12.docrequest.model.RequestState;
import cl.k12.docrequest.model.entities.DocRequest;
import cl.k12.docrequest.model.entities.DocRequestType;
import cl.k12.docrequest.pages.CreateDocRequest;
import cl.k12.docrequest.services.DocRequestManager;

@Import(library="${docrequest.js}/DocRequest.js")
public class DocRequestHistory extends AbstractDocRequestMessages {

	private static final String DOC_REQUEST_LIST_ZONE_CLIENT_ID = "docRequestListZone";

	private static final String REQUESTED_DOCUMENTS_TABLE_CLIENT_ID = "requestedDocumentsTable";

	private static final String DOC_REQUEST_DETAILS_CLIENTID_PREFIX = "DocRequestDetails_";

	@Inject
	private UserSessionState userSessionState;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private DocRequestManager docRequestManager;
	
	@Inject
	private ValueEncoderSource encoderSource;

	@SuppressWarnings("unused")
	@Property
	private DocRequest loopingDocRequest;

	@InjectComponent
	private Zone docRequestListZone;

	@InjectComponent
	private PaginatedLoop requestedDocumentsList;

	@Inject
	private Request request;

	@Inject
	private Messages messages;

	@Persist
	@Property
	private RequestState requestState;

//	@Property
//	@Persist
	private DocRequestType docRequestType;

//	@Property
	@Persist
	private Long docRequestTypeId;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@InjectComponent
	private Select docRequestTypeSelect;

	@InjectComponent
	private Select requestStateSelect;

	private GridDataSource requestedDocumentSource;

	void afterRender() {
		javaScriptSupport.addScript("$('%s').delegators('click', {	\"tbody\": K12.DocRequest.selectDocRequestRow });",
				DOC_REQUEST_LIST_ZONE_CLIENT_ID);
		javaScriptSupport.addScript("$('%s').observe('change', K12.DocRequest.filterDocRequestRows); "
				+ "$('%s').observe('change', K12.DocRequest.filterDocRequestRows);",
				docRequestTypeSelect.getClientId(), requestStateSelect.getClientId());
	}

	Object onSubmit() throws IOException {
		requestedDocumentsList.reset();
		return docRequestListZone.getBody();
	}

	@Log
	@CommitAfter
	Object onCancelDocRequest(DocRequest docRequest) {
		User currentUser = userSessionState.getCurrentUser();
		RenderDecorator dr = new RenderDecorator();
		boolean canCancel = true;

		// Si el usuario actual es dueño del DocRequest
		if (!currentUser.equals(docRequest.getOwner())) {
			canCancel = false;
		}

		// Si aún es posible cancelar el DocRequest (no está siendo atendido)
		if (docRequest.getRequestState() != RequestState.PENDING) {
			canCancel = false;
		}

		if (canCancel) {
			docRequestManager.deleteDocRequest(docRequest);
			dr.success(messages.get("cancel-docRequest-success")).addScript("$('%s').remove();", generateDocRequestClientId(docRequest));
		} else {
			dr.error(messages.get("cancel-docRequest-failure"));
		}

		if (request.isXHR()) {
			return dr;
		} else {
			return CreateDocRequest.class;
		}
	}

	Object onRefresh() {
		if (request.isXHR()) {
			return docRequestListZone.getBody();
		}
		else {
			return CreateDocRequest.class;
		}
	}

	public String generateDocRequestClientId(DocRequest docRequest) {
		return DOC_REQUEST_DETAILS_CLIENTID_PREFIX + docRequest.getId();
	}

	public String getRequestedDocumentsTableClientId() {
		return REQUESTED_DOCUMENTS_TABLE_CLIENT_ID;
	}

	public String getDocRequestListZoneClientId() {
		return DOC_REQUEST_LIST_ZONE_CLIENT_ID;
	}

	public List<DocRequestType> getDocRequestTypeSelectModel() {
		return docRequestManager.getUsedAndAvailableDocRequestTypes(siteLoader.getThisSite(), userSessionState
				.getCurrentUser());
	}

	public GridDataSource getRequestedDocumentSource() {
		if (requestedDocumentSource == null) {
			requestedDocumentSource = new GridDataSource() {

				private List<DocRequest> docRequests = new ArrayList<DocRequest>();

				private int startIndex = 0;

				@Override
				public void prepare(int startIndex, int endIndex, List<SortConstraint> sortConstraints) {
					this.startIndex = startIndex;
					docRequests = docRequestManager.getRequestedDocuments(userSessionState.getCurrentUser(), siteLoader
							.getThisSite(), getDocRequestType(), requestState, startIndex, endIndex);
				}

				@Override
				public Object getRowValue(int index) {
					return docRequests.get(index - startIndex);
				}

				@SuppressWarnings("unchecked")
				@Override
				public Class getRowType() {
					return DocRequest.class;
				}

				@Override
				public int getAvailableRows() {
					return docRequestManager.countRequestedDocuments(userSessionState.getCurrentUser(), siteLoader
							.getThisSite(), getDocRequestType(), requestState);
				}
			};
		}
		return requestedDocumentSource;
	}
	
	/**
	 * @return the docRequestType
	 */
	public DocRequestType getDocRequestType() {
		if(docRequestType == null && docRequestTypeId != null && docRequestTypeId > 0) {
			docRequestType = encoderSource.getValueEncoder(DocRequestType.class).toValue(docRequestTypeId.toString());
		}
		return docRequestType;
	}

	/**
	 * @param docRequestType the docRequestType to set
	 */
	public void setDocRequestType(DocRequestType docRequestType) {
		this.docRequestType = docRequestType;
		this.docRequestTypeId = docRequestType != null ? docRequestType.getId() : 0; 
	}

}
