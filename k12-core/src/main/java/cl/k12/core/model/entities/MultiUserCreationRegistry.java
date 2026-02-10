/**
 * $Id: MultiUserCreationRegistry.java 2823 2011-03-14 17:51:15Z john $
 */
package cl.k12.core.model.entities;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * @author john
 *
 *	Create & read-only entity
 */
@Entity
public final class MultiUserCreationRegistry {

	@Id
	@GeneratedValue
	private long id;
	
	@Basic(optional=false)
	private long fileId;
	
	@ManyToOne(optional=false)
	private Site site;
	
	@ManyToOne(optional=false)
	private User user;
	
	@Temporal(TemporalType.TIMESTAMP)
    @Basic(optional=false)
    private Date createdAt;
	
	@Basic(optional=false)
	private int successfullyCreatedCount;
	
	@Basic(optional=false)
	private int alreadyExistsCount;
	
	@Basic(optional=false)
	private int failedCount;
	
	/**
	 * <b>WARNING:</b> 
	 * Defult constructor for <strong>hibernate use only</strong>!
	 */
	public MultiUserCreationRegistry() {
	}

	/**
	 * @param fileId
	 * @param successfullyCreatedCount
	 * @param alreadyExistsCount
	 * @param failedCount
	 */
	public MultiUserCreationRegistry(long fileId, int successfullyCreatedCount, int alreadyExistsCount, int failedCount, Site site, User user) {
		this.fileId = fileId;
		this.createdAt = new Date();
		this.successfullyCreatedCount = successfullyCreatedCount;
		this.alreadyExistsCount = alreadyExistsCount;
		this.failedCount = failedCount;
		this.site = site;
		this.user = user;
	}

	/**
	 * @return the id
	 */
	public long getId() {
		return id;
	}

	/**
	 * @return the fileId
	 */
	public long getFileId() {
		return fileId;
	}
	
	/**
	 * @return the site for this registry
	 */
	public Site getSite() {
		return site;
	}
	
	
	/**
	 * @return the user who create users with this sheet
	 */
	public User getUser() {
		return user;
	}

	/**
	 * @return the createdAt
	 */
	public Date getCreatedAt() {
		return createdAt;
	}

	/**
	 * @return the successfullyCreatedCount
	 */
	public int getSuccessfullyCreatedCount() {
		return successfullyCreatedCount;
	}

	/**
	 * @return the alreadyExistsCount
	 */
	public int getAlreadyExistsCount() {
		return alreadyExistsCount;
	}

	/**
	 * @return the failedCount
	 */
	public int getFailedCount() {
		return failedCount;
	}
	
	/**
	 * Dos de estos registros son iguales si son
	 * identicamente el mismo o si tienen el mismo id en base
	 * de datos.
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || ! (obj instanceof MultiUserCreationRegistry)) {
			return false;
		}
		long oId = ((MultiUserCreationRegistry)obj).getId();
		return oId != 0 && getId() == oId;
	}
	
	@Override
	public int hashCode() {
		long oid = getId();
		if (oid == 0) {
			//un objeto con id 0 solo debiera
			//ser igual a si mismo (objeto exacto, onda ==).
			//Lo intentamos simular obteniendo el hashcode "normal".
			int sup = super.hashCode();
			return sup <= 0 ? sup : -sup; //siempre un numero negativo
		}
		int iid = (int) oid;
		return iid >= 0 ? iid : -iid; // en cambio, con id, siempre positivo.
	}
}
