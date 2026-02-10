package cl.k12.core.pages.messages;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.apache.tapestry5.EventContext;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.ValidationException;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.AjaxFormLoop;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.runtime.ComponentEventException;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.apache.tapestry5.upload.services.UploadedFile;
import org.slf4j.Logger;

import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.K12Exception;
import cl.k12.core.exceptions.MessageFilesException;
import cl.k12.core.exceptions.MessageSendException;
import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.model.ContainedFile;
import cl.k12.core.model.FileStream;
import cl.k12.core.model.MessageAction;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.entities.Message;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.ViewCore;
import cl.k12.core.services.FeedbackMessagesSupport;
import cl.k12.core.services.FileManager;
import cl.k12.core.services.MessageManager;
import cl.k12.core.services.UserManager;

@Import( library = { "${core.js}/core.js", "${core.js}/messages.js" } )
public class WriteMessages {

	/**
	 * Wrapper alrededor de un {@link UploadedFile} para iterar y enviarlos
	 * usando el {@link AjaxFormLoop}.
	 * 
	 */
	public class UploadSlot {
		private UploadedFile file;

		/**
		 * @return the file
		 */
		public UploadedFile getFile() {
			return file;
		}

		/**
		 * @param file
		 *            the file to set
		 */
		public void setFile(UploadedFile file) {
			this.file = file;
		}
	}

	private static final String REMOVE_SLOT_LINK_CSS_CLASS = "uploadSlotLink";

	private static final String CONTAINED_FILES_CONTAINER_ID = "containedFilesContainer";

	@Inject
	private Logger logger;

	// Ojo que esto es un alcanze de nombres... messageCatalog:Messages es para
	// manejar los mensajes al usuario
	@Inject
	private Messages messageCatalog;

	@Inject
	private MessageManager messageManager;

	@Inject
	private UserManager userManager;

	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@InjectComponent
	private Form message;

	private MessageAction messageAction;

	private String messageBody;

	private String messageReceivers;

	private String messageSubject;

	private Message originalMessage;

	private boolean sendMessage;

	@SuppressWarnings("unused")
	@Property
	private UploadSlot uploadSlot;

	@Property
	private List<UploadSlot> uploadSlots;

	@Property
	private List<ContainedFile> containedFiles;

	@Persist(PersistenceConstants.FLASH)
	private String exceptionMessage;

	@SuppressWarnings("unused")
	@Property
	private ContainedFile containedFile;

	@Inject
	private FileManager fileManager;

	@Log
	Object onActivate(EventContext context) {
		User currentUser = userManager.getCurrentUser();
		if (currentUser.equals(User.ANONYMOUS)) {
			return ViewCore.class;
		}

		messageAction = null;
		originalMessage = null;

		// Vemos si viene con una acción a realizar. En caso de que no, la
		// acción será crear un mensaje nuevo. Si viene con un contexto,
		// entonces sacamos la acción, volviendo al CREATE en caso de error.
		if (context.getCount() == 0) {
			messageAction = MessageAction.CREATE;
		} else if (context.getCount() == 1) {
			try {
				messageAction = context.get(MessageAction.class, 0);
			} catch (Exception e) {
				messageAction = MessageAction.CREATE;
				logger.warn(e.getMessage(), e);
			}
		} else {
			try {
				messageAction = context.get(MessageAction.class, 0);
				originalMessage = context.get(Message.class, 1);

				if (messageAction != MessageAction.FORWARD && messageAction != MessageAction.REPLY) {
					Throwable cause = new Throwable("The allowed actions are only "
							+ MessageAction.FORWARD
							+ " or "
							+ MessageAction.REPLY
							+ ".");
					throw new RuntimeException(cause);
				}
			} catch (Exception e) {
				logger.warn(e.getMessage());
				messageAction = MessageAction.CREATE;
			}
		}

		// A estas alturas, tenemos una acción, y un mensaje original, en caso
		// de que la acción no sea CREATE
		logger.trace("La acción es {}", messageAction.name());
		logger.trace("El mensaje original es {}", originalMessage);


		switch (messageAction) {
		case CREATE:
			originalMessage = null;
			return null;
		case FORWARD:
		case REPLY:
			if (originalMessage == null) {
				logger.warn("Recibida accion de REPLY o FORWARD, pero el mensaje original es null.");
				return ListMessages.class;
			}
			if (!originalMessage.isRelatedToUser(currentUser)) {
				logger.warn("El mensaje al que se está respondiendo no está relacionado al usuario actual.");
				return ListMessages.class;
			}
			return null;

		default:
			return ListMessages.class;
		}
	}

