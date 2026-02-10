package cl.k12.core.pages.messages;

import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.EventContext;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.slf4j.Logger;

import cl.k12.core.model.MessageAction;
import cl.k12.core.model.MessageBoxType;
import cl.k12.core.model.MessageRow;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.Message;
import cl.k12.core.model.entities.User;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.MessageManager;

@Import( library = {"${core.js}/core.js","${core.js}/messages.js"} )
public class ListMessages {

	/**
	 * 
	 */
	private static final String EVENT_REFRESH = "refresh";

	/**
	 * La cantidad de segundos que pasan entre que se revisa de nuevo si hay mensajes.
	 */
	private static final int MESSAGES_LIST_REFRESH_INTERVAL = 10;

	private MessageAction action;

	@Inject
	private ComponentResources componentResources;

	@Inject
	private UserSessionState userSessionState;

	@Inject
	private MessageManager messageManager;

	@Property
	private MessageBoxType messageBoxType;

	private List<MessageRow> messageRows;

	private MessageRow messageRow;
	
	@InjectComponent
	private Zone messageList;
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private PageRenderLinkSource pageRenderLinkSource;

	@Inject
	private Logger logger;
	
	private List<User> partialDestinataries;

	private boolean needsElipsis;

	@Property
	private User destinatary;

	@SuppressWarnings("unused")
	@Property
	private ValueEncoder<MessageRow> messageRowEncoder = new ValueEncoder<MessageRow>() {

		@Override
		public MessageRow toValue(String clientValue) {
			try {
				Long key = Long.parseLong(clientValue);
				for (MessageRow messageRow : messageRows) {
					if (messageRow.getMessage().getId() == key) {
						return messageRow;
					}
				}
			} catch (NumberFormatException e) {
			}
			return null;
		}

		@Override
		public String toClient(MessageRow value) {
			return Long.toString(value.getMessage().getId()); 
		}
	};

	/*
	 * Event handling
	 */

	@Log
	String onPassivate() {
		if (messageBoxType != null) {
			logger.trace("messageBoxType es distinto de null, es " + messageBoxType.name());
			return messageBoxType.name();
		} else {
			logger.trace("messageBoxType es null");
			return MessageBoxType.INBOX.name();
		}
	}

	@Log
	Object onActivate(EventContext context) {
		if (!isValidUser()) {
			logger.trace("El usuario no estaba autentificado.");
			return cl.k12.core.pages.ViewCore.class;
		}

		String mailboxString = null;

		messageBoxType = null;
		try {
			mailboxString = context.get(String.class, 0);
			messageBoxType = MessageBoxType.valueOf(mailboxString);
		} catch (IllegalArgumentException e) {
			logger.trace("En el catch porque recibio algo que no estaba en el enum.");
			messageBoxType = MessageBoxType.INBOX;
		} catch (RuntimeException e) {
			logger.trace("En el catch porque no venia el nombre del enum en el contexto.");
			messageBoxType = MessageBoxType.INBOX;
		}

		List<Message> messages = getMessageList();
		List<MessageRow> messageRows = new ArrayList<MessageRow>(messages.size());

		for (Message message : messages) {
			MessageRow messageRow = new MessageRow(message, false);
			messageRows.add(messageRow);
		}

		this.messageRows = messageRows;

		return null;
	}

	void afterRender() {
		javaScriptSupport.addScript("K12.ListMessages.gotoMessageURL = \"%s\";", getViewMessageURL());
		javaScriptSupport.addScript("K12.ListMessages.refreshEventURL = \"%s\";", componentResources.createEventLink(EVENT_REFRESH).toURI());
		javaScriptSupport.addScript("K12.ListMessages.messageList = \"%s\";", messageList.getClientId());
		javaScriptSupport.addScript("K12.ListMessages.setupUpdateInterval(%d)", MESSAGES_LIST_REFRESH_INTERVAL);
	}
	
	Object onRefresh() {
		// actualizamos la cantidad de mensajes en los tabs inbox y unread (que son los unicos que podrian cambiar sin acción del usuario)
		String script = "K12.ListMessages.updateMessageCount('" + MessageBoxType.INBOX + "', " + getMessageBoxCount(MessageBoxType.INBOX) + "); " +
				"K12.ListMessages.updateMessageCount('" + MessageBoxType.INBOX_UNREAD + "', " + getMessageBoxCount(MessageBoxType.INBOX_UNREAD) + ");";
		// y retornamos la lista completa de mensajes
		return new RenderDecorator(messageList.getBody()).addScript(script);
	}

	void onSelectedFromCreateMessageButton() {
		this.action = MessageAction.CREATE;
	}

	void onSelectedFromDeleteMessageButton() {
		this.action = MessageAction.MULTIDELETE;
	}

	Object onSubmitFromMessagesActions() {
		if (this.action == MessageAction.CREATE) {
			return WriteMessages.class;
		} else if (this.action == MessageAction.MULTIDELETE) {
			deleteMultipleMessages();
			return null;
		}
		return null;
	}

