package cl.k12.formbox.pages;

import java.util.Date;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.beaneditor.Validate;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.upload.services.UploadedFile;

import cl.k12.core.components.AnonymousUserCompiler;
import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.exceptions.NoSuchAdapterException;
import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.EmbeddedResourcePage;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.FileManager;
import cl.k12.core.services.UserManager;
import cl.k12.file.EmbeddedResourceTypes;
import cl.k12.file.entities.EmbeddedFile;
import cl.k12.formbox.FormBoxAdapterExtension;
import cl.k12.formbox.dao.DeliveryDataDAO;
import cl.k12.formbox.dao.impl.DeliveryDataHibernateDAO;
import cl.k12.formbox.entities.DeliveryData;
import cl.k12.formbox.entities.FormBox;
import cl.k12.formbox.ipages.IFormBoxPage;

public class FormBoxPage implements IFormBoxPage {

	private FormBox formBox;

	private String entryComments;

	@Property
	@Validate("required")
	private UploadedFile currentUserUploadedFile = null;

	@SuppressWarnings("unused")
	@Inject
	@Path("${formbox.css}/formBox.css")
	@Property
	private Asset formboxCss;
	
	@Inject
	private EmbeddedResourceManager embeddedResourceManager;

	@Inject
	private DAOFactory factory;

	@Inject
	private UserManager userManager;

	@Persist(PersistenceConstants.FLASH)
	private boolean homeworkSubmitted;
	
	@Inject
	private Block successMessage;

	@Inject
	private Block homeworkForm;

	@Inject
	private Block noAnonymousDeliveries;

	@SuppressWarnings("unused")
	@Persist(PersistenceConstants.FLASH)
	@Property
	private String errorMessage;

	@InjectComponent
	private AnonymousUserCompiler anonymousUserCompiler;

	public void setFormBox(FormBox form) {
		this.formBox = form;
	}

	public FormBox getFormBox() {
		return formBox;
	}

	public void setEntryComments(String entryComments) {
		this.entryComments = entryComments;
	}

	public String getEntryComments() {
		return entryComments;
	}

	void onSuccessFromHomeworkDrop() {
		DeliveryData homeworkData = new DeliveryData();
		homeworkSubmitted = false;
		try {
			factory.flush();

			if (this.currentUserUploadedFile != null) {
				EmbeddedFile embeddedFile = (EmbeddedFile) embeddedResourceManager.create(formBox.getId(),
						embeddedResourceManager.findAdapter(FormBoxAdapterExtension.name),
						EmbeddedResourceTypes.generalType.getName(), EmbeddedResourceTypes.generalType.getVersion(),
						currentUserUploadedFile);
				homeworkData.setFile(embeddedFile);

				if (isAnonUser()) {
					homeworkData.setAnonymousUser(anonymousUserCompiler.getAnonymousUser());
				} else {
					homeworkData.setUser(userManager.getCurrentUser());
				}

				homeworkData.setObservations(entryComments);
				homeworkData.setDeliveredAt(new Date());

				DeliveryDataDAO deliveryDataDAO = factory.getSitedDAO(DeliveryDataHibernateDAO.class);
				deliveryDataDAO.doSave(homeworkData);

				formBox.getDeliveries().add(homeworkData);

				homeworkSubmitted = true;
			}
		} catch (CantHandleEmbeddedResourceTypeException e) {
			errorMessage = e.getLocalizedMessage();
		} catch (NoSuchAdapterException e) {
			errorMessage = e.getLocalizedMessage();
		} catch (IllegalArgumentException e) {
			errorMessage = e.getLocalizedMessage();
		} catch (K12RuntimeException e) {
			errorMessage = e.getLocalizedMessage();
		} finally {
			if (homeworkSubmitted) {
				factory.commit();
			} else {
				factory.rollback();
			}
		}
	}

	public Block getFormBlock() {
		if (homeworkSubmitted) {
			return successMessage;
		} else {
			if (isAnonUser() && !formBox.isAllowAnonymousDeliveries()) {
				return noAnonymousDeliveries;
			} else {
				return homeworkForm;
			}
		}
	}

	public boolean isAnonUser() {
		return userManager.getCurrentUser().equals(User.ANONYMOUS);
	}

	@InjectPage
	private EmbeddedResourcePage embeddedResourcePage;

	public String getDownloadURL() {
		if (formBox.getFile() != null) {
			return embeddedResourcePage.getViewURI(formBox.getId(), formBox.getFile().getId()) + "/true";
		}
		return "";
	}

	@Inject
	private FileManager fileManager;

	public String getFileName() {
		EmbeddedFile embeddedFile = formBox.getFile();
		long fileId = embeddedFile.getFileId();
		try {
			RealFile realFile = fileManager.load(formBox, fileId);
			return realFile.getName();
		} catch (AccessNotAllowedException e) {
			return "<<ERROR>>";
		} catch (FileTemporarilyUnavailableException e) {
			return "<<ERROR>>";
		}
	}

}
