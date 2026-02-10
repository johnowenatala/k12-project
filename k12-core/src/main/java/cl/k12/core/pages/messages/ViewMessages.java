package cl.k12.core.pages.messages;

import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.tapestry5.EventContext;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;

import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.model.ContainedFile;
import cl.k12.core.model.FileStream;
import cl.k12.core.model.MessageAction;
import cl.k12.core.model.MessageBoxType;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.entities.Message;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.FeedbackMessagesSupport;
import cl.k12.core.services.FileManager;
import cl.k12.core.services.MessageManager;
import cl.k12.core.services.UserManager;

public class ViewMessages {
	@Property
	private Message message;

	private MessageBoxType originalMessageBoxType;

	@Property
	private List<ContainedFile> containedFiles;

	@SuppressWarnings("unused")
	@Property
	private ContainedFile containedFile;

	private MessageAction action;

	/*
	 * Properties
	 */
	private List<User> destinataries;

	@Property
	private User destinatary;

	@Persist(PersistenceConstants.FLASH)
	private String fileError;

	@Persist(PersistenceConstants.FLASH)
	private String errorMessage;

	@InjectPage
	private WriteMessages writeMessagePage;

	@Inject
	private Logger logger;

	@Inject
	private MessageManager messageManager;

	@Inject
	private UserManager userManager;
	
	@Inject
	private FileManager fileManager;

	@Inject
	private Messages messages;

	/*
	 * Event handling
	 */

	@Environmental
	private FeedbackMessagesSupport feedbackMessagesSupport;

	@Log
	List<Object> onPassivate() {
		List<Object> context = new ArrayList<Object>();
		if (this.message != null && this.originalMessageBoxType != null) {
			context.add(this.originalMessageBoxType);
			context.add(this.message);
		}
		return context;
	}

	@Log
	Object onActivate(EventContext context) {
		User currentUser = userManager.getCurrentUser();
		if (currentUser.equals(User.ANONYMOUS)) {
			return ListMessages.class;
		}

		try {
			originalMessageBoxType = context.get(MessageBoxType.class, 0);
			message = context.get(Message.class, 1);
		} catch (RuntimeException e) {
			logger.trace("El contexto no era el esperado.");
			return ListMessages.class;
		}
		
		if (message == null) {
			return ListMessages.class;
		}

		if (!this.message.isRelatedToUser(currentUser)) {
			return ListMessages.class;
		}
		
		this.containedFiles = new ArrayList<ContainedFile>();
		ContainedFile containedFile = null;
		RealFile realFile = null;
		
		logger.trace("Comenzando la búsqueda de archivos adjuntos.");
		
		try {
			for (Long fileId : message.getFileIds()) {
				realFile = fileManager.loadWithNullOwner(fileId);
				containedFile = new ContainedFile();
				containedFile.setFileId(fileId);
				containedFile.setFileName(realFile.getName());
				containedFiles.add(containedFile);
			}
		} catch (AccessNotAllowedException e) {
			logger.error("AccessNotAllowedException en el mensaje {}. Esto no debiera pasar porque los archivos de este mensaje no estan asociados a un Resource", message.getId());
			this.containedFiles = null;
		} catch (FileTemporarilyUnavailableException e) {
			logger.error("FileTemporarilyUnavailableException en el mensaje {}.", message.getId());
			this.containedFiles = null;
		}

		return null;
	}

	void beginRender() {
		this.markMessageAsRead();
	}

	void afterRender() {
		if (fileError != null) {
			feedbackMessagesSupport.error(fileError);
		}
		if (errorMessage != null) {
			feedbackMessagesSupport.error(errorMessage);
		}
	}

	void onSelectedFromCreate() {
		this.action = MessageAction.CREATE;
	}

	void onSelectedFromReplyTop() {
		this.action = MessageAction.REPLY;
	}

	void onSelectedFromReplyBottom() {
		this.action = MessageAction.REPLY;
	}

	void onSelectedFromForward() {
		this.action = MessageAction.FORWARD;
	}

	void onSelectedFromDelete() {
		this.action = MessageAction.DELETE;
	}

	Object onSubmitFromMessagesActions() {
		return dispatchAction();
	}
	
	Object onDownloadContainedFile(Long fileId) throws Exception {
		
		if(message.getFileIds().contains(fileId)) {
			logger.debug("El mensaje contiene al archivo pedido.");
			try {
				RealFile realFile = fileManager.loadWithNullOwner(fileId);
				return new FileStream(realFile, true);
			} catch (AccessNotAllowedException e) {
				logger.error("AccessNotAllowedException bajando el archivo {} en el mensaje {}", fileId, message.getId());
				throw e;
			} catch (FileTemporarilyUnavailableException e) {
				logger.error("FileTemporarilyUnavailableException bajando el archivo {} en el mensaje {}", fileId, message.getId());
				throw e;
			}
		} else {
			logger.debug("El mensaje {} no contiene al archivo {}.", message.getId(), fileId);
			fileError = messages.get("file-not-related-to-message");
			return null;
		}
	}
	
	Object onException(Throwable cause) {
		Throwable underlyingCause = cause.getCause().getCause();
		if (underlyingCause instanceof AccessNotAllowedException) {
			errorMessage = messages.get("access-not-allowed");
		} else if (underlyingCause instanceof FileTemporarilyUnavailableException) {
			errorMessage = messages.get("temporarily-unavailable");
		} else {
			return null;
		}
		return this;
	}

	public List<User> getDestinataries() {
		destinataries = new ArrayList<User>();
		for (User user : message.getDestinataries()) {
			destinataries.add(user);
		}
		return destinataries;
	}
	
	public String getDestinatarySeparator() {
		return destinatary.equals(destinataries.get(destinataries.size() - 1))? "" : ", ";
	}
	
	public String getMessageSubject() {
		return message.getSubject();
	}

	public Date getMessageDate() {
		return message.getSentAt();
	}

	public String getMessageBody() {
		return message.getBody();
	}

	public Format getDateFormat() {
		return new SimpleDateFormat("d/MMM/y h:mm a");
	}
	
	public boolean isMessageWithAttachments() {
		return messageManager.isMessageWithAttachments(message);
	}

	/*
	 * Utility methods
	 */

	private void markMessageAsRead() {
		User user = userManager.getCurrentUser();
		if (originalMessageBoxType != MessageBoxType.SENT) {
			messageManager.markMessageAsReadByUser(message, user);
		}
	}

	@Log
	private Object dispatchAction() {
		Object page = null;
		switch (this.action) {
		case CREATE:
			page = createNewMessage();
			break;
		case DELETE:
			page = deleteMessage();
			break;
		case FORWARD:
			page = forwardMessage();
			break;
		case REPLY:
			page = replyMessage();
			break;
		default:
			break;
		}
		return page;

	}

	@Log
	private Object replyMessage() {
		writeMessagePage.setMessageReplyTo(this.message);
		return writeMessagePage;
	}

	private Object forwardMessage() {
		writeMessagePage.setMessageForward(this.message);
		return writeMessagePage;
	}

	private Object deleteMessage() {
		User user = userManager.getCurrentUser();
		messageManager.deleteMessageFromMessagesBox(message, user, originalMessageBoxType);
		return ListMessages.class;
	}

	private Object createNewMessage() {
		return writeMessagePage;
	}
}
