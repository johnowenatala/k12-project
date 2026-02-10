/***
 * $Id$
 */
package cl.k12.docrequest.model.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;

@Entity
public class DocRequestType {
	
	@Id
	@GeneratedValue
	private Long id;
	
	@Basic
	private String name;
	
	@Basic(optional=false)
	private boolean active;
	
	@ManyToOne(fetch=FetchType.LAZY, optional=false)
	private Supporter supporter;

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Site getSupporter() {
		return supporter;
	}

	public void setSupporter(Supporter site) {
		this.supporter = site;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public boolean isActive() {
		return active;
	}
	
	@Override
	public String toString() {
		return name;
	}
}
