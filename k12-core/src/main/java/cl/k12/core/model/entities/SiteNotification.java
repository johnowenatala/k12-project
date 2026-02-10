package cl.k12.core.model.entities;

import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;

@Entity
public class SiteNotification extends Notification<Site> {

	@ManyToMany(fetch = FetchType.LAZY)
	private Set<Site> destinataries;

	@ManyToOne(optional = false, fetch = FetchType.LAZY)
	private Site owner;

	@Column(nullable = false)
	private Boolean publicNotification;

	@Override
	public void setDestinataries(Set<Site> destinataries) {
		this.destinataries = destinataries;
	}

	@Override
	public Set<Site> getDestinataries() {
		return destinataries;
	}

	public void setOwner(Site owner) {
		this.owner = owner;
	}

	public Site getOwner() {
		return owner;
	}

	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		builder.append(this.getMessage());
		builder.append(":");
		for (Site site : destinataries) {
			builder.append(site.getName());
			builder.append(":");
		}
		builder.append(this.getSentAt());
		return builder.toString();
	}

	public void setIsPublicNotification(Boolean isPublicNotification) {
		this.publicNotification = isPublicNotification;
	}

	public Boolean getIsPublicNotification() {
		return publicNotification;
	}

}
