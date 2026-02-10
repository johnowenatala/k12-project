package cl.k12.core.extensions;

import java.util.List;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.K12SecurityException;
import cl.k12.core.model.Action;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.User;

public interface AccessControlExtension extends Extension {

	/**
	 * Chequea si el usuario dado puede efectuar la accion especificada
	 * en el recurso dado con los parametros dados
	 * @param user
	 * @param action
	 * @param resource
	 * @param params
	 * @return
	 * @throws K12SecurityException
	 */
	public boolean check(User user, Action action, Resource resource, Object ... params) throws ActionCheckFailureException;
	
	/**
	 * Retorna la lista de acciones que esta extensión va a revisar.
	 * @return
	 */
	public List<Action> actions();
}