	List<Object> onPassivate() {
		List<Object> context = new ArrayList<Object>();

		if (messageAction == null) {
			messageAction = MessageAction.CREATE;
		}

		context.add(messageAction);
		switch (messageAction) {
		case CREATE:
			break;
		case FORWARD:
		case REPLY:
			context.add(originalMessage);
			break;

		default:
			break;
		}
		return context;
	}

	void setupRender() {
		this.sendMessage = false;
	}

	@Environmental
	private FeedbackMessagesSupport feedbackMessagesSupport;
	
	void afterRender() {
		if (exceptionMessage != null) {
			feedbackMessagesSupport.error(exceptionMessage);
		}
		javaScriptSupport.addScript("$('%s').delegators('click', {	\"a.%s\": K12.WriteMessages.deleteParentDiv });",
				CONTAINED_FILES_CONTAINER_ID, REMOVE_SLOT_LINK_CSS_CLASS);
	}

	@Log
	void onPrepareForRender() {
		if (messageAction == MessageAction.FORWARD) {
			logger.trace("Preparando la lista de AlreadyContainedFiles");
			List<Long> fileIds = originalMessage.getFileIds();
			if (fileIds != null && fileIds.size() > 0) {
				logger.trace("Hay mensajes por reenviar");
				try {
					this.containedFiles = new ArrayList<ContainedFile>();
					ContainedFile containedFile;
					for (Long fileId : fileIds) {
						containedFile = new ContainedFile();
						containedFile.setFileId(fileId);

						String fileName;
						fileName = fileManager.loadWithNullOwner(fileId).getName();

						containedFile.setFileName(fileName);
						this.containedFiles.add(containedFile);
					}
				} catch (AccessNotAllowedException e) {
					logger
							.error("Ha ocurrido un error cargando los archivos adjuntos en el mensaje original a reenviar: "
									+ e.getMessage());
				} catch (FileTemporarilyUnavailableException e) {
					logger
							.error("Ha ocurrido un error cargando los archivos adjuntos en el mensaje original a reenviar: "
									+ e.getMessage());
				}
			}
		}
	}

	Object onDownload(Long fileId) {
		if (originalMessage.getFileIds().contains(fileId)) {
			try {
				RealFile realFile = fileManager.loadWithNullOwner(fileId);
				return new FileStream(realFile, true);
			} catch (Exception e) {
				logger.error(e.getMessage());
				throw new MessageFilesException(e);
			}
		} else {
			throw new MessageFilesException(new AccessNotAllowedException());
		}
	}

	List<User> onProvideCompletionsFromMessageReceivers(String partialName) {
		List<User> users = userManager.findAccessibleUsersFromThisSite(partialName, 10);
		return users;
	}

	@Log
	UploadSlot onAddRow() {
		return new UploadSlot();
	}

	@Log
	void onRemoveRow(UploadSlot uploadSlot) {
	}

	void onSelectedFromDiscardMessage() {
		this.sendMessage = false;
	}

	void onSelectedFromSendMessageBottom() {
		this.sendMessage = true;
	}

	void onSelectedFromSendMessageTop() {
		this.sendMessage = true;
	}

	@Log
	void onPrepareForSubmit() {
		this.uploadSlots = new ArrayList<UploadSlot>();
		this.containedFiles = new ArrayList<ContainedFile>();
	}

	/*
	 * Properties
	 */

	void onValidateFromMessageBody(String value) throws ValidationException {
		if (value == null || value.isEmpty()) {
			throw new ValidationException(messageCatalog.get("message-is-empty"));
		}
		if (value.length() >= Message.getBodyMaxLength()) {
			throw new ValidationException(messageCatalog.get("message-is-too-long"));
		}
	}

	void onValidateFromMessageReceivers(String value) throws ValidationException {

		Long[] receivers;
		try {
			receivers = extractUserIds(value);
		} catch (K12Exception e) {
			throw new ValidationException(messageCatalog.get("messageReceiver-notFormatted"));
		}

		for (int i = 0; i < receivers.length; i++) {
			User user = userManager.loadUser(receivers[i].intValue());
			if (user == null) {
				throw new ValidationException(String.format("%s: %s", Arrays.toString(receivers), messageCatalog.get("messageReceiver-notValid")));
			}
		}
	}

	@Log
	Object onSuccess() throws MessageSendException {
		if (logger.isTraceEnabled()) {
			for (UploadSlot uploadSlot : uploadSlots) {
				if (uploadSlot != null) {
					logger.trace("Slot con archivo:" + uploadSlot.getFile());
					if (uploadSlot.getFile() != null) {
						logger.trace("Nombre de archivo: " + uploadSlot.getFile().getFileName());
					}
				} else {
					logger.trace("Slot null");
				}
			}
			for (ContainedFile containedFile : containedFiles) {
				if (containedFile != null) {
					logger.trace("Contained file: (" + containedFile.getFileId() + ") " + containedFile.getFileName());
				}
			}
		}
		if (this.sendMessage) {
			sendMessage();
		}
		return ListMessages.class;
	}

