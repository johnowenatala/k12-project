package cl.k12.core.services;

import java.util.List;
import java.util.Set;

import org.apache.tapestry5.hibernate.annotations.CommitAfter;

import cl.k12.core.model.MessageBoxType;
import cl.k12.core.model.entities.Message;
import cl.k12.core.model.entities.User;

public interface MessageManager {

	@CommitAfter
	public void sendMessage(Message message, User sender, Set<User> users);

	@CommitAfter
	public void markMessageAsReadByUser(Message message, User user);

	@CommitAfter
	public void deleteMessageFromMessagesBox(Message message, User user, MessageBoxType messageBoxType);

	public List<Message> getMessagesFor(User user);

	public List<Message> getReadMessagesFor(User user);

	public List<Message> getUnreadMessagesFor(User user);

	public List<Message> getSentMessagesFrom(User user);

	public int countMessagesFor(User user);

	public int countNewMessagesFor(User user);

	public int countSentMessagesFrom(User user);

	public boolean isReadByUser(Message message, User user);
	
	public boolean isMessageWithAttachments(Message message);

	@CommitAfter
	public void replyMessage(long originalMessageId, Message sentMessage, User currentUser, Set<User> destinataries);

	public Message getMessage(long originalMessageId);

}
