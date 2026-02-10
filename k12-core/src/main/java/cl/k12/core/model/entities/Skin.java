package cl.k12.core.model.entities;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.ManyToMany;
import javax.persistence.MapKeyColumn;
import javax.persistence.MapKeyJoinColumn;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity
public class Skin {
	
	@Id
	@GeneratedValue
	private int id;
	
//	@ManyToOne(fetch=FetchType.LAZY,optional=false)
//	private SkinCSS skinCSS;
//	
//	@Temporal(TemporalType.TIMESTAMP)
//	private Date lastModified;
	
//	(GeneratedAsset) -> (ResourceTemplate, lastmodified)
	@Temporal(TemporalType.TIMESTAMP)
	private Date lastModified;
	
	@ManyToMany(fetch = FetchType.LAZY)
	@MapKeyJoinColumn(name = "generatedAsset_id")
	@Column(name = "resourceTemplate_id")
	@JoinTable(name="Skin_GeneratedAsset_ResourceTemplate", joinColumns = @JoinColumn(name = "skin_id"))
	private Map<GeneratedAsset, ResourceTemplate> generatedAssets = new HashMap<GeneratedAsset, ResourceTemplate>();
	
	@ElementCollection(fetch = FetchType.LAZY)
	@MapKeyColumn(name="paramKey")
	@Column(name = "paramValue")
	@JoinTable(name = "SkinParams", joinColumns = @JoinColumn(name = "skin_id"))
	private Map<String, String> skinParams = new HashMap<String, String>();

	public Skin() {
	}
	

	public Skin(Date lastModified) {
		super();
		this.lastModified = lastModified;
	}


	public int getId() {
		return id;
	}
	
	public Map<String, String> getSkinParams() {
		return skinParams;
	}
	
	public Map<GeneratedAsset, ResourceTemplate> getGeneratedAssets() {
		return generatedAssets;
	}

	public Date getLastModified() {
		return lastModified;
	}

	public void setLastModified(Date lastModified) {
		this.lastModified = lastModified;
	}
}
