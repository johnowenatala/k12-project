package cl.k12.core.model.entities;

import java.util.Date;
import java.util.Set;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Notification<T> {

	public static final int maxMessageSize = 4096;
	public static final int maxSubjectSize = 256;

	@Id
	@GeneratedValue
	private long id;
	
	@Basic(optional=false)
	@Column(length = maxSubjectSize)
	private String subject;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	private User from;

	@Basic(optional = false)
	@Column(length = maxMessageSize)
	private String message;

	@Temporal(TemporalType.TIMESTAMP)
	private Date sentAt;

	public abstract void setDestinataries(Set<T> destinataries);

	public abstract Set<T> getDestinataries();

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String getSubject() {
		return subject;
	}

	public User getFrom() {
		return from;
	}

	public void setFrom(User from) {
		this.from = from;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Date getSentAt() {
		return sentAt;
	}

	public void setSentAt(Date sentAt) {
		this.sentAt = sentAt;
	}
}