	public String getPageName() {
		return componentResources.getPageName();
	}

	public boolean isInbox() {
		return messageBoxType != MessageBoxType.SENT;
	}

	public List<MessageRow> getMessageRows() {
		return this.messageRows;
	}

	public void setMessageRows(List<MessageRow> messageRows) {
		this.messageRows = messageRows;
	}

	public MessageRow getMessageRow() {
		return messageRow;
	}

	public void setMessageRow(MessageRow messageRow) {
		this.messageRow = messageRow;
	}

	public List<User> getPartialMessageDestinataries() {
		needsElipsis = false;
		Set<User> destinataries = this.messageRow.getMessage().getDestinataries();
		partialDestinataries = new ArrayList<User>();
		Iterator<User> destIter = destinataries.iterator();
		while(destIter.hasNext() && partialDestinataries.size() < 3) {
			partialDestinataries.add(destIter.next());
		}
		if(destIter.hasNext()) {
			needsElipsis = true;
		}
		return partialDestinataries;
	}
	
	public String getPartialDestinatariesSeparator() {
		if(!destinatary.equals(partialDestinataries.get(partialDestinataries.size() - 1))) {
			return ", ";
		}
		return "";
	}
	
	public String getElipsis() {
		return needsElipsis? ", ..." : "";
	}

	public boolean isMessageChecked() {
		return messageRow.isChecked();
	}

	public void setMessageChecked(boolean checked) {
		this.messageRow.setChecked(checked);
	}

	public String getMessageClass() {
		String rowCSSClass = "post";

		if (!isInbox()) {
			return rowCSSClass;
		}

		if (!messageManager.isReadByUser(messageRow.getMessage(), userSessionState.getCurrentUser())) {
			rowCSSClass = "new";
		}

		return rowCSSClass;
	}

	public String getMessageIconClass() {
		String iconCSSClass = "readMessage";

		if (!isInbox()) {
			return iconCSSClass;
		}

		if (!messageManager.isReadByUser(messageRow.getMessage(), userSessionState.getCurrentUser())) {
			iconCSSClass = "newMessage";
		}

		return iconCSSClass;
	}

	public Format getDateFormat() {
		return new SimpleDateFormat("d/MMM/y h:mm a");
	}

	public Date getMessageDate() {
		return messageRow.getMessage().getSentAt();
	}

	public Object[] getViewContext() {
		Object returnValues[] = new Object[2];
		returnValues[0] = messageBoxType;
		returnValues[1] = messageRow.getMessage();
		return returnValues;
	}

	public String getMessageViewAction() {
		String action = String.format("K12.ListMessages.gotoMessage(\"%s\",%d);return false;", messageBoxType.name(),
				messageRow.getMessage().getId());
	
		return action;
	}

	public boolean isMessageWithAttachments() {
		return messageManager.isMessageWithAttachments(messageRow.getMessage());
	}

	public String getMessageAttachmentsNames() {
		// TODO: Este método tiene que retornar los nombres de los archivos adjuntos mensaje. Por mientras, no hace nada.
		return "";
	}

	private int getMessageBoxCount(MessageBoxType messageBoxType) {
		User user = userSessionState.getCurrentUser();
		switch (messageBoxType) {
		case INBOX:
			return messageManager.countMessagesFor(user);
		case INBOX_READ:
			return messageManager.countMessagesFor(user) - messageManager.countNewMessagesFor(user);
		case INBOX_UNREAD:
			return messageManager.countNewMessagesFor(user);
		case SENT:
			return messageManager.countSentMessagesFrom(user);
		default:
			return 0;
		}
	}
	
	private String getViewMessageURL() {
		String viewMessagePageURI = pageRenderLinkSource.createPageRenderLinkWithContext(ViewMessages.class)
				.toURI();
		return viewMessagePageURI;
	}

	private void deleteMultipleMessages() {
		for (MessageRow messageRow : messageRows) {
			if (messageRow != null && messageRow.isChecked()) {
				messageManager.deleteMessageFromMessagesBox(messageRow.getMessage(), userSessionState.getCurrentUser(), this.messageBoxType);
			}
		}
	}

	private boolean isValidUser() {
		if (userSessionState.isLoggedIn()) {
			return true;
		} else {
			return false;
		}
	
	}

	private List<Message> getMessageList() {
		User currentUser = userSessionState.getCurrentUser();
		switch (messageBoxType) {
		case INBOX:
			return messageManager.getMessagesFor(currentUser);
		case INBOX_READ:
			return messageManager.getReadMessagesFor(currentUser);
		case INBOX_UNREAD:
			return messageManager.getUnreadMessagesFor(currentUser);
		case SENT:
			return messageManager.getSentMessagesFrom(currentUser);
		default:
			return null;
		}
	}

}
