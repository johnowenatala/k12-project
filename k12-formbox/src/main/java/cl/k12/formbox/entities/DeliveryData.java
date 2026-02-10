package cl.k12.formbox.entities;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;

import cl.k12.core.model.entities.AnonymousUser;
import cl.k12.core.model.entities.User;
import cl.k12.file.entities.EmbeddedFile;

@Entity
public class DeliveryData {

	@GeneratedValue
	@Id
	private long id;

	@ManyToOne
	private User user;

	@Basic(optional = true)
	@Lob
	private String observations;
	
	@ManyToOne(optional=true)
	@Cascade({CascadeType.SAVE_UPDATE})
	private AnonymousUser anonymousUser;

	@OneToOne
	@Basic(optional = false)
	@Cascade(value = { CascadeType.ALL })
	private EmbeddedFile file;

	@Temporal(TemporalType.TIMESTAMP)
	private Date deliveredAt;
	
	@Basic(optional = false)
	private boolean feedbackSent;

	public Date getDeliveredAt() {
		return deliveredAt;
	}

	public EmbeddedFile getFile() {
		return file;
	}

	public long getId() {
		return id;
	}

	public String getObservations() {
		return observations;
	}

	public User getUser() {
		return user;
	}

	public void setDeliveredAt(Date deliveredAt) {
		this.deliveredAt = deliveredAt;
	}

	public void setFile(EmbeddedFile file) {
		this.file = file;
	}

	public void setId(long id) {
		this.id = id;
	}

	public void setObservations(String observations) {
		this.observations = observations;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public void setAnonymousUser(AnonymousUser anonymousUser) {
		this.anonymousUser = anonymousUser;
	}

	public AnonymousUser getAnonymousUser() {
		return anonymousUser;
	}
	
	/**
	 * @return the feedbackSent
	 */
	public boolean isFeedbackSent() {
		return feedbackSent;
	}
	
	/**
	 * @param feedbackSent the feedbackSent to set
	 */
	public void setFeedbackSent(boolean feedbackSent) {
		this.feedbackSent = feedbackSent;
	}
}
