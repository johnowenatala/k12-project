package cl.k12.document.pages;

import java.util.Map;

import org.apache.tapestry5.ajax.MultiZoneUpdate;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.RequestGlobals;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.slf4j.Logger;

import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.IllegalPageArgumentException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.RequestId;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.document.entities.Document;
import cl.k12.document.entities.VersionedDocumentData;

public class EditDocument {

	private enum ActionButton {
		PREVIEW, SAVE, PUBLISH
	}

	// TODO: eliminar esto cuando ya no sea necesario seguir probando el tema.
	private static String SCRIPT_FOR_DEBUG = "var tacpresent = $('tacpresent'); var form = $('editorForm'); "
		+ "if(form) {"
		+ "var tvalue = 'xx'; "
		+ "var tacHiddens = form.getInputs('hidden', 't:ac'); "
		+ "if($A(tacHiddens).size() > 0) { " // ver si llega el title del document, ver que material es a ver si es el material
		+ "tvalue = 'ok'; "
		+ "} else { "
		+ "tvalue = 'BAD'; "
		+ "} "
		+ "form.action += '?tapresentq=' + tvalue; "
		+ "if(tacpresent) { "
		+ "tacpresent.value = tvalue; "
		+ "}"
		+ "} ";
	
	private static String EDITOR_UPDATER_ID = "editorUpdater";

	@Inject
	private Configuration config;

	@Inject
	private ResourceManager resourceManager;

	@Inject
	private UserSessionState userSessionState;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Inject
	private AccessControlManager accessControlManager;

	@Inject
	private RequestGlobals requestGlobals;

	@Inject
	private Logger log;

	@Inject
	private RequestId rId;

	@Inject
	private Request request;

	@Inject
	private Messages messages;

	@InjectComponent
	private Zone editorUpdater;

	@InjectComponent
	private Zone editorArea;
	
	@Property(write = false)
	private Document document = null;

	@SuppressWarnings("unused")
	@Property(write = false)
	private VersionedDocumentData versionedDocumentData = null;

	/**
	 * Guarda el bloque de preview del documento, si es que hay que mostrar un
	 * preview
	 */
	@SuppressWarnings("unused")
	@Property(write=false)
	private Object documentPreview = null;

	private ActionButton activeButton = ActionButton.SAVE;

	@SuppressWarnings("unused")
	@Property
	private String dontPublishReason;

	@Property
	private String infoMessage;
	@Property
	private String warningMessage;
	@Property
	private String errorMessage;
	@Property
	private String successMessage;

	private void d(String s) {
		log.debug("[" + rId.getId() + "] " + s);
	}

	private void err(String s) {
		log.info("[" + rId.getId() + "] " + s);
	}

	private void d(String s, Object o) {
		d(s + " : " + (o == null ? "!null!" : o.getClass().getName() + "//" + o.toString()));
	}

	private void err(String s, Exception e) {
		err(s + " :" + e.getClass().getName() + "//" + e.getMessage());
	}

	Object onActivate() throws IllegalPageArgumentException {
		throw new IllegalPageArgumentException(messages.get("noDocument"));
	}

