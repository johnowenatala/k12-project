package cl.k12.core.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.model.MessageBoxType;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.MessageManager;
import cl.k12.core.services.UserManager;

public class MessagesLayout {

	@Parameter(allowNull = true, defaultPrefix = BindingConstants.LITERAL, required = false)
	private String title;

	@Parameter(allowNull = true, required = false)
	private MessageBoxType messagebox;

	@Inject
	private Messages messageCatalog;

	@Inject
	private UserManager userManager;

	@Inject
	private MessageManager messageManager;

	@Property
	private MessageBoxType currentMessageBox;

	public MessageBoxType[] getMessageBoxes() {
		return MessageBoxType.values();
	}

	public String getCurrentMessageBoxName() {
		if (messageCatalog.contains("U_" + currentMessageBox.name())) {
			return messageCatalog.get("U_" + currentMessageBox.name());
		}
		return messageCatalog.get(currentMessageBox.name());
	}

	public String getIsActiveMessageBox() {
		return currentMessageBox == messagebox ? "active" : "";
	}

	public int getCurrentMessageBoxCount() {
		User user = userManager.getCurrentUser();
		int messageCount;
		switch (currentMessageBox) {
		case INBOX:
			messageCount = messageManager.countMessagesFor(user);
			break;
		case INBOX_READ:
			messageCount = messageManager.countMessagesFor(user) - messageManager.countNewMessagesFor(user);
			break;
		case INBOX_UNREAD:
			messageCount = messageManager.countNewMessagesFor(user);
			break;
		case SENT:
			messageCount = messageManager.countSentMessagesFrom(user);
			break;
		default:
			messageCount = 0;
			break;
		}
		return messageCount;
	}

	public String getTitle() {
		if (title != null && !title.trim().isEmpty()) {
			return title;
		}
		if (messagebox != null) {
			return "Mensajes " + messageCatalog.get(messagebox.name());
		}
		return "Mensajes";
	}

	public MessageBoxType getMessageBoxType() {
		return messagebox;
	}

}
