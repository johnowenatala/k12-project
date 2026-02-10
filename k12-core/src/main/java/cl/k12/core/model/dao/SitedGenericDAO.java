package cl.k12.core.model.dao;

import java.io.Serializable;
import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.Site;

public interface SitedGenericDAO<T,ID extends Serializable> extends GenericDAO<T,ID> {

	public void setSite(Site Site);
	
	public T retrieveOnSite(ID id, Site site);
	
	public T retrieveOnThisSite(ID id);
	
	public List<T> findAllOnSite(Site site);
	
	public List<T> findAllOnThisSite();
	
}
