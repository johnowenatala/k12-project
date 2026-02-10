package cl.k12.core.model.dao;

import java.util.List;
import java.util.Set;

import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;

public interface UserDAO extends SitedGenericDAO<User, Integer> {

	public User find(String username);
	public User findByEmail(String email);
	
	public User find(String username, String plainPassword);
	
	/**
	 * Determina si existe un usuario con este username
	 * @param username
	 * @return
	 */
	boolean existsUserWithUsername(String username);

	/**
	 * Determina si existe un usuario con este rut, que no este en la lista de estos usuarios (por id)
	 * @param rut
	 * @param notThose lista de ids de usuarios a ignorar, o null
	 * @return
	 */
	public boolean existsUserWithRut(String rut, List<Integer> notThose);
	
	/**
	 * Determina si existe un usuario con este email, que no este en la lista de estos usuarios (por id)
	 * @param email
	 * @param notThese lista de ids de usuarios a ignorar, o null
	 * @return
	 */
	public boolean existsUserWithEmail(String email, List<Integer> notThese);
	
	/**
	 * Entrega todos los usuarios activos relacionados con este sitio
	 * que comiencen con el string buscado, limitado a limit y que no
	 * estén en la lista filterList. filterList puede ser null o estar
	 * vacía, en cuyo caso es ignorada.
	 * @param search string no vacio con lo cual se espera que empiece el usuario
	 * @param limit número máximo de respuestas esperadas, debe ser mayor que 1
	 * @param filterList lista de usuarios a ignorar
	 * @return
	 */
	public List<User> findUsersStartingWith(String search, int limit, Set<User> filterList);

	/**
	 * Encuentra todos los usuarios relacionados directa o indirectamente con los sitios
	 * con los cuales el usuario actual esta relacionado.
	 * @param currentUser el usuario actual
	 * @param search string no vacio con lo cual se espera que empiece el usuario
	 * @param limit número máximo de respuestas esperadas, debe ser mayor que 1
	 * @return
	 */
	public List<User> findAccesibleUsersStartingWith(User currentUser, String search, int limit);
	
//	/**
//	 * Encuentra todos los usuarios relacionados con este sitio o los sitios directamente
//	 * relacionados con este; en otras palabras, entrega los usuarios de todas las escuelas
//	 * y de su sostenedor, donde este sitio es una de dichas escuelas o el sostenedor.
//	 * @param search string no vacio con lo cual se espera que empiece el usuario
//	 * @param limit número máximo de respuestas esperadas, debe ser mayor que 1
//	 * @return
//	 */
//	public List<User> findAccesibleUsersStartingWith(String search, int limit);
	public List<User> findAccesibleUsersStartingWith(Supporter supporter,String search, int limit);

	public User findUserByUsername(String username);

	/***
	 * Encuentra a un usuario en un sitio.
	 * 
	 * @param username
	 *            El usuario a encontrar
	 * @param sitehostname
	 *            El hostname del sitio
	 * @return La instancia del usuario, o null si este no existe.
	 */
	public User findByUsernameFromAnySite(String username, String sitehostname);

	/**
	 * Entrega el primer sitio relacionado con usuario. No debe ocuparse cuando un usuario
	 * este relacionado con mas de un sitio.
	 * @param user
	 * @return 
	 */
	@Deprecated
	Site findFirstSiteRelatedWithUser(User user);

	
}
