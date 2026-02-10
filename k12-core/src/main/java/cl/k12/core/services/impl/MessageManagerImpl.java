package cl.k12.core.services.impl;

import java.util.List;
import java.util.Set;

import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.model.MessageBoxType;
import cl.k12.core.model.dao.MessageBoxDAO;
import cl.k12.core.model.dao.MessageDAO;
import cl.k12.core.model.entities.Message;
import cl.k12.core.model.entities.MessageBox;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.FileManager;
import cl.k12.core.services.MessageManager;

public class MessageManagerImpl implements MessageManager {

	private DAOFactory daoFactory;
	private FileManager fileManager;

	public MessageManagerImpl(DAOFactory daoFactory, FileManager fileManager) {
		this.daoFactory = daoFactory;
		this.fileManager = fileManager;
	}

	@Override
	public void sendMessage(Message message, User sender, Set<User> users) {
		MessageBoxDAO messageBoxDAO = daoFactory.getMessageBoxDAO();
		MessageDAO messageDAO = daoFactory.getMessageDAO();

		for (User destinatary : users) {
			MessageBox userMessages = messageBoxDAO.getMessageBoxFor(destinatary);
			userMessages.addReceived(message);
			messageBoxDAO.doSave(userMessages);
		}

		MessageBox senderMessages = messageBoxDAO.getMessageBoxFor(sender);
		senderMessages.addSent(message);

		messageDAO.doSave(message);
		messageBoxDAO.doSave(senderMessages);
	}

	@Override
	public void markMessageAsReadByUser(Message message, User user) {
		MessageBoxDAO messageBoxDAO = daoFactory.getMessageBoxDAO();
		MessageBox messageBox = messageBoxDAO.getMessageBoxFor(user);

		messageBox.setRead(message);
	}

	@Override
	public void deleteMessageFromMessagesBox(Message message, User user, MessageBoxType messageBoxType) {
		MessageBoxDAO messageBoxDAO = daoFactory.getMessageBoxDAO();
		MessageBox messageBox = messageBoxDAO.getMessageBoxFor(user);

		if (messageBoxType == MessageBoxType.SENT) {
			messageBox.deleteSent(message);
		} else {
			messageBox.deleteReceived(message);
		}

		Long currentBoxesCount = messageBoxDAO.getMessageBoxesCountContaining(message);
		if (currentBoxesCount == 0) {
			daoFactory.flush();
			MessageDAO dao = daoFactory.getMessageDAO();
			List<Long> fileIds = message.getFileIds();
			for (Long fileId : fileIds) {
				try {
					fileManager.deleteWithNullOwner(fileId);
				} catch (AccessNotAllowedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}				
			}
			dao.doDelete(message);
		}
	}

	@Override
	public List<Message> getMessagesFor(User user) {
		MessageDAO messageDAO = daoFactory.getMessageDAO();
		return messageDAO.getMessagesFor(user);
	}

	@Override
	public List<Message> getReadMessagesFor(User user) {
		MessageDAO messageDAO = daoFactory.getMessageDAO();
		return messageDAO.getReadMessagesFor(user);
	}

	@Override
	public List<Message> getSentMessagesFrom(User user) {
		MessageDAO messageDAO = daoFactory.getMessageDAO();
		return messageDAO.getSentMessagesFrom(user);
	}

	@Override
	public List<Message> getUnreadMessagesFor(User user) {
		MessageDAO messageDAO = daoFactory.getMessageDAO();
		return messageDAO.getUnreadMessagesFor(user);
	}

	@Override
	public int countMessagesFor(User user) {
		MessageDAO messageDAO = daoFactory.getMessageDAO();
		return messageDAO.countMessagesFor(user);
	}

	@Override
	public int countNewMessagesFor(User user) {
		MessageDAO messageDAO = daoFactory.getMessageDAO();
		return messageDAO.countNewMessagesFor(user);
	}

	@Override
	public int countSentMessagesFrom(User user) {
		MessageDAO messageDAO = daoFactory.getMessageDAO();
		return messageDAO.countSentMessagesFrom(user);
	}

	@Override
	public boolean isReadByUser(Message message, User user) {
		MessageBoxDAO messageBoxDAO = daoFactory.getMessageBoxDAO();

		MessageBox messageBox = messageBoxDAO.getMessageBoxFor(user);

		return messageBox.isRead(message);
	}

	@Override
	public void replyMessage(long originalMessageId, Message message, User sender, Set<User> users) {
		MessageDAO messageDAO = daoFactory.getMessageDAO();
		Message orignalMessage = messageDAO.doRetrieve(originalMessageId, false);

		message.setReplyOf(orignalMessage);

		sendMessage(message, sender, users);
	}

	@Override
	public Message getMessage(long originalMessageId) {
		MessageDAO messageDAO = daoFactory.getMessageDAO();
		Message message = messageDAO.doRetrieve(originalMessageId, false);
		return message;
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.MessageManager#isMessageWithAttachments(cl.k12.core.model.entities.Message)
	 */
	@Override
	public boolean isMessageWithAttachments(Message message) {
		return message.getFileIds() != null && message.getFileIds().size() > 0 ? true : false;
	}

}
