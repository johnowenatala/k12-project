/**
 * $Id: EmailMessage.java 3226 2011-10-25 20:54:33Z john $
 */
package cl.k12.core.model.entities;

import java.util.Date;

import javax.mail.internet.AddressException;
import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import cl.k12.commons.mail.MailAccount;
import cl.k12.commons.mail.SimpleMessage;
import cl.k12.core.exceptions.MessageSizeExceededException;
import cl.k12.core.model.EmailMessageState;

/**
 * @author john
 * 
 * 
 */
@Entity
public class EmailMessage extends AbstractTimestampEntity {

	private static final String EMPTY = "";
	private static final int ADDRESS_LIST_MAX_LENGTH=1000;
	private static final int SUBJECT_MAX_LENGTH=255;
	private static final int CONTENT_MAX_LENGTH=15000;
	
	public static final short PRIORITY_HIGH = 4;
	public static final short PRIORITY_NORMAL = 3;
	public static final short PRIORITY_LOW = 2;
	public static final short PRIORITY_NONE = 1;
	
	@Id
	@GeneratedValue()
	private int id;
	
	@Basic(optional=false)
	private short priority = PRIORITY_HIGH;
	
	@Enumerated(EnumType.ORDINAL)
	private EmailMessageState state = EmailMessageState.CREATED;
	
	private String serverLock;
	
	@Temporal(TemporalType.TIMESTAMP)
	private Date lockExpirationTime;
	
	@Column(length=ADDRESS_LIST_MAX_LENGTH,nullable=false,name="`to`")
	private String to;
	@Column(length=ADDRESS_LIST_MAX_LENGTH,nullable=false)
	private String cc;
	@Column(length=ADDRESS_LIST_MAX_LENGTH,nullable=false)
	private String bcc;
	
	private String replyTo;
	
	@Column(length=SUBJECT_MAX_LENGTH,name="`subject`")
	private String subject;
	
	@Column(length=CONTENT_MAX_LENGTH,nullable=false)
	private String content;
	
	@Basic(optional=false)
	private boolean html;
	
	@Enumerated(EnumType.STRING)
	@Basic(optional=false)
	private MailAccount mailAccount;
	/**
	 * Constructor por defecto para hibernate
	 */
	public EmailMessage() {
	}
	/**
	 * Crea la entidad a partir de un SimpleMessage.
	 * Puede fallar si alguna lista de destinatarios es muy larga, si el subject es muy largo (lanza una excepcion con el
	 * "field" excedido especificado en ambos casos) o si el contenido es muy largo (no marca ningun campo).
	 * @param simpleMessage
	 * @throws MessageSizeExceededException si un campo o el contenido es muy largo
	 */
	private EmailMessage(SimpleMessage simpleMessage) throws MessageSizeExceededException {
		setTo(simpleMessage.getToAsString());
		setCc(simpleMessage.getCcAsString());
		setBcc(simpleMessage.getBccAsString());
		setReplyTo(simpleMessage.getReplyToAsString());
		setSubject(simpleMessage.getSubject());
		setContent(simpleMessage.getContent());
		setHtml(simpleMessage.getContentTypeValue() == SimpleMessage.MessageContentType.TEXT_HTML);
		this.onCreate();
	}
	
	/**
	 * Crea la entidad a partir de un SimpleMessage.
	 * Puede fallar si alguna lista de destinatarios es muy larga, si el subject es muy largo (lanza una excepcion con el
	 * "field" excedido especificado en ambos casos) o si el contenido es muy largo (no marca ningun campo).
	 * @param simpleMessage el mensaje de origen
	 * @param account la cuenta de correo asociada a su envío
	 * @throws MessageSizeExceededException si un campo o el contenido es muy largo
	 */
	public static EmailMessage build(SimpleMessage message, MailAccount account) throws MessageSizeExceededException {
		EmailMessage msg = new EmailMessage(message);
		msg.setMailAccount(account);
		return msg;
	}
	
	public SimpleMessage toSimpleMessage() throws AddressException {
		SimpleMessage message = new SimpleMessage();
		message.addTO(getTo());
		message.addCC(getCc());
		message.addBCC(getBcc());
		if (getReplyTo() != null) {
			message.setReplyTo(getReplyTo());
		}
		message.setSubject(getSubject());
		if (isHtml()) {
			message.setHTMLContent(getContent());
		} else {
			message.setContent(getContent());
		}
		return message;
	}
	
	/**
	 * @return the id
	 */
	public int getId() {
		return id;
	}
	
