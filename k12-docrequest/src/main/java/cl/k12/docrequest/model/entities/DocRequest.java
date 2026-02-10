package cl.k12.docrequest.model.entities;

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

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.User;
import cl.k12.docrequest.model.RequestState;

@Entity
public class DocRequest {

	@Id
	@GeneratedValue
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private User owner;
	
	/**
	 * El {@link Site} desde donde se genera el {@link DocRequest}.
	 */
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Site site;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private DocRequestType docRequestType;

	@Basic(fetch = FetchType.LAZY, optional = true)
	@Column(length = 1024)
	private String documentComment;

	@Temporal(TemporalType.TIMESTAMP)
	private Date requestDate;

	@Basic
	@Enumerated(EnumType.STRING)
	private RequestState requestState;
	
	@Basic(fetch = FetchType.LAZY, optional = true)
	@Column(length = 1024)
	private String commentToUser;

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
	private User lastChangedBy;

	@Temporal(TemporalType.TIMESTAMP)
	private Date lastChangeDate;

	public String getDocumentComment() {
		return documentComment;
	}

	public Long getId() {
		return id;
	}

	public User getLastChange() {
		return lastChangedBy;
	}

	public Date getLastChangeDate() {
		return lastChangeDate;
	}

	public User getOwner() {
		return owner;
	}

	public Date getRequestDate() {
		return requestDate;
	}

	public RequestState getRequestState() {
		return requestState;
	}

	public void setDocumentComment(String documentComment) {
		this.documentComment = documentComment;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setLastChange(User lastChange) {
		this.lastChangedBy = lastChange;
	}

	public void setLastChangeDate(Date lastChangeDate) {
		this.lastChangeDate = lastChangeDate;
	}

	public void setOwner(User owner) {
		this.owner = owner;
	}

	public void setRequestDate(Date requestDate) {
		this.requestDate = requestDate;
	}

	public void setRequestState(RequestState requestState) {
		this.requestState = requestState;
	}

	public void setCommentToUser(String rejectionMotive) {
		this.commentToUser = rejectionMotive;
	}

	public String getCommentToUser() {
		return commentToUser;
	}

	public void setSite(Site site) {
		this.site = site;
	}

	public Site getSite() {
		return site;
	}

	public void setDocRequestType(DocRequestType docRequestType) {
		this.docRequestType = docRequestType;
	}

	public DocRequestType getDocRequestType() {
		return docRequestType;
	}

}
