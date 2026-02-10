package cl.k12.core.model.dao.impl;

import java.util.List;

import org.chenillekit.hibernate.utils.QueryParameter;
import org.hibernate.Query;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.model.dao.MessageDAO;
import cl.k12.core.model.entities.Message;
import cl.k12.core.model.entities.User;

public final class MessageHibernateDAO extends AbstractHibernateDAO<Message, Long> implements MessageDAO {

	public MessageHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	@Override
	public int countMessagesFor(User user) {
		int messageCount;

		String queryString = "select count(message) from MessageBox as messageBox, Message  as message "
				+ " where messageBox.owner = :user "
				+ " and message in indices(messageBox.inbox)";

		Query q = this.session.createQuery(queryString);
		q.setParameter("user", user);

		messageCount = getMessageCount(q);

		return messageCount;

	}

	@Override
	public int countNewMessagesFor(User user) {
		int messageCount;

		String queryString = "select count(message) from MessageBox as messageBox, Message as message "
				+ " where messageBox.owner = :user "
				+ " and message in indices(messageBox.inbox) "
				+ " and messageBox.inbox[message] = :read";

		Query q = this.session.createQuery(queryString);
		q.setParameter("user", user);
		q.setParameter("read", Boolean.FALSE);

		messageCount = getMessageCount(q);

		return messageCount;
	}

	@Override
	public int countSentMessagesFrom(User user) {
		int messageCount;

		String queryString = "select count(message) from MessageBox messageBox, Message as message "
				+ " where message in elements(messageBox.sent) "
				+ " and messageBox.owner = :user";

		Query q = this.session.createQuery(queryString);
		q.setParameter("user", user);

		messageCount = getMessageCount(q);

		return messageCount;
	}

	@Override
	public List<Message> getMessagesFor(User user) {
		String query = "select message from MessageBox as messageBox, Message as message "
				+ " where messageBox.owner = :user "
				+ " and message in indices(messageBox.inbox)";

		List<Message> messages = findByQuery(query, new QueryParameter("user", user));

		return messages;
	}

	@Override
	public List<Message> getUnreadMessagesFor(User user) {

		String query = "select message from MessageBox as messageBox, Message as message "
				+ " where messageBox.owner = :user "
				+ " and message in indices(messageBox.inbox) "
				+ " and messageBox.inbox[message] = :read ";

		List<Message> messages = findByQuery(query, new QueryParameter("user", user), new QueryParameter("read",
				Boolean.FALSE));

		return messages;

	}

	@Override
	public List<Message> getReadMessagesFor(User user) {
		String query = "select message from MessageBox as messageBox, Message as message "
				+ " where messageBox.owner = :user "
				+ " and message in indices(messageBox.inbox) "
				+ " and messageBox.inbox[message] = :read ";

		List<Message> messages = findByQuery(query, new QueryParameter("user", user), new QueryParameter("read",
				Boolean.TRUE));

		return messages;
	}

	@Override
	public List<Message> getSentMessagesFrom(User user) {
		String query = "select message from MessageBox as messageBox, Message as message "
				+ " where messageBox.owner = :user "
				+ " and message in elements(messageBox.sent) ";

		List<Message> messages = findByQuery(query, new QueryParameter("user", user));

		return messages;
	}

	/*
	 * Utility Methods
	 */

	private int getMessageCount(Query q) {
		int messageCount;
		Long count = (Long) q.uniqueResult();

		if (count == null) {
			messageCount = 0;
		} else {
			messageCount = count.intValue();
		}
		return messageCount;
	}
}
