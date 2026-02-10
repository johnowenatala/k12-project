package cl.k12.core.model.entities;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity
public class GeneratedAsset {

	@Id
	@GeneratedValue
	private int id;
	
	@Column(nullable=false,unique=true)
	private String path;
	
	@Basic(optional=true)
	private String defaultAsset;
	
	@Basic(optional=true)
	@Enumerated(EnumType.STRING)
	private DefaultAssetSource defaultAssetSource;

	public static enum DefaultAssetSource {
		CLASSPATH, CONTEXT
	}
	
	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getDefaultAsset() {
		return defaultAsset;
	}

	public void setDefaultAsset(String defaultAsset) {
		this.defaultAsset = defaultAsset;
	}

	public int getId() {
		return id;
	}

	public void setDefaultAssetSource(DefaultAssetSource defaultAssetSource) {
		this.defaultAssetSource = defaultAssetSource;
	}

	public DefaultAssetSource getDefaultAssetSource() {
		return defaultAssetSource;
	}
	
	public String getPathAndId() {
		return path + "-" + id;
	}
}
