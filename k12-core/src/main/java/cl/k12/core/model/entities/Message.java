package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.Transient;

import cl.k12.core.model.RealFile;

@Entity
public class Message {

	public static final int bodyMaxLength = 4096;

	public static final char usernameHostnameSeparator = ':';

	public static int getBodyMaxLength() {
		return bodyMaxLength;
	}

	@Id
	@GeneratedValue
	private long id;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	private User from;

	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "MessageDestinataries")
	private Set<User> destinataries = new HashSet<User>();

	@Temporal(TemporalType.TIMESTAMP)
	private Date sentAt;

	@Basic(optional = false)
	private String subject;

	@Column(length = bodyMaxLength)
	private String body;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	private Message replyOf;

	@ElementCollection(fetch = FetchType.LAZY)
	@JoinTable(name = "MessageFiles", joinColumns = { @JoinColumn(name = "message_id") })
	@Column(name = "file_id", nullable = false)
	private List<Long> fileIds = new ArrayList<Long>();

	public void addDestinatary(User destinatary) {
		this.destinataries.add(destinatary);
	}

	public String getBody() {
		return body;
	}

	public Set<User> getDestinataries() {
		return destinataries;
	}

	public User getFrom() {
		return from;
	}

	public long getId() {
		return id;
	}

	public Message getReplyOf() {
		return replyOf;
	}

	public Date getSentAt() {
		return sentAt;
	}

	public String getSubject() {
		return subject;
	}

	public void setBody(String body) {
		this.body = body;
	}

	public void setDestinataries(Set<User> destinataries) {
		this.destinataries = destinataries;
	}

	public void setFrom(User from) {
		this.from = from;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setReplyOf(Message replyOf) {
		this.replyOf = replyOf;
	}

	public void setSentAt(Date sentAt) {
		this.sentAt = sentAt;
	}

	public void setSubject(String subject) {
		this.subject = subject;
	}

	public String toString() {
		return this.id + ":" + this.subject;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + (int) (id ^ (id >>> 32));
		return result;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (!(obj instanceof Message))
			return false;
		Message other = getClass().cast(obj);
		if (this.id == 0 || other.id == 0 || id != other.id)
			return false;
		return true;
	}

	@Transient
	public boolean isRelatedToUser(User user) {
		if (getDestinataries().contains(user) || getFrom().getId() == user.getId()) {
			return true;
		}
		return false;
	}

	public void addFile(Long fileId) {
		this.fileIds.add(fileId);
	}

	public void addFile(RealFile file) {
		this.fileIds.add(file.getId());
	}
	
	public List<Long> getFileIds() {
		return this.fileIds;
	}

}
