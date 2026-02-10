package cl.k12.core.model.entities;

import java.util.regex.Pattern;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.apache.commons.lang.StringEscapeUtils;
import org.apache.tapestry5.beaneditor.Validate;

@Entity
public class Comment extends AbstractTimestampEntity {
	
	private static final int BODY_MAX_LENGTH = 5000;
	
	/**
	 * BODY_MAX_LENGTH * 1.1
	 */
	private static final int CLEAN_BODY_MAX_LENGTH = 5500;

	private static final Pattern LINE_BREAK_PATTERN = Pattern.compile("((\\r\\n)|\\r|\\n)", Pattern.MULTILINE);

	@Id
	@GeneratedValue
	private long id;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private CommentsContainer container;
	
	@Column(nullable=false, length=BODY_MAX_LENGTH)
	@Validate("required, maxLength=" + BODY_MAX_LENGTH)
	private String body;
	
	@Column(length=CLEAN_BODY_MAX_LENGTH)
	private String cleanBody;
	
	@ManyToOne(fetch=FetchType.EAGER, optional=false)
	private Person author;
	
	private Boolean spam;

	@Column(length = 255)
	@Transient
	private String userAgent;

	@Column(length = 40)
	@Transient
	private String userIp;
	
	@Column(length = 255)
	@Transient
	private String referer;
	
	public long getId() {
		return id;
	}

	public String getBody() {
		return body;
	}

	public void setBody(String body) {
		this.body = body;
		cleanBody = cleanBody();
		if (cleanBody.length() > CLEAN_BODY_MAX_LENGTH) {
			cleanBody = null;
		}
	}
	
	/**
	 * @return the cleanBody
	 */
	public String getCleanBody() {
		return cleanBody != null ? cleanBody : cleanBody();
	}
	
	public Person getAuthor() {
		return author;
	}

	public void setAuthor(Person author) {
		this.author = author;
	}
	
	public CommentsContainer getContainer() {
		return container;
	}
	
	public void setContainer(CommentsContainer container) {
		this.container = container;
	}
	
	public boolean isSpam() {
		return Boolean.TRUE.equals(spam);
	}
	
	public void setSpam(boolean spam) {
		this.spam = spam ? Boolean.TRUE : null;
	}

	/**
	 * @return the referer
	 */
	public String getReferer() {
		return referer;
	}

	/**
	 * @param referer the referer to set
	 */
	public void setReferer(String referer) {
		this.referer = referer;
	}

	/**
	 * @return the userAgent
	 */
	public String getUserAgent() {
		return userAgent;
	}

	/**
	 * @param userAgent the userAgent to set
	 */
	public void setUserAgent(String userAgent) {
		this.userAgent = userAgent;
	}

	/**
	 * @return the userIp
	 */
	public String getUserIp() {
		return userIp;
	}

	/**
	 * @param userIp the userIp to set
	 */
	public void setUserIp(String userIp) {
		this.userIp = userIp;
	}

	private String cleanBody() {
		return LINE_BREAK_PATTERN.matcher(StringEscapeUtils.escapeXml(body)).replaceAll("<br />");
	}
	
	
}
