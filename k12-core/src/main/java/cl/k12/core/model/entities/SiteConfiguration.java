/**
 * 
 */
package cl.k12.core.model.entities;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToOne;

/**
 * @author Raul Montes
 * @author John Owen
 */
@Entity
public final class SiteConfiguration {

	@SuppressWarnings("unused")
	@Id
	@GeneratedValue
	private int id;
	
	@OneToOne
	private Resource indexResource;
	
	@OneToOne(optional=false)
	private Menu mainMenu;
	
	@ManyToOne(fetch=FetchType.LAZY, 
			cascade={CascadeType.MERGE,CascadeType.PERSIST,CascadeType.REFRESH})
	private Site site;
	
	@OneToOne(optional=false)
	private Skin skin;

	protected SiteConfiguration() {
		
	}
	
	public SiteConfiguration(Site site, Menu menu, Skin skin) {
		this.site = site;
		this.mainMenu = menu;
		this.skin = skin;
	}
	
	public Resource getIndexResource() {
		return indexResource;
	}
	
	public void setIndexResource(Resource indexResource) {
		this.indexResource = indexResource;
	}
	
	public Menu getMainMenu() {
		return mainMenu;
	}

	public Site getSite() {
		return site;
	}

	public Skin getSkin() {
		return skin;
	}

}