	/**
	 * @return the state
	 */
	public EmailMessageState getState() {
		return state != null ? state : EmailMessageState.getDefault();
	}
	/**
	 * @param state the state to set
	 */
	public void setState(EmailMessageState state) {
		this.state = state;
	}
	public short getPriority() {
		return priority;
	}
	public void decreasePriority() {
		switch (priority) {
		case PRIORITY_NONE:
			break;
		case PRIORITY_HIGH:
			priority = PRIORITY_NORMAL;
			break;
		case PRIORITY_NORMAL:
			priority = PRIORITY_LOW;
			break;
		case PRIORITY_LOW:
		default:
			priority = PRIORITY_NONE;
		}
	}
	/**
	 * @return the serverLock
	 */
	public String getServerLock() {
		return serverLock;
	}
	/**
	 * @param serverLock the serverLock to set
	 */
	public void setServerLock(String serverLock) {
		this.serverLock = serverLock;
	}
	/**
	 * @return the lockExpirationTime
	 */
	public Date getLockExpirationTime() {
		return lockExpirationTime;
	}
	/**
	 * @param lockExpirationTime the lockExpirationTime to set
	 */
	public void setLockExpirationTime(Date lockExpirationTime) {
		this.lockExpirationTime = lockExpirationTime;
	}
	/**
	 * @return the to
	 */
	public String getTo() {
		return to;
	}
	/**
	 * @param to the to to set
	 * @throws MessageSizeExceededException si el destinatario es muy largo, con el campo "to" asignado
	 */
	public void setTo(String to) throws MessageSizeExceededException {
		this.to = to != null ? to : EMPTY;
		if (this.to.length() > ADDRESS_LIST_MAX_LENGTH) {
			throw new MessageSizeExceededException("Too many destinataries").setField("to");
		}
	}
	/**
	 * @return the cc
	 */
	public String getCc() {
		return cc;
	}
	/**
	 * @param cc the cc to set
	 * @throws MessageSizeExceededException si el destinatario cc es muy largo, con el campo "cc" asignado
	 */
	public void setCc(String cc) throws MessageSizeExceededException {
		this.cc = cc != null ? cc : EMPTY;
		if (this.cc.length() > ADDRESS_LIST_MAX_LENGTH) {
			throw new MessageSizeExceededException("Too many destinataries").setField("cc");
		}
	}
	/**
	 * @return the bcc
	 */
	public String getBcc() {
		return bcc;
	}
	/**
	 * @param bcc the bcc to set
	 * @throws MessageSizeExceededException si el destinatario bcc es muy largo, con el campo "bcc" asignado
	 */
	public void setBcc(String bcc) throws MessageSizeExceededException {
		this.bcc = bcc != null ? bcc : EMPTY;
		if (this.bcc.length() > ADDRESS_LIST_MAX_LENGTH) {
			throw new MessageSizeExceededException("Too many destinataries").setField("bcc");
		}
	}
	/**
	 * @return the replyTo
	 */
	public String getReplyTo() {
		return replyTo;
	}
	/**
	 * @param replyTo the replyTo to set
	 */
	public void setReplyTo(String replyTo) {
		this.replyTo = replyTo;
	}
	/**
	 * @return the subject
	 */
	public String getSubject() {
		return subject;
	}
	/**
	 * @param subject the subject to set
	 * @throws MessageSizeExceededException si el asunto es muy largo, con el campo "subject" asignado
	 */
	public void setSubject(String subject) throws MessageSizeExceededException {
		this.subject = subject;
		if (this.subject != null && this.subject.length() > SUBJECT_MAX_LENGTH) {
			throw new MessageSizeExceededException("Subject too large").setField("subject");
		}
	}
	/**
	 * @return the content
	 */
	public String getContent() {
		return content;
	}
	/**
	 * @param content the content to set
	 * @throws MessageSizeExceededException si el mensaje es muy largo, sin campo asignado
	 */
	public void setContent(String content) throws MessageSizeExceededException {
		this.content = content != null ? content : EMPTY;
		if (this.content.length() > CONTENT_MAX_LENGTH) {
			throw new MessageSizeExceededException("Message too large");
		}
	}
	/**
	 * @return the html
	 */
	public boolean isHtml() {
		return html;
	}
	/**
	 * @param html the html to set
	 */
	public void setHtml(boolean html) {
		this.html = html;
	}
	/**
	 * @return the mailAccount
	 */
	public MailAccount getMailAccount() {
		return mailAccount;
	}
	/**
	 * @param mailAccount the mailAccount to set
	 */
	public void setMailAccount(MailAccount mailAccount) {
		this.mailAccount = mailAccount;
	}
	
}
