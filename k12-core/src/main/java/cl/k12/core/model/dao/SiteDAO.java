package cl.k12.core.model.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.MainSite;
import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;

public interface SiteDAO extends GenericDAO<Site, Integer> {

	/**
	 * Busca un sitio por su hostname y entrega el primero que encuentra.
	 * UPDATE: ahora este método tira un error si no encuentra
	 * un sitio con este hostname.
	 * @param hostname
	 * @return
	 */
	public Site findByHostname(String hostname);

//	/***
//	 * Retorna la lista de sitios que son amigos del sitio
//	 * 
//	 * @param site
//	 *            El sitio al cual se le estan buscando los amigos
//	 * @param trusted
//	 *            Si es true, entonces solo retorna la lista de los sitios que
//	 *            ademas de ser amigos, confian en él.
//	 * @return
//	 */
//	public List<Site> findReverseFriends(Site site, boolean trusted);
	
	/**
	 * Retorna los sitios que descienden de este.
	 * Para k12 retorna todos los sitios.
	 * Para un sostenedor, sus establecimientos.
	 * Para un establecimiento, una lista vacia.
	 */
	public List<Site> findDescendantSites(Site site);
	/**
	 * Retorna los sitios que ascienden de este.
	 * Para k12 retorna una lista vacia.
	 * Para un sostenedor, una lista sólo con el MainSite.
	 * Para un establecimiento, una lista con su sostenedor y el MainSite.
	 */
	public List<Site> findAscendantSites(Site site);
	
	/**
	 * Retorna los sitios "hermanos" de este.
	 * Para un establecimiento, retorna los demás sitios
	 * de su sostenedor. Para otros casos, una lista vacía.
	 * @param site
	 * @return
	 */
	public List<Site> findSiblingSites(Site site);
	
	/**
	 * Retorna todos los sitios relacionados: ascendentes, 
	 * descendentes y hermanos.
	 * @param site
	 * @return
	 */
	public List<Site> findRelatedSites(Site site);
	
	public MainSite findMainSite();
	
	public List<Supporter> findAllSupporters();
	
	public List<School> findOrphanSchools();
}
