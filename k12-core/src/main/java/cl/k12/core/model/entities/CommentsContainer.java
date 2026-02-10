package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.persistence.UniqueConstraint;

import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;

import cl.k12.core.model.Commentable;
import cl.k12.core.model.CommentsState;

@Entity
@Table(uniqueConstraints={@UniqueConstraint(name="", columnNames={"targetId", "targetType"})})
public class CommentsContainer {
	
	@Id
	@GeneratedValue
	private long id;

	@Basic(optional=false)
	private String targetType;
	
	@Basic(optional=false)
	private long targetId;

//	private boolean active = true;
//	
//	private boolean showComments = true;
//	
//	private boolean allowAnonymous = true;
	
	@Basic(optional=false)
	@Enumerated(EnumType.ORDINAL)
	private CommentsState state;
	
	@OneToMany(fetch=FetchType.LAZY, mappedBy="container")
	@Cascade({CascadeType.ALL})
	@OrderBy("createdAt ASC")
	private List<Comment> comments = new ArrayList<Comment>();
	
	public long getId() {
		return id;
	}
	
	public String getTargetType() {
		return targetType;
	}
	
	public void setTargetType(String targetType) {
		this.targetType = targetType;
	}
	
	public long getTargetId() {
		return targetId;
	}
	
	public void setTargetId(long targetId) {
		this.targetId = targetId;
	}
	
	@Transient
	public void setTarget(Commentable commentable) {
		targetId = commentable.getId();
		targetType = commentable.getCommentableClass().getCanonicalName();
	}
	
	public void setState(CommentsState state) {
		this.state = state;
	}
	
	public CommentsState getState() {
		return state;
	}
	
	/**
	 * @return
	 */
	public boolean isActive() {
		return state == CommentsState.ACTIVE || state == CommentsState.ANONYMOUS;
	}
	
	public boolean isHidden() {
		return state == CommentsState.HIDDEN;
	}
	
	/**
	 * @return
	 */
	public boolean isAllowAnonymous() {
		return state == CommentsState.ANONYMOUS;
	}

	/**
	 * TODO: cambiar el uso de este metodo por {@link #setState(CommentsState)}
	 * @param active
	 * @deprecated
	 */
	@Deprecated
	public void setActive(boolean active) {
		this.state = active ? CommentsState.ACTIVE : CommentsState.CLOSED;
	}

	/**
	 * TODO: cambiar el uso de este metodo por {@link #getState()}
	 * @return
	 * @deprecated  
	 */
	@Deprecated
	public boolean isShowComments() {
		return state != CommentsState.HIDDEN;
	}

	/**
	 * TODO: cambiar el uso de este metodo por {@link #setState(CommentsState)}
	 * @param showComments
	 * @deprecated
	 */
	@Deprecated
	public void setShowComments(boolean showComments) {
		this.state = showComments ? CommentsState.CLOSED : CommentsState.HIDDEN;
	}
	
	/**
	 * TODO: cambiar el uso de este metodo por {@link #setState(CommentsState)}
	 * @param allowAnonymous
	 * @deprecated
	 */
	@Deprecated
	public void setAllowAnonymous(boolean allowAnonymous) {
		this.state = allowAnonymous ? CommentsState.ANONYMOUS : CommentsState.ACTIVE;
	}

	public List<Comment> getComments() {
		return comments;
	}
	
	public void addComment(Comment comment) {
		comments.add(comment);
		comment.setContainer(this);
	}

}
