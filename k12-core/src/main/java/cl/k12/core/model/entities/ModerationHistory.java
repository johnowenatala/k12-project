package cl.k12.core.model.entities;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import cl.k12.core.model.ModerationAction;

@Entity
public class ModerationHistory {

	@Id
	@GeneratedValue
	private long id;
	
	@ManyToOne(fetch=FetchType.LAZY,optional=false)
	private User user;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable=false)
	private ModerationAction action;
	
	@Basic(optional=true)
	private String message;
	
	@Temporal(TemporalType.TIMESTAMP)
	private Date datetime;

	public ModerationHistory() {
		this.datetime = new Date();
	}
	
	public ModerationHistory(User user, ModerationAction action, String message) {
		this();
		this.user = user;
		this.action = action;
		this.message = message;
	}
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public ModerationAction getAction() {
		return action;
	}

	public void setAction(ModerationAction action) {
		this.action = action;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public Date getDatetime() {
		return datetime;
	}

	public void setDatetime(Date datetime) {
		this.datetime = datetime;
	}
	
	
}
