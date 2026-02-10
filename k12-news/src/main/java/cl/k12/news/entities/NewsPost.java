package cl.k12.news.entities;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import cl.k12.core.model.Commentable;
import cl.k12.core.model.entities.SimpleTextEmbeddedResourceContainer;
import cl.k12.core.model.entities.User;
import cl.k12.news.model.PostStatus;

@Entity
public class NewsPost implements Commentable {
	
	@Id
	@GeneratedValue
	private long id;
	
	@Basic(optional=false)
	private String title;
	
	@OneToOne(optional=false,cascade=CascadeType.ALL)
	private SimpleTextEmbeddedResourceContainer content;
	
	@OneToOne(optional=true,cascade=CascadeType.ALL)
	private SimpleTextEmbeddedResourceContainer moreContent;
	
	@Enumerated(EnumType.ORDINAL)
	private PostStatus status = PostStatus.HIDDEN;
	
	@ManyToOne(optional=false)
	private News newsParent;
	
	@ManyToOne(optional=false)
	private User publishedBy;
	
	@Basic
	@Temporal(TemporalType.TIMESTAMP)
	private Date publishedDate;
	
	@Basic
	@Temporal(TemporalType.TIMESTAMP)
	private Date modifiedDate;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public SimpleTextEmbeddedResourceContainer getContent() {
		return content;
	}

	public void setContent(SimpleTextEmbeddedResourceContainer content) {
		this.content = content;
	}

	public SimpleTextEmbeddedResourceContainer getMoreContent() {
		return moreContent;
	}

	public void setMoreContent(SimpleTextEmbeddedResourceContainer moreContent) {
		this.moreContent = moreContent;
	}
	
	/**
	 * @return the status
	 */
	public PostStatus getStatus() {
		return status;
	}
	
	/**
	 * @param status the status to set
	 */
	public void setStatus(PostStatus status) {
		this.status = status;
	}

	public void setNewsParent(News newsParent) {
		this.newsParent = newsParent;
	}

	public News getNewsParent() {
		return newsParent;
	}

	public void setPublishedBy(User publishedBy) {
		this.publishedBy = publishedBy;
	}

	public User getPublishedBy() {
		return publishedBy;
	}

	public Date getPublishedDate() {
		return publishedDate;
	}

	public void setPublishedDate(Date publishedDate) {
		this.publishedDate = publishedDate;
	}

	public Date getModifiedDate() {
		return modifiedDate;
	}

	public void setModifiedDate(Date modifiedDate) {
		this.modifiedDate = modifiedDate;
	}

	public Class<?> getCommentableClass() {
		return NewsPost.class;
	}

	/**
	 * @return
	 */
	public boolean isPublished() {
		return status != PostStatus.HIDDEN;
	}
}
