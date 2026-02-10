package cl.k12.formbox.pages;

import static org.apache.commons.lang.StringEscapeUtils.escapeHtml;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.text.Format;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.apache.tapestry5.upload.services.UploadedFile;
import org.chenillekit.template.services.FreeMarker;
import org.chenillekit.template.services.TemplateService;

import cl.k12.commons.mail.MailAccount;
import cl.k12.commons.mail.SimpleMessage;
import cl.k12.commons.mail.services.EmailService;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.NoSuchAdapterException;
import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.EmbeddedResourcePage;
import cl.k12.core.pages.ViewCore;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.FileManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.core.util.FormatUtils;
import cl.k12.file.EmbeddedResourceTypes;
import cl.k12.file.entities.EmbeddedFile;
import cl.k12.formbox.FormBoxAdapterExtension;
import cl.k12.formbox.dao.DeliveryDataDAO;
import cl.k12.formbox.dao.impl.DeliveryDataHibernateDAO;
import cl.k12.formbox.entities.DeliveryData;
import cl.k12.formbox.entities.FormBox;
import cl.k12.formbox.services.DeliveryDataManager;

@Import(stylesheet="${formbox.css}/formBox.css", library="${formbox.js}/formbox.js")
public class EditFormBox {
	@SuppressWarnings("unused")
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String infoMessage;
	@SuppressWarnings("unused")
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String warningMessage;
	@SuppressWarnings("unused")
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String errorMessage;
	@SuppressWarnings("unused")
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String successMessage;
	@Inject
	private ResourceManager resourceManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	@Inject
	private AccessControlManager accessControlManager;
	@Inject
	private Messages messages;
	@Inject
	private DAOFactory factory;
	
	@Inject
	private Request request;
	@Inject
	private DeliveryDataManager deliveryDataManager;

	@Environmental
	private JavaScriptSupport javaScriptSupport;
	@Inject
	private ComponentResources componentResources;

	@Inject
	@FreeMarker
	private TemplateService templateService;

	@Inject
	@Path("feedbackTemplate.ftl")
	private Asset feedbackTemplate;

	private static final int ESTIMATED_OUTPUT_BYTES = 2500;

	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	@Inject
	private SiteLoader siteLoader;
	@Inject
	private UserManager userManager;
	
	@Inject
	private EmailService emailService;
	@Inject
	private EmbeddedResourceManager embeddedResourceManager;

	@Inject
	private FileManager fileManager;
	@InjectPage
	private EmbeddedResourcePage embeddedResourcePage;

	@InjectComponent
	private Zone deliveriesTable;
	@Inject
	private Block sendFeedbackBlock;
	@SuppressWarnings("unused")
	@Property
	private ValueEncoder<DeliveryData> deliveryDataEncoder = new ValueEncoder<DeliveryData>() {
	
		@Override
		public String toClient(DeliveryData value) {
			return "" + value.getId();
		}
	
		@Override
		public DeliveryData toValue(String clientValue) {
			try {
				Long key = Long.parseLong(clientValue);
				DeliveryDataDAO deliveryDataDAO = factory.getSitedDAO(DeliveryDataHibernateDAO.class);
				return deliveryDataDAO.retrieveOnThisSite(key);
			} catch (NumberFormatException e) {
				return null;
			}
		}
		
	};
	@Property
	private FormBox formbox;

	@Property
	private UploadedFile uploadedFile = null;

	@Property
	private DeliveryData deliveryData;

