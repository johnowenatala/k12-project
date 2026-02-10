package cl.k12.core.model.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.model.entities.UserSiteRelationship;

public interface UserSiteRelationshipDAO extends GenericDAO<UserSiteRelationship, Integer> {


	public UserSiteRelationship getUserSiteRelationshipFor(User user,Site site);

	/**
	 * Retorna las posibles relaciones que hay entre un {@link User} y un
	 * {@link Supporter}, ya sea si estos están directamente relacionados, o si
	 * el {@link User} trabaja en un {@link School} relacionado con el
	 * {@link Supporter} que se le está pasando de parámetro.
	 * 
	 * @param user
	 * @param supporter
	 * @return
	 */
	public List<UserSiteRelationship> getIndirectRelationships(User user, Supporter supporter);
	
}
