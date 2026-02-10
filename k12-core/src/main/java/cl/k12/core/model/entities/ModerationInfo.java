package cl.k12.core.model.entities;

import static javax.persistence.FetchType.LAZY;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Embeddable;
import javax.persistence.Embedded;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderColumn;

import cl.k12.core.services.ModerationManager.ModerableType;

@Entity
public class ModerationInfo {

	@Id
	@Embedded
	private ModerationInfoIndex id;

	@ManyToOne(fetch=LAZY,optional=false)
	private Site site;
	
	@OneToMany(cascade=CascadeType.ALL)
	@OrderColumn(name="historyIndex")
	private List<ModerationHistory> history = new ArrayList<ModerationHistory>();
	
	@Embeddable
	public static class ModerationInfoIndex implements Serializable {
		private static final long serialVersionUID = 1381378465365865616L;
		
		@Basic
		private long objectId;
		
		@Basic
		private Class<?> entityClass;
		
		@Enumerated(EnumType.ORDINAL)
		private ModerableType type;

		public ModerationInfoIndex() {
		}		
		
		public ModerationInfoIndex(long objectId, Class<?> entityClass, ModerableType type) {
			this.objectId = objectId;
			this.entityClass = entityClass;
			this.type = type;
		}

		public long getObjectId() {
			return objectId;
		}
		public void setObjectId(long objectId) {
			this.objectId = objectId;
		}
		public Class<?> getEntityClass() {
			return entityClass;
		}
		public void setEntityClass(Class<?> entityClass) {
			this.entityClass = entityClass;
		}
		public ModerableType getType() {
			return type;
		}
		public void setType(ModerableType type) {
			this.type = type;
		}
	}
		
	public List<ModerationHistory> getHistory() {
		return history;
	}
	
	public long getId() {
		if (id == null) return 0;
		return id.objectId;
	}
	
	public void setId(long id) {
		if (this.id == null) {
			this.id = new ModerationInfoIndex();
		}
		this.id.objectId = id;
	}
	
	public Class<?> getEntityClass() {
		if (id == null) return null;
		return id.getEntityClass();
	}
	
	public void setEntityClass(Class<?> clazz) {
		if (this.id == null) {
			this.id = new ModerationInfoIndex();
		}
		this.id.setEntityClass(clazz);
	}
	
	public ModerableType getType() {
		if (id == null) return null;
		return id.type;
	}
	
	public void setType(ModerableType type) {
		if (this.id == null) {
			this.id = new ModerationInfoIndex();
		}
		this.id.type = type;
	}
	
	public Site getSite() {
		return site;
	}

	public void setSite(Site site) {
		this.site = site;
	}
}
