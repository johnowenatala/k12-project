package cl.k12.docrequest.components;

import java.util.ArrayList;
import java.util.List;

import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Select;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.grid.GridDataSource;
import org.apache.tapestry5.grid.SortConstraint;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.ValueEncoderSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.components.PaginatedLoop;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.util.SafeCast;
import cl.k12.docrequest.components.base.AbstractDocRequestMessages;
import cl.k12.docrequest.model.RequestState;
import cl.k12.docrequest.model.entities.DocRequest;
import cl.k12.docrequest.model.entities.DocRequestType;
import cl.k12.docrequest.pages.ReviewDocRequest;
import cl.k12.docrequest.services.DocRequestManager;

@Import(library="${docrequest.js}/DocRequest.js")
public class DocRequestDecision extends AbstractDocRequestMessages {

	private static final String DOC_REQUEST_DETAILS_CLIENTID_PREFIX = "DocRequestDetails_";

	private static final String DOC_REQUEST_LIST_ZONE_CLIENT_ID = "docRequestListZone";

	private static final String REQUESTED_DOCUMENTS_TABLE_CLIENT_ID = "requestedDocumentsTable";

	@InjectComponent
	private Select docRequestTypeSelect;

	@InjectComponent
	private Select requestStateSelect;

	@InjectComponent
	private Zone docRequestListZone;

	@InjectComponent
	private PaginatedLoop requestedDocumentsList;

	@SuppressWarnings("unused")
	@Property
	private DocRequest loopingDocRequest;

//	@Property
//	@Persist
	private DocRequestType docRequestType;

//	@Property
	@Persist
	private Long docRequestTypeId;

	@Property
	@Persist
	private RequestState requestState;

	@Property
	@Persist
	private Long userId;

	@Inject
	private DocRequestManager docRequestManager;

	@Inject
	private SiteLoader siteLoader;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	private GridDataSource requestedDocumentSource;

	@Inject
	private Request request;
	
	@Inject
	private ValueEncoderSource encoderSource;

	boolean setupRender() {
		Site site = siteLoader.getThisSite();
		return SafeCast.is(site, Supporter.class);
	}

	void afterRender() {
		javaScriptSupport.addScript("$('%s').delegators('click', {	\"tbody\": K12.DocRequest.selectDocRequestRow });",
				DOC_REQUEST_LIST_ZONE_CLIENT_ID);
		javaScriptSupport.addScript("$('%s').observe('change', K12.DocRequest.filterDocRequestRows); ",
				docRequestTypeSelect.getClientId());
		javaScriptSupport.addScript("$('%s').observe('change', K12.DocRequest.filterDocRequestRows); ", requestStateSelect
				.getClientId());
	}

	List<User> onProvideCompletions(String partialUserText) {
		return docRequestManager.getUsersRequestingDocs(SafeCast.cast(siteLoader.getThisSite(),Supporter.class), partialUserText);
	}

	Object onSubmitFromFilterDocRequests() {
		requestedDocumentsList.reset();
		return docRequestListZone.getBody();
	}

	Object onRefresh() {
		if (request.isXHR()) {
			return docRequestListZone.getBody();
		}
		else {
			return ReviewDocRequest.class;
		}
	}

	public List<DocRequestType> getDocRequestTypeSelectModel() {
		return docRequestManager.getUsedAndAvailableDocRequestTypes(SafeCast.cast(siteLoader.getThisSite(),Supporter.class));
	}

	public GridDataSource getRequestedDocumentSource() {
		if (requestedDocumentSource == null) {
			requestedDocumentSource = new GridDataSource() {

				private List<DocRequest> docRequests = new ArrayList<DocRequest>();

				private int startIndex = 0;

				@Override
				public void prepare(int startIndex, int endIndex, List<SortConstraint> sortConstraints) {
					this.startIndex = startIndex;
					docRequests = docRequestManager.getRequestedDocuments(SafeCast.cast(siteLoader.getThisSite(),Supporter.class),
							userId, getDocRequestType(), requestState, startIndex, endIndex);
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
					return docRequestManager.countRequestedDocuments(SafeCast.cast(siteLoader.getThisSite(),Supporter.class), userId,
							getDocRequestType(), requestState);
				}
			};
		}
		return requestedDocumentSource;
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
