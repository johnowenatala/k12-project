/**
 * $Id: DocRequestActivation.java 1943 2010-04-09 22:41:23Z reacuna $
 */
package cl.k12.docrequest.model.entities;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToOne;

import cl.k12.core.model.entities.Supporter;

/**
 * Si existe para un Supporter, entonces él y sus Schools tienen activada la
 * capacidad de solicitar documentos.
 */
@Entity
public class DocRequestActivation {

	@Id
	@GeneratedValue
	private int id;

	@OneToOne(optional=false)
	private Supporter supporter;

	/**
	 * @param id the id to set
	 */
	public void setId(int id) {
		this.id = id;
	}

	/**
	 * @return the id
	 */
	public int getId() {
		return id;
	}

	/**
	 * @param supporter the supporter to set
	 */
	public void setSupporter(Supporter supporter) {
		this.supporter = supporter;
	}

	/**
	 * @return the supporter
	 */
	public Supporter getSupporter() {
		return supporter;
	}
	

}