	@Log
	Object onException(ComponentEventException cause) {
		if (cause.getCause() != null) {
			String errorMessage;
			Throwable underlyingCause = cause.getCause();
			if (underlyingCause instanceof MessageFilesException) {
				Throwable t = underlyingCause.getCause();
				if (t == null) {
					return null;
				} else if (t instanceof FileTemporarilyUnavailableException) {
					errorMessage = messageCatalog.get("file-temporarily-unavailable");
				} else if (t instanceof AccessNotAllowedException) {
					errorMessage = messageCatalog.get("file-access-not-allowed");
				} else {
					errorMessage = messageCatalog.get("file-error");
				}
			} else if (cause.getCause() instanceof MessageSendException) {
				errorMessage = messageCatalog.get("message-send-exception");
			} else {
				return null;
			}
			exceptionMessage = errorMessage;
			return this;
		}
		return null;
	}
	
	/**
	 * @return the containedFilesContainerId
	 */
	public String getContainedFilesContainerId() {
		return CONTAINED_FILES_CONTAINER_ID;
	}

	public String getMessageBody() {
		if (messageAction == MessageAction.FORWARD || messageAction == MessageAction.REPLY) {

			StringBuilder messageBodyBuilder = new StringBuilder();

			messageBodyBuilder.append("<p></p>");
			messageBodyBuilder.append(originalMessage.getFrom().getCompleteName());
			messageBodyBuilder.append(" ");
			messageBodyBuilder.append(this.messageCatalog.get("messageForward-wrote"));
			messageBodyBuilder.append(":<blockquote><hr />");
			messageBodyBuilder.append(originalMessage.getBody());
			messageBodyBuilder.append("</blockquote>");
			messageBodyBuilder.append("<p></p>");

			this.messageBody = messageBodyBuilder.toString();
		}

		return this.messageBody;
	}

	public String getMessageReceivers() {
		if (messageAction == MessageAction.REPLY) {
			this.messageReceivers = String.valueOf(originalMessage.getFrom().getId());
		}
		return this.messageReceivers;
	}

	public String getMessageSender() {
		StringBuffer sender = new StringBuffer();
		User currentUser = this.userManager.getCurrentUser();

		sender.append(currentUser.getCompleteName());

		sender.append(" (");

		sender.append(currentUser.getUsername());

		sender.append(")");

		return sender.toString();
	}

	public String getMessageSubject() {
		switch (messageAction) {
		case REPLY:
			this.messageSubject = originalMessage.getSubject().startsWith("Re: ") ? originalMessage.getSubject()
					: "Re: " + originalMessage.getSubject();
			break;
		case FORWARD:
			this.messageSubject = originalMessage.getSubject().startsWith("Fw: ") ? originalMessage.getSubject()
					: "Fw: " + originalMessage.getSubject();
		default:
			break;
		}

		return this.messageSubject;
	}

	public String getRemoveLinkCSSClass() {
		return REMOVE_SLOT_LINK_CSS_CLASS;
	}

	@Log
	public ValueEncoder<UploadSlot> getUploadSlotEncoder() {
		return new ValueEncoder<UploadSlot>() {

			@Override
			@Log
			public String toClient(UploadSlot value) {
				return value.toString();
			}

			@Override
			@Log
			public UploadSlot toValue(String clientValue) {
				UploadSlot uploadSlot = new UploadSlot();

				// Esto es trampa. Lo que hace es que, al enviarse el
				// formulario, además de entregarle a Tapestry el objeto que
				// viene desde el cliente, lo ingresa en la lista de uploadSlots
				// de la página
				uploadSlots.add(uploadSlot);
				return uploadSlot;
			}
		};
	}

	@Log
	public ValueEncoder<ContainedFile> getContainedFileEncoder() {
		return new ValueEncoder<ContainedFile>() {

			@Override
			public String toClient(ContainedFile value) {
				return String.valueOf(value.getFileId());
			}

			@Override
			public ContainedFile toValue(String clientValue) {
				long fileId = Long.parseLong(clientValue);
				RealFile file = null;

				if(originalMessage.getFileIds().contains(fileId)){
					try {
						file = fileManager.loadWithNullOwner(fileId);
					} catch (Exception e) {
						logger.error("Error en el ValueEncoder de ContainedFile (FileId: " + fileId + "): " +  e.getMessage());
						throw new MessageFilesException(e);
					}
				}
				
				ContainedFile containedFile = new ContainedFile();
				containedFile.setFileId(file.getId());
				containedFile.setFileName(file.getName());
				
				containedFiles.add(containedFile);
				
				return containedFile;
			}
		};
	}
	
