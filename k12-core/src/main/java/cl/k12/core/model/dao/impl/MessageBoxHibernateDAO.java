package cl.k12.core.model.dao.impl;

import java.util.List;

import org.hibernate.Query;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.MessageBoxDAO;
import cl.k12.core.model.entities.Message;
import cl.k12.core.model.entities.MessageBox;
import cl.k12.core.model.entities.User;

public final class MessageBoxHibernateDAO extends AbstractHibernateDAO<MessageBox, Long> implements MessageBoxDAO {

	public MessageBoxHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	@Override
	public MessageBox getMessageBoxFor(User user) {

		String queryString = "from MessageBox as messageBox " + " where messageBox.owner = :user ";

		Query q = this.session.createQuery(queryString);
		q.setParameter("user", user);

		MessageBox userMessageBox = (MessageBox) q.uniqueResult();

		if (userMessageBox == null) {
			userMessageBox = createMessageBox(user);
		}

		return userMessageBox;
	}

	@SuppressWarnings("unchecked")
	@Override
	public List<MessageBox> getMessageBoxesContaining(Message message) {
		String queryString = "FROM MessageBox messageBox WHERE :message IN elements(messageBox.sent) OR :message IN indices(messageBox.inbox)";

		Query q = session.createQuery(queryString);
		q.setParameter("message", message);
		return q.list();
	}

	@Override
	public Long getMessageBoxesCountContaining(Message message) {
		String queryString = "SELECT count(messageBox) FROM MessageBox messageBox WHERE :message IN elements(messageBox.sent) OR :message IN indices(messageBox.inbox)";
		Query q = session.createQuery(queryString);
		q.setParameter("message", message);
		Object value = q.uniqueResult();
		return (Long) value;
	}

	private MessageBox createMessageBox(User user) {
		MessageBox userMessageBox;
		userMessageBox = new MessageBox();
		userMessageBox.setOwner(user);
		return userMessageBox;
	}

}
