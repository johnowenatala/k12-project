package cl.k12.quiz.model.entities;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Inheritance;
import javax.persistence.InheritanceType;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

import org.apache.tapestry5.beaneditor.Validate;

import cl.k12.core.model.entities.SimpleTextEmbeddedResourceContainer;
import cl.k12.core.model.entities.User;
import cl.k12.quiz.model.QuestionComplexity;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Question {

	@Id
	@GeneratedValue
	private long id;

	@OneToOne(optional = false, cascade = CascadeType.ALL)
	private SimpleTextEmbeddedResourceContainer container = new SimpleTextEmbeddedResourceContainer();

	@Column(length=200,nullable=false)
	private String plainText;
	
	@ManyToOne(optional = false)
	@Validate("required")
	private Content content;
	
	@Enumerated(EnumType.STRING)
	@Basic(optional = false)
	@Validate("required")
	private QuestionComplexity complexity = QuestionComplexity.INTERMEDIATE;

	/**
	 * Indica que esta pregunta no podrá ser modificada
	 */
	@Column(nullable = false)
	private boolean closed;

	@ManyToOne(optional = false)
	private User author;

	@Column(nullable = false, updatable = false)
	private Date createdAt;

	@Column(nullable = false)
	private Date lastModified;

	public long getId() {
		return id;
	}

	public SimpleTextEmbeddedResourceContainer getContainer() {
		return container;
	}
	/**
	 * @return the plainText
	 */
	public String getPlainText() {
		return plainText;
	}
	/**
	 * @param plainText the plainText to set
	 */
	public void setPlainText(String plainText) {
		this.plainText = plainText;
	}

	/**
	 * @return the content
	 */
	public Content getContent() {
		return content;
	}

	/**
	 * @param content
	 *            the content to set
	 */
	public void setContent(Content content) {
		this.content = content;
	}
	
	/**
	 * @return the complexity
	 */
	public QuestionComplexity getComplexity() {
		return complexity;
	}
	
	/**
	 * @param complexity the complexity to set
	 */
	public void setComplexity(QuestionComplexity complexity) {
		this.complexity = complexity;
	}

	/**
	 * @return the closed
	 */
	public boolean isClosed() {
		return closed;
	}

	/**
	 * @param closed
	 *            the closed to set
	 */
	public void setClosed(boolean closed) {
		this.closed = closed;
	}
	
	/**
	 * @return the author
	 */
	public User getAuthor() {
		return author;
	}
	
	/**
	 * @param author the author to set
	 */
	public void setAuthor(User author) {
		this.author = author;
	}

	/**
	 * @return the createdAt
	 */
	public Date getCreatedAt() {
		return createdAt;
	}

	/**
	 * Sólo debiera usarse al momento de crear una nueva pregunta
	 * 
	 * @param createdAt
	 *            the createdAt to set
	 */
	public final void setCreatedAt(Date createdAt) {
		this.createdAt = createdAt;
	}

	/**
	 * @return the lastModified
	 */
	public Date getLastModified() {
		return lastModified != null ? lastModified : getCreatedAt();
	}

	/**
	 * @param lastModified
	 *            the lastModified to set
	 */
	public void setLastModified(Date lastModified) {
		this.lastModified = lastModified;
	}

}