	public void setMessageBody(String messageBody) {
		// Sacamos los tag script e iframe
		messageBody = messageBody.replaceAll("<(?i:script)[^a-zA-Z0-9\\.]", "&lt;script ");
		messageBody = messageBody.replaceAll("</(?i:script)\\s*>", "&lt;/script&gt;");
		messageBody = messageBody.replaceAll("<(?i:iframe)[^a-zA-Z0-9\\.]", "&lt;iframe ");
		messageBody = messageBody.replaceAll("</(?i:iframe)\\s*>", "&lt;/iframe&gt;");
		this.messageBody = messageBody;
	}

	public void setMessageForward(Message message) {
		originalMessage = message;
		messageAction = MessageAction.FORWARD;
	}

	public void setMessageReceivers(String messageReceivers) {
		this.messageReceivers = messageReceivers;
	}

	public void setMessageReplyTo(Message message) {
		originalMessage = message;
		messageAction = MessageAction.REPLY;
	}

	public void setMessageSubject(String messageSubject) {
		this.messageSubject = messageSubject;
	}

	/**
	 * Procesa la lista de destinatarios, y extrae las entidades.
	 */
	private Set<User> extractDestinataries() throws K12Exception {
		Long[] receivers;
		receivers = extractUserIds(this.messageReceivers);
		Set<User> destinataries = new HashSet<User>();

		for (Long userId : receivers) {
			User receiver = userManager.loadUser(userId.intValue());
			if (receiver != null) {
				destinataries.add(receiver);
			}
		}
		return destinataries;
	}

	private Long[] extractUserIds(String value) throws K12Exception {
		String[] receivers = value.split("\\s*,+\\s*");
		Long[] ids = new Long[receivers.length];
		for (int i = 0; i < receivers.length; i++) {
			try {
				ids[i] = Long.valueOf(receivers[i]);
			} catch (NumberFormatException e) {
				throw new K12Exception("El destinatario solicitado no tiene un formato que la aplicacion entienda.");
			}
		}
		return ids;
	}

	@Log
	private void sendMessage() throws MessageSendException {
		User currentUser = userManager.getCurrentUser();
		Set<User> destinataries = null;
		try {
			destinataries = extractDestinataries();
		} catch (K12Exception e) {
			logger.error("Error al enviar mensaje: {}", e.getMessage());
			throw new MessageSendException();
		}

		if (destinataries == null) {
			logger.error("Error al enviar mensajes: destinatarios nulos.");
			throw new MessageSendException();
		}

		Message sentMessage = new Message();

		sentMessage.setFrom(currentUser);
		sentMessage.setSubject(this.messageSubject);
		sentMessage.setBody(this.messageBody);
		sentMessage.setDestinataries(destinataries);
		sentMessage.setSentAt(new Date());

		for (UploadSlot uploadSlot : uploadSlots) {
			if (uploadSlot != null && uploadSlot.getFile() != null) {
				RealFile realFile = null;
				try {
					UploadedFile uploadedFile = uploadSlot.getFile();

					String fileName = uploadedFile.getFileName();
					InputStream stream = uploadedFile.getStream();
					String contentType = uploadedFile.getContentType();
					int size = (int) uploadedFile.getSize();

					if (logger.isTraceEnabled()) {
						logger.trace("Nombre del archivo a guardar: " + fileName);
						logger.trace("Stream del archivo a guardar: " + stream);
						logger.trace("Content type del archivo a guardar: " + contentType);
						logger.trace("Tamaño del archivo a guardar: " + size);
					}

					// FIXME: El size de un UploadedFile es en long, mientras
					// que RealFile espera un int.
					realFile = fileManager.createWithNullOwner(fileName, stream, contentType, size);
				} catch (FileTemporarilyUnavailableException e) {
					throw new MessageFilesException(e);
				}

				if (realFile != null) {
					sentMessage.addFile(realFile);
				}
			}
		}

		for (ContainedFile containedFile : containedFiles) {
			if (containedFile != null) {
				long newFileId;
				try {
					newFileId = fileManager.copyWithNullOwner(containedFile.getFileId());
					sentMessage.addFile(newFileId);
				} catch (Exception e) {
					throw new MessageFilesException(e);
				}
			}
		}

		if (messageAction == MessageAction.REPLY) {
			logger.trace("Por responder al mensaje: {}", originalMessage.toString());
			messageManager.replyMessage(originalMessage.getId(), sentMessage, currentUser, destinataries);
		} else {
			messageManager.sendMessage(sentMessage, currentUser, destinataries);
		}
	}
}
