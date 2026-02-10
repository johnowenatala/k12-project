package cl.k12.core.model.entities;

import java.sql.Blob;
import java.util.Date;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Lob;
import javax.persistence.ManyToOne;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

@Entity
public class ResourceTemplate {

	@Id
	@GeneratedValue
	private int id;
	
	@Basic(optional=false)
	private String name;
	
	@ManyToOne(fetch=FetchType.LAZY,optional=false)
	private GeneratedAsset generatedAsset;
	
	@Lob
	private Blob content;
	
	@Temporal(TemporalType.TIMESTAMP)
	private Date lastModified;

	public Blob getContent() {
		return content;
	}

	public void setContent(Blob content) {
		this.content = content;
	}

	public int getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public GeneratedAsset getGeneratedAsset() {
		return generatedAsset;
	}

	public void setGeneratedAsset(GeneratedAsset generatedAsset) {
		this.generatedAsset = generatedAsset;
	}
	
	public Date getLastModified() {
		return lastModified;
	}
	
	public void setLastModified(Date lastModified) {
		this.lastModified = lastModified;
	}
	
	public String getNameAndGeneratedAssetId() {
		return name + "-" + (generatedAsset == null ? "?" : generatedAsset.getId());
	}
}
