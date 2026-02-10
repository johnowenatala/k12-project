package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.MapKeyJoinColumn;
import javax.persistence.OneToOne;

@Entity
public class MessageBox {

	@Id
	@GeneratedValue
	private long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false, cascade = { CascadeType.PERSIST, CascadeType.REFRESH })
	private User owner;

	@ElementCollection(fetch=FetchType.LAZY)
	@JoinTable(name = "MessageBoxInbox", joinColumns = @JoinColumn(name = "messagebox"))
	@MapKeyJoinColumn(name="message")
	@Column(name = "readed")
	private Map<Message, Boolean> inbox = new HashMap<Message, Boolean>();

	@ManyToMany(fetch=FetchType.LAZY)
	@JoinTable(name = "MessageBoxSentMessage", joinColumns = @JoinColumn(name = "messagebox"))
	private Collection<Message> sent = new ArrayList<Message>();

	public long getId() {
		return id;
	}

	public User getOwner() {
		return owner;
	}

	public Map<Message, Boolean> getInbox() {
		return inbox;
	}

	public Collection<Message> getSent() {
		return sent;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setOwner(User owner) {
		this.owner = owner;
	}

	public void setInbox(Map<Message, Boolean> inbox) {
		this.inbox = inbox;
	}

	public void setSent(Collection<Message> sent) {
		this.sent = sent;
	}

	public void addSent(Message sentMessage) {
		this.sent.add(sentMessage);
	}

	public void addReceived(Message receivedMessage) {
		this.inbox.put(receivedMessage, Boolean.FALSE);
	}

	public void deleteSent(Message sentMessage) {
		this.sent.remove(sentMessage);
	}

	public void deleteReceived(Message receivedMessage) {
		this.inbox.remove(receivedMessage);
	}

	public boolean isRead(Message message) {
		Boolean readStatus = this.inbox.get(message);
		return readStatus.booleanValue();
	}

	public void setRead(Message message) {
		this.inbox.put(message, Boolean.TRUE);
	}

	public void setUnread(Message message) {
		this.inbox.put(message, Boolean.FALSE);
	}
}