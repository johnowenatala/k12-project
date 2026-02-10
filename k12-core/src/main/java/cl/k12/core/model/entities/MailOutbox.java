/**
 * $Id: MailOutbox.java 2500 2010-11-23 00:44:53Z raul $
 */
package cl.k12.core.model.entities;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import cl.k12.commons.mail.SimpleMessage;

/**
 * @author john
 *
 */
//@Entity
public class MailOutbox {


	@Id
	@GeneratedValue
	private int id;
	
	@Basic(optional=false,fetch=FetchType.EAGER)
	private SimpleMessage message;
	
	@Temporal(TemporalType.TIMESTAMP)
	private Date serverLockExpiration;
	
	@Basic
	private String serverLockName;

	/**
	 * @return the message
	 */
	public SimpleMessage getMessage() {
		return message;
	}

	/**
	 * @param message the message to set
	 */
	public void setMessage(SimpleMessage message) {
		this.message = message;
	}

	/**
	 * @return the serverLockExpiration
	 */
	public Date getServerLockExpiration() {
		return serverLockExpiration;
	}

	/**
	 * @param serverLockExpiration the serverLockExpiration to set
	 */
	public void setServerLockExpiration(Date serverLockExpiration) {
		this.serverLockExpiration = serverLockExpiration;
	}

	/**
	 * @return the serverLockName
	 */
	public String getServerLockName() {
		return serverLockName;
	}

	/**
	 * @param serverLockName the serverLockName to set
	 */
	public void setServerLockName(String serverLockName) {
		this.serverLockName = serverLockName;
	}

	/**
	 * @return the id
	 */
	public int getId() {
		return id;
	}
	
}
