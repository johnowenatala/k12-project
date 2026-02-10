package cl.k12.core.model.entities;

import java.util.Date;

import javax.persistence.*;

import cl.k12.core.util.Encrypter;
import cl.k12.core.util.K12Utils;

@Entity
public class PasswordRequest {

	/**
	 * Tiempo que dura un password request, en millies.
	 */
	@Transient
	public static final long expirationLimit = 7L * 24L * 3600L * 1000L; // 7 dias x horas por dia x segundos por hora x 1000 
	
	@Id
	@GeneratedValue
	private int id;
	
	@OneToOne(fetch = FetchType.LAZY, optional = false)
	private User user;
	
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	private Site site;
	
	@Column(name="keyData",nullable=false,length=64,unique=true)
	private String key;
	
	@Temporal(TemporalType.TIMESTAMP)
	@Column(nullable=false)
	private Date expirationTime;

	public PasswordRequest() {
	}
	
	
	public PasswordRequest(User user, Site site) {
		long now = System.currentTimeMillis();
		this.user = user;
		this.site = site;
		this.key = Encrypter.SHA256(K12Utils.getInstanceName() + ": "  + site.getName() + user.getUsername() + now);
		this.expirationTime = new Date(now + expirationLimit);
	}

	public int getId() {
		return id;
	}

	public User getUser() {
		return user;
	}
	
	public Site getSite() {
		return site;
	}

	public String getKey() {
		return key;
	}

	public Date getExpirationTime() {
		return expirationTime;
	}
	
	
}
