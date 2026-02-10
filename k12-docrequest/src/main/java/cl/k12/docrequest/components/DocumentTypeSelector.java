package cl.k12.docrequest.components;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.hibernate.HibernateException;
import org.slf4j.Logger;

import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.User;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.docrequest.components.base.AbstractDocRequestMessages;
import cl.k12.docrequest.model.SelectableDocumentType;
import cl.k12.docrequest.model.entities.DocRequestType;
import cl.k12.docrequest.pages.CreateDocRequest;
import cl.k12.docrequest.services.DocRequestManager;

@Import(library="${docrequest.js}/DocRequest.js")
public class DocumentTypeSelector extends AbstractDocRequestMessages {

	private static final String DOC_REQUEST_SELECTABLE_DOCUMENTS_ID = "availableDocRequestTypes";

	@Inject
	private ComponentResources componentResources;

	@Inject
	private DocRequestManager docRequestManager;

	@Inject
	private Logger logger;

	@Inject
	private Messages messages;

	@Inject
	private Request request;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private UserSessionState userSessionState;

	@Inject
	private UserManager userManager;
	
	@Inject
	private Block docRequestTypesAvailable;
	
	@Inject
	private Block noDocRequestTypesAvailable;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@SuppressWarnings("unused")
	@Property
	private SelectableDocumentType currentSelectableDocumentType;

	@Property(write = false)
	private List<SelectableDocumentType> selectableDocumentTypes;

	@InjectComponent
	private Form createDocRequest;

	void afterRender() {
		javaScriptSupport.addScript(
				"$('%s').delegators('click', {	\"input[type=checkbox]\": K12.DocRequest.toggleComment });",
				getDocRequestSelectableDocumentsId());
	}

	void cleanupRender() {
		createDocRequest.clearErrors();
	}

	@Log
	void onPrepare() {
		List<DocRequestType> availableDocRequestTypes = docRequestManager.getAvailableDocRequestTypes(siteLoader
				.getThisSite());

		selectableDocumentTypes = new ArrayList<SelectableDocumentType>(availableDocRequestTypes.size());
		SelectableDocumentType aux;
		for (DocRequestType documentType : availableDocRequestTypes) {
			aux = new SelectableDocumentType(documentType);
			selectableDocumentTypes.add(aux);
		}
	}

	@Log
	void onValidateForm() {
		for (SelectableDocumentType selectableDocumentType : selectableDocumentTypes) {
			if (selectableDocumentType.isChecked()) {
				return;
			}
		}
		createDocRequest.recordError(messages.get("createDocRequest-at-least-one-request"));
	}

	@Log
	@CommitAfter
	Object onSuccess() {
		RenderDecorator dr = new RenderDecorator();
		User currentUser = userSessionState.getCurrentUser();
		if (userManager.isDependantWorker(currentUser)) {
			try {
				Date now = new Date();
				for (SelectableDocumentType selectableDocumentType : selectableDocumentTypes) {
					if (selectableDocumentType.isChecked()) {
						docRequestManager.createDocRequest(selectableDocumentType, now, currentUser);

					}
				}
				dr.success(messages.get("creating-docRequest-success"));
			} catch (HibernateException e) {
				dr.error(messages.get("creating-docRequest-error"));
				logger.warn(e.getMessage(), e);
			}
		}
		else {
			dr.error(messages.get("user-not-dependant"));
		}
		return dr;
	}

	@Log
	Object onSubmit() {
		if (request.isXHR()) {
			componentResources.triggerEvent("refresh", null, null);
			return true;
		} else {
			return CreateDocRequest.class;
		}
	}

	public ValueEncoder<SelectableDocumentType> getSelectableDocumentTypeEncoder() {
		return new ValueEncoder<SelectableDocumentType>() {
	
			@Override
			public String toClient(SelectableDocumentType value) {
				return String.valueOf(value.getDocumentTypeId());
			}
	
			@Override
			public SelectableDocumentType toValue(String clientValue) {
				long id = Long.parseLong(clientValue);
	
				for (SelectableDocumentType possibleDocumentType : selectableDocumentTypes) {
					if (possibleDocumentType.getDocumentTypeId() == id) {
						return possibleDocumentType;
					}
				}
				return SelectableDocumentType.DUMMY;
			}
		};
	}

	public String getDocRequestSelectableDocumentsId() {
		return DOC_REQUEST_SELECTABLE_DOCUMENTS_ID;
	}
	
	public Object getAvailableDocRequestTypesBlock() {
		if(docRequestManager.getAvailableDocRequestTypes(siteLoader.getThisSite()).size() > 0) {
			return this.docRequestTypesAvailable;
		} else {
			return this.noDocRequestTypesAvailable;
		}
	}
}