	@Property
	private String feedbackContent;
	Object onActivate(long formboxId) {
		try {
			formbox = (FormBox) resourceManager.get(formboxId, ResourceVersion.NEXT);
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		try {
			accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), formbox);
			if (!accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), formbox)) {
				warningMessage = messages.get("noModeratedEditing");
			}
		} catch (ActionCheckFailureException e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}

	Object onActivate() {
		return errorPage.setMessage(messages.get("noFormBox"));
	}

	Object onPassivate() {
		if (formbox != null) {
			return formbox.getId();
		} else {
			return null;
		}
	}

	void afterRender() {
		javaScriptSupport.addScript("K12.FormBox.SEND_FEEDBACK_CONTENT_URL = '%s'", componentResources.createEventLink("getFeedbackWindow", "_CONTEXT_"));
		javaScriptSupport.addScript("K12.FormBox.initDeliveries();");
	}

	void onSuccessFromEditFormBoxData() {
		try {
			accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), formbox);

			if (this.uploadedFile != null) {
				EmbeddedFile currentFile = formbox.getFile();
				EmbeddedFile embeddedFile = (EmbeddedFile) embeddedResourceManager.create(formbox.getId(),
						embeddedResourceManager.findAdapter(FormBoxAdapterExtension.name),
						EmbeddedResourceTypes.generalType.getName(), EmbeddedResourceTypes.generalType.getVersion(),
						this.uploadedFile);
				formbox.setFile(embeddedFile);
				factory.flush();
				if (currentFile != null) {
					embeddedResourceManager.delete(currentFile);
				}
			}

			factory.commit();
			successMessage = messages.get("successEditing");
		} catch (ActionCheckFailureException e) {
			errorMessage = e.getLocalizedMessage();
		} catch (CantHandleEmbeddedResourceTypeException e) {
			errorMessage = e.getLocalizedMessage();
		} catch (NoSuchAdapterException e) {
			errorMessage = e.getLocalizedMessage();
		}

	}

	Object onActionFromDeleteDelivery(long deliveryDataId) {
		DeliveryDataDAO dao = factory.getSitedDAO(DeliveryDataHibernateDAO.class);
		DeliveryData deliveryData = dao.doRetrieve(deliveryDataId, true);
		List<DeliveryData> deliveries = formbox.getDeliveries();
		
		deliveries.remove(deliveryData);
		factory.flush();
		
		deliveryDataManager.delete(deliveryData);
		
		return deliveriesTable.getBody();
	}
	
	void onActionFromDeleteFormFile() {
		EmbeddedFile currentFile = formbox.getFile();
		formbox.setFile(null);
		factory.flush();
		try {
			embeddedResourceManager.delete(currentFile);
			factory.commit();
		} catch (CantHandleEmbeddedResourceTypeException e) {
			formbox.setFile(currentFile);
			factory.commit();
		}
	}
	
	Object onGetFeedbackWindow(DeliveryData data) {
		if (data == null || !formbox.getDeliveries().contains(data)) {
			return new RenderDecorator().error("La entrega no corresponde a este buzón"); 
		}
		deliveryData = data;
		return sendFeedbackBlock;
	}
	
	
	@CommitAfter
	Object onSuccessFromSendFeedbackForm(DeliveryData data) {
		if (data == null || !formbox.getDeliveries().contains(data)) {
			return new RenderDecorator().error("La entrega no corresponde a este buzón"); 
		}
		deliveryData = data;
		
		
		RenderDecorator rd = new RenderDecorator(deliveriesTable.getBody());
		try {
			String emailAddress = getDeliverPersonEmail();
			String name = getDeliverPersonName();
			
			SimpleMessage message = SimpleMessage.build(emailAddress, 
					messages.format("feedbackEmail-subject",formbox.getTitle(),FormatUtils.getDateTimeFormat().format(deliveryData.getDeliveredAt())), 
					"");

			String url = pageRenderLinkSource.createPageRenderLinkWithContext(ViewCore.class, formbox.getId()).toAbsoluteURI();

			Map<String,Object> params = new HashMap<String,Object>();
			params.put("title", escapeHtml(formbox.getTitle()));
			params.put("fullName", escapeHtml(name));
			params.put("sourceName", escapeHtml(userManager.getCurrentUser().getCompleteName()));
			params.put("url", url);
			params.put("dateTime", escapeHtml(FormatUtils.getLongDateTimeFormat().format(deliveryData.getDeliveredAt())));
			params.put("siteName", escapeHtml(siteLoader.getThisSite().getName()));
			params.put("content", feedbackContent);
			params.put("emailAddress", emailAddress);
			
			ByteArrayOutputStream out = new ByteArrayOutputStream(ESTIMATED_OUTPUT_BYTES);
			try {
				templateService.mergeDataWithStream(feedbackTemplate.getResource().openStream(), out, params);
			} catch (IOException e1) {
				throw new RuntimeException(e1);
			}
			String htmlMessage;
			try {
				htmlMessage = out.toString("iso-8859-1"); //al parecer los templates se leen en iso-8859-1
				User current = userManager.getCurrentUser();
				String replyAddress = current.getEmail();
				if (replyAddress != null && !replyAddress.isEmpty()) {
					try {
						message.setReplyTo(replyAddress);
					} catch (Exception dontCare) {
						// Si fallo, filo, se queda sin replyto no+
					}
				}
				message.setHTMLContent(htmlMessage);
			} catch (UnsupportedEncodingException e) {
				throw new RuntimeException(e);
			} 
			
			
			if (emailService.sendMail(message, MailAccount.PLATAFORMA_ING)) {
				rd.success("Su respuesta ha sido enviada").addScript("K12.FormBox.closeFeedback()");
				deliveryData.setFeedbackSent(true);
			} else {
				throw new Exception();
			}
		} catch (Exception e) {
			e.printStackTrace();
			rd.error("No fue posible enviar la respuesta");
		}
		if (request.isXHR()) {
			return rd;
		} else {
			return null;
		}
		
	}

	public String getDeliverPersonName() {
		if (deliveryData.getUser() != null) {
			return deliveryData.getUser().getCompleteName();
		} else if (deliveryData.getAnonymousUser() != null) {
			return deliveryData.getAnonymousUser().getName();
		}
		return "";
	}

	public String getDownloadURL() {
		if (formbox.getFile() != null) {
			return embeddedResourcePage.getViewURI(formbox.getId(), formbox.getFile().getId());
		} else {
			return "";
		}
	}

	public String getFileName() {
		EmbeddedFile embeddedFile = formbox.getFile();
		long fileId = embeddedFile.getFileId();
		try {
			RealFile realFile = fileManager.load(formbox, fileId);
			return realFile.getName();
		} catch (AccessNotAllowedException e) {
			return "<<ERROR>>";
		} catch (FileTemporarilyUnavailableException e) {
			return "<<ERROR>>";
		}
	}
	
	public String getAnonymousUserInfo() {
			StringBuilder builder = new StringBuilder();
			builder.append(deliveryData.getAnonymousUser().getName());
			builder.append("<br />");
			builder.append(deliveryData.getAnonymousUser().getEmailAddress());
			return builder.toString();
	}
	
	public String getAnonymousUserName() {
		return deliveryData.getAnonymousUser().getName();
	}

	public List<DeliveryData> getDeliveries() {
		return formbox.getDeliveries();
	}

	public String getDeliveryDataFileURL() {
		if (deliveryData.getFile() != null) {
			return embeddedResourcePage.getViewURI(formbox.getId(), deliveryData.getFile().getId());
		} else {
			return "";
		}
	}

	public Format getDateFormat() {
		return FormatUtils.getDateTimeFormat();
	}

	private String getDeliverPersonEmail() {
		if (deliveryData.getUser() != null) {
			return deliveryData.getUser().getEmail();
		} else if (deliveryData.getAnonymousUser() != null) {
			return deliveryData.getAnonymousUser().getEmailAddress();
		}
		return null;
	}

}
