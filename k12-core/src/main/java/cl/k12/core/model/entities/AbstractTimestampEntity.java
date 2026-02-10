/**
 * $Id: AbstractTimestampEntity.java 2643 2010-12-30 21:33:32Z raul $
 */
package cl.k12.core.model.entities;

import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.MappedSuperclass;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

/**
 * Entrega la funcionalidad de ser actualizada automáticamente en las propiedades de fecha de creación y de actualización
 * @author raul
 *
 */
@MappedSuperclass
public abstract class AbstractTimestampEntity {

	@Temporal(TemporalType.TIMESTAMP)
    @Basic(optional=false)
    private Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    /**
     * Tiene que ser público mientras no se pueda usar la anotación {@link PrePersist}
     */
//    @PrePersist
    public void onCreate() {
    	createdAt = new Date();
    }

    /**
     * Tiene que ser público mientras no se pueda usar la anotación {@link PreUpdate}
     */
//    @PreUpdate
    public void onUpdate() {
    	updatedAt = new Date();
    }

	/**
	 * @return the createdAt
	 */
	public Date getCreatedAt() {
		return createdAt;
	}

	/**
	 * @return the updatedAt
	 */
	public Date getUpdatedAt() {
		return updatedAt;
	}

	
}
