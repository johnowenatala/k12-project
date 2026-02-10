package cl.k12.core.services;

import java.util.List;

import cl.k12.core.exceptions.AccessNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.model.AccessLevel;
import cl.k12.core.model.Action;
import cl.k12.core.model.entities.Group;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourcePermission;
import cl.k12.core.model.entities.User;

public interface AccessControlManager {

	/**
	 * Busca en la configuracion una accion para el nombre actionName y chequea para esa accion.
	 * @see #check(Action, Resource, Object...)
	 * @see Configuration#getActionIfAvailable(String)
	 * @param actionName
	 * @param resource
	 * @param params
	 * @throws ActionCheckFailureException
	 */
	void check(String actionName, Resource resource, Object ... params) throws ActionCheckFailureException;
	
	/**
	 * Busca en la configuracion una accion para el nombre actionName y chequea para esa accion
	 * @see #hasAccess(Action, Resource, Object...)
	 * @see Configuration#getActionIfAvailable(String)
	 * @param actionName
	 * @param resource
	 * @param params
	 * @return
	 */
	public boolean hasAccess(String actionName, Resource resource, Object ... params);
	
	/**
	 * Revisa un permiso y registra el hecho. Lanza una excepcion si 
	 * el usuario actual no posee los privilegios necesarios
	 * @param action
	 * @param resource
	 * @param params
	 * @throws ActionCheckFailureException
	 */
	void check(Action action, Resource resource, Object ... params) throws ActionCheckFailureException;

	/**
	 * Chequea su el usuario actual posee los privilegios necesarios
	 * para efectuar cierta accion
	 * @param action
	 * @param resource
	 * @param params
	 * @return
	 */
	public boolean hasAccess(Action action, Resource resource, Object ... params);

	/* metodos para la interfaz simple */
	
	/**
	 * Agrega un usuario como editor
	 * @param resource
	 * @param user
	 * @throws AccessNotAllowedException
	 */
	public void simpleAddEditor(Resource resource, User user) throws AccessNotAllowedException;
	
	/**
	 * Agrega un grupo como editor
	 * @param resource
	 * @param group
	 * @throws AccessNotAllowedException
	 */
	public void simpleAddEditor(Resource resource, Group group) throws AccessNotAllowedException;
	
	/**
	 * Quita a un usuario de la lista de permisos (lo deja sin ningun permiso especial)
	 * @param resource
	 * @param user
	 * @throws AccessNotAllowedException
	 */
	public void simpleRemove(Resource resource, User user) throws AccessNotAllowedException;
	
	/**
	 * Quita a un grupo de la lista de permisos (lo deja sin ningun permiso especial)
	 * @param resource
	 * @param group
	 * @throws AccessNotAllowedException
	 */
	public void simpleRemove(Resource resource, Group group) throws AccessNotAllowedException;
	
	
	/**
	 * Cambia los permisos para "todo el mundo". Si se desactivan para todo el mundo, entonces
	 * se dejan solo para todos los usuarios registrados.
	 * @param resource
	 * @param everyone
	 * @throws AccessNotAllowedException
	 */
	public void simpleChangeViewPermission(Resource resource, boolean everyone) throws AccessNotAllowedException;

	/**
	 * Niega los permisos para todo el mundo y para todos los usuarios registrados,
	 * es decir, solo podran ver este recurso los usuarios que explicitamente se desee
	 * @param resource
	 * @throws AccessNotAllowedException
	 */
	public void simpleDenyViewPermissions(Resource resource) throws AccessNotAllowedException;
	
	/**
	 * Entrega a un usuario permisos para ver un material (si tiene permisos para editar
	 * el material, no hace nada)
	 * @param resource
	 * @param user
	 * @throws AccessNotAllowedException
	 */
	public void simpleAddViewer(Resource resource, User user) throws AccessNotAllowedException;
	
	/**
	 * Entrega a un grupo permisos para ver un material (si tiene permisos para editar
	 * el material, no hace nada)
	 * @param resource
	 * @param group
	 * @throws AccessNotAllowedException
	 */
	public void simpleAddViewer(Resource resource, Group group) throws AccessNotAllowedException;
	
	/**
	 * Aplica los permisos de esta carpeta a sus materiales hijos.
	 * Para cada material, chequea si el usuario actual tiene permisos 
	 * suficientes para cambiar sus permisos. Retorna una lista de todos
	 * los materiales a los cuales no fué posible cambiar los permisos por
	 * falta de acceso del usuario actual.
	 * Si el material no es una carpeta, no hace nada y retorna una lista vacía.
	 * 
	 * @param resource
	 * @throws AccessNotAllowedException si el usuario actual no posee
	 * permisos para ver esta carpeta.
	 */
	public List<Resource> copyPermissionsToChildren(Resource resource) throws AccessNotAllowedException;
	
	/* metodos para la interfaz avanzada */
	
	/**
	 * Aplica los permisos permission al material resource. 
	 * Se espera no que se asigne estos permisos al material, sino que
	 * se cambian los permisos del material para coincidir con el
	 * permission en cuestión.
	 * @param resource El material donde se aplicarán los permisos.
	 * @param permission Los permisos que se aplicarán
	 * @throws AccessNotAllowedException Si el usuario actual no posee permisos 
	 * suficientes para cambiar los permisos del material resource
	 */
	public void applyPermission (Resource resource, ResourcePermission permission) throws AccessNotAllowedException;
	
	/**
	 * Not implemented
	 * @param where
	 * @throws AccessNotAllowedException
	 */
    public void resetPermission (Resource where) throws AccessNotAllowedException;
    
    /**
     * Not implemented
     * @param where
     * @param user
     * @param accessLevel
     * @throws AccessNotAllowedException
     */
    public void changePermission (Resource where, User user, AccessLevel accessLevel) throws AccessNotAllowedException;

    /**
     * Not implemented
     * @param where
     * @param group
     * @param accessLevel
     * @throws AccessNotAllowedException
     */
    public void changePermission (Resource where, Group group, AccessLevel accessLevel) throws AccessNotAllowedException;

    /**
     * Not implemented
     * @param where
     * @param accessLevel
     * @throws AccessNotAllowedException
     */
    public void changeAllUsersPermission (Resource where, AccessLevel accessLevel) throws AccessNotAllowedException;

    /**
     * Not implemented
     * @param where
     * @param accessLevel
     * @throws AccessNotAllowedException
     */
    public void changeEveryonePermission (Resource where, AccessLevel accessLevel) throws AccessNotAllowedException;
    
}

