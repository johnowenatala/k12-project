package cl.k12.core.services;

import java.util.List;
import java.util.Set;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.internal.InactiveUserException;
import cl.k12.core.model.GenericProfileType;
import cl.k12.core.model.UserRole;
import cl.k12.core.model.UserSiteRelationshipType;
import cl.k12.core.model.entities.GenericProfile;
import cl.k12.core.model.entities.Profile;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.Teacher;
import cl.k12.core.model.entities.User;

//TODO: revisar esta interfaz
public interface UserManager {

	public User find(String username, String plainPassword) throws DatabaseException, InactiveUserException;
	
	public User find(String username) throws DatabaseException;
	public User findByEmail(String email) throws DatabaseException;
	
	/**
	 * Crea una instancia nueva de {@link User} sin información salvo por el {@link Site} asociado.
	 * @return la nueva instancia de {@link User}
	 */
	public User createNewUser();
	
	public User loadUser(int userId);
	
	public User saveUser(User user) throws DatabaseException;
	
	public User getCurrentUser();
	
	public List<User> listUsers();
	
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
	 * Entrega los usuarios que "empiezan con" search que son accesibles
	 * desde el sitio actual, es decir, que están relacionados con
	 * {k12,supporter,schools_de_el_supporter} para el contexto de este
	 * sitio. Por ejemplo, si el sitio actual es un supporter, entonces
	 * entrega los usuarios relacionados con k12, el mismo sitio, y los
	 * colegios del supporter. Si el sitio actual es un colegio, entonces 
	 * lo mismo según su supporter.<br />
	 * Un usuario "empieza con" cierta palabra si su nombre de usuario, su
	 * nick o su nombre completo empiezan con dicha palabra.
	 * Se entregarán a lo más limit entradas
	 * @param search
	 * @param limit
	 * @return
	 */
	public List<User> findAccessibleUsersFromThisSite(String search, int limit);
	
	public User findUser(String username);
	
	public User findUserFromAnySite(String username, String sitehostname);

	@Deprecated
	public UserRole getFirstRoleOnFirstSite(User user);
	@Deprecated
	public void setFirstRoleOnFirstSite(User user,UserRole role);
	
	/**
	 * Entrega el tipo de relación con el sitio actual del usuario dado
	 */
	public UserSiteRelationshipType getPrivileges(User user);
	
	/**
	 * Entrega el tipo de relación con el sitio actual del usuario actual
	 */
	public UserSiteRelationshipType getPrivileges();
	
	/**
	 * Relaciona el sitio actual con el usuario user. Véase
	 * {@link #relate(User, Site, UserSiteRelationshipType)}.
	 * @param user
	 * @param privilege
	 */
	public void relate(User user, UserSiteRelationshipType privilege);
	
	/**
	 * Asigna cierto privilegio como relación entre el usuario y el sitio dados.
	 * Si ya había una relación entre estos, entonces esta es cambiada, sino, es
	 * creada con el privilegio dado.
	 * @param user
	 * @param site
	 * @param privilege
	 */
	public void relate(User user, Site site, UserSiteRelationshipType privilege);
	
	/**
	 * Dice si el usuario actual es administrador en el sitio actual
	 */
	public boolean isAdmin();
	
	/**
	 * Dice si el usuario actual puede moderar en el sitio actual,
	 * es decir, si es admin o moderador
	 */
	public boolean isModerator();
	
	/**
	 * Dice si el usuario actual está moderado en el sitio actual
	 */
	public boolean isModerated();

	/**
	 * Dice si el usuario actual es un usuario regular del sitio actual,
	 * es decir, es un usuario de este sitio
	 */
	public boolean isRegularUser();
	
	/**
	 * Dice si el usuario es administrador en el sitio actual
	 */
	public boolean isAdmin(User user);

	/**
	 * Dice si el usuario puede moderar en el sitio actual,
	 * es decir, si es admin o moderador
	 */
	public boolean isModerator(User user);

	/**
	 * Dice si el usuario está moderado en el sitio actual
	 */
	public boolean isModerated(User user);
	
	/**
	 * Dice si el usuario es un usuario regular del sitio actual,
	 * es decir, es un usuario de este sitio
	 */
	public boolean isRegularUser(User user);

	/**
	 * Dice si el usuario es dependiente del {@link Supporter} o no. Dependiente
	 * tiene una definición interesante. Hay que revisar primero, si tiene una
	 * relación con algún sitio dependiente del {@link Supporter}. Si tiene, hay
	 * que revisar los {@link Profile perfiles} asociados a esa relación. Si es
	 * un perfil {@link Teacher}, entonces es dependiente y retorna true. Si no,
	 * revisa si es {@link GenericProfile}. Ahí revisa los
	 * {@link GenericProfileType} y dependiendo del tipo, retorna true. Si
	 * después de todo eso no retornó en ningún momento, entonces retorna false.
	 * 
	 * @param user
	 * @param site
	 *            un Sitio. En caso de que no sea un Supporter, se intenta
	 *            obtener el supporter más cercano.
	 * @return
	 */
	public boolean isDependantWorker(User user, Site site);
	
	/**
	 * Revisa si el {@link User} es {@link UserManager#isDependantWorker(User, Site)} en el sitio actual.
	 * @param user
	 * @return
	 */
	public boolean isDependantWorker(User user);

	/**
	 * Entrega el primer sitio relacionado con usuario. No debe ocuparse cuando un usuario
	 * este relacionado con mas de un sitio.
	 * @param user
	 * @return
	 * @deprecated No debe usarse cuando un usuario esté relacionado con más de un sitio.
	 */
	@Deprecated
	Site getSite(User user);
	
	/**
	 * Determina si el username está ocupado.
	 * @param username
	 * @return
	 */
	public boolean existsUsername(String username);
	
	/**
	 * Determina si el rut está ocupado, salvo por un usuario 
	 * @param rut
	 * @param ignoreUser Usuario a ignorar, puede ser null
	 * @return
	 */
	public boolean existsRut(String rut,User ignoreUser);
	
	/**
	 * Determina si el email está ocupado, salvo por un usuario 
	 * @param email
	 * @param ignoreUser Usuario a ignorar, puede ser null
	 * @return
	 */
	public boolean existsEmail(String email, User ignoreUser);
	
}