	Object onActivate(long documentId) {

		d("comenzando ACTIVATE(long) con documentId "
				+ documentId
				+ "en request: "
				+ requestGlobals.getHTTPServletRequest().getRequestURI()
				+ " || con query string: "
				+ requestGlobals.getHTTPServletRequest().getQueryString());
		try {
			document = (Document) resourceManager.get(documentId, ResourceVersion.NEXT);
			if (document != null) {
				try {
					accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), document);
					if (!accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), document)) {
						warningMessage = messages.get("noModeratedEditing");
					}
					versionedDocumentData = (VersionedDocumentData) document.getVersionedResourceData();
				} catch (ActionCheckFailureException e) {
					throw new AccessToResourceNotAllowedException(e.getMessage(), e);
				}
				return EventReturnConstants.BREAK;
			} else {
				err("NULL-RESOURCE : " + documentId);
			}
			String tac = requestGlobals.getHTTPServletRequest().getParameter("t:ac");
			boolean tformdata = requestGlobals.getHTTPServletRequest().getParameter("t:formdata") != null;
			String tacpresent = requestGlobals.getHTTPServletRequest().getParameter("tacpresent");
			String ua = requestGlobals.getHTTPServletRequest().getHeader("User-Agent");
			String user = userSessionState.getCurrentUser().getUsername() + "(" + userSessionState.getCurrentUser().getId() + ")";
			Map<String, String> params = requestGlobals.getHTTPServletRequest().getParameterMap();
			String paramsString = "";
			for (String key : params.keySet()) {
				paramsString += (key + ",");
			}
			String additionalInfo = String.format("tac=%s // tformdata=%b // tacpresent=%s // user=%s // %s // %s", tac, tformdata,
					tacpresent, user, paramsString, ua);
			err("VIEWCORE redirected // " + additionalInfo);
			return EventReturnConstants.CONTINUE;
		} catch (RuntimeException e) {
			err("RUNTIME-EXCEPTION", e);
			throw e;
		} catch (Exception e) {
			err("@long EXCEPTION", e);
			throw new RuntimeException(e);
		}
	}

	Long onPassivate() {
		d("PASSIVATE=" + document);
		if (document == null) {
			return null;
		}
		return document.getId();
	}
	
	void afterRender() {
		javaScriptSupport.addScript(SCRIPT_FOR_DEBUG);
	}

	boolean onSelectedFromPreview() {
		d("SEL-PREVIEW");
		activeButton = ActionButton.PREVIEW;
		return true;
	}

	boolean onSelectedFromSave() {
		d("SEL-SAVE");
		activeButton = ActionButton.SAVE;
		return true;
	}

	boolean onSelectedFromPublish() {
		d("SEL-PUBLISH");
		activeButton = ActionButton.PUBLISH;
		return true;
	}

	Object onSuccessFromEditorForm() {
		RenderDecorator dr = new RenderDecorator();
		try {
			switch (activeButton) {
			case SAVE:
				d("PRE-SAVE");
				resourceManager.save(document);
				d("POST-SAVE");
//				successMessage = messages.format("save-success", document.getName());
				dr.success(messages.format("save-success", document.getName()));
				break;
			case PUBLISH:
				d("PRE-SAVE-PUB");
				resourceManager.save(document);
				d("POST-SAVE-PUB");
				try {
					accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), document, rId.getId());
					d("PRE-PUB");
					resourceManager.publish(document);
					d("POST-PUB");
//					successMessage = messages.format("publish-success", document.getName());
					dr.success(messages.format("publish-success", document.getName()));
				} catch (ActionCheckFailureException e) {
					// resourceManager.changeModerationState(resource, new
					// ModerationInfoOld(resource,ModerationState.REQUIRED,null));
					// if
					// (userManager.isModerated(userManager.getCurrentUser())) {
					// infoMessage =
					// messages.format("publish-fail-moderate",resource.getName())
					// +
					// messages.format("moderate-request-success",resource.getName());
					err("NOT-PUB", e);
//					errorMessage = e.getLocalizedMessage() + messages.format("moderate-request-success", document.getName());
					dr.error(e.getLocalizedMessage() + messages.format("moderate-request-success", document.getName()));
				}
				break;
			case PREVIEW:
				ResourceExtension extension = config.getExtension(document.getType());
				ResponseType responseType;
				try {
					responseType = extension.getResponseType(ResourceExtensionAction.VIEW, document);
					if (responseType.equals(ResponseType.COMPONENT)) {
						documentPreview = extension.getResponse(ResourceExtensionAction.VIEW, document);
					}
				} catch (ResourceException e) {
				}
				break;
			default:
				err("DEFAULT-ACTIVE-BUTTON");
			}
		} catch (UnhandleableException e) {
			err("SUCC-FORM", e);
//			errorMessage = e.getLocalizedMessage();
			dr.error(e.getLocalizedMessage());
		} catch (DatabaseException e) {
			err("SUCC-FORM", e);
//			errorMessage = e.getLocalizedMessage();
			dr.error(e.getLocalizedMessage());
		} catch (RuntimeException e) {
			err("SUCC-FORM", e);
			throw e;
		} catch (Exception e) {
			err("SUCC-FORM", e);
		}
		if (request.isXHR()) {
			dr.setRenderingObject(new MultiZoneUpdate(EDITOR_UPDATER_ID, editorUpdater.getBody()));
			return dr;
		}
		return null;
	}

	Object onActionFromRestore() {
		RenderDecorator dr = new RenderDecorator(); 
		try {
			resourceManager.replaceEditVersionWith(document, ResourceVersion.CURRENT);
			document = (Document) resourceManager.get(document.getId(), ResourceVersion.NEXT);
			versionedDocumentData = (VersionedDocumentData) document.getVersionedResourceData();
			
//			successMessage = "Se ha eliminado el borrador, se volió a la última versión publicada.";
			dr.setRenderingObject(editorArea.getBody());
			return dr.success("Se ha eliminado el borrador, se volió a la última versión publicada.");
		} catch (Exception e) {
//			errorMessage = "No se pudo borrar el borrador.";
			dr.setRenderingObject(editorArea.getBody());
			return dr.error("No se pudo borrar el borrador.");
		}
	}

	void onAddDebuggingScript() {
		javaScriptSupport.addScript(getDebuggingScript());
	}
	
	private String getDebuggingScript() {
		return request.isXHR() ? SCRIPT_FOR_DEBUG : "";
	}

	public String getInputhidden() {
		return "<input type=\"hidden\" name=\"tacpresent\" value=\"x\" id=\"tacpresent\" />";
	}

	public String getDocumentName() {
		return document == null ? "" : document.getName();
	}

	public boolean getHasPreview() {
		if (document == null) {
			return false;
		}
		ResourceExtension extension = config.getExtension(document.getType());
		try {
			return ResponseType.COMPONENT.equals(extension.getResponseType(ResourceExtensionAction.VIEW, document));
		} catch (ResourceException e) {
			e.printStackTrace();
			return false;
		}
	}

	public boolean getHasVersioning() {
		return document.isVersioned();
	}

	public boolean getCanPublish() {
		return accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), document);
	}

	public String getEditorUpdaterId() {
		return EDITOR_UPDATER_ID;
	}
}
