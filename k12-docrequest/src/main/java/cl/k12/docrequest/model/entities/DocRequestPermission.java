/**
 * $Id: DocRequestPermission.java 1840 2010-03-19 21:43:23Z reacuna $
 */
package cl.k12.docrequest.model.entities;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.UniqueConstraint;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.User;

/**
 * @author reacuna
 */
@Entity
@Table(uniqueConstraints = { @UniqueConstraint(columnNames = { "user_id", "site_id" }) })
public class DocRequestPermission {

	@Id
	@GeneratedValue
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private User user;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Site site;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Site getSite() {
		return site;
	}

	public void setSite(Site site) {
		this.site = site;
	}

}
