package cl.k12.core.model.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;
import cl.k12.core.model.entities.Message;
import cl.k12.core.model.entities.User;

public interface MessageDAO extends GenericDAO<Message, Long> {
	/**
	 * Cuenta la cantidad de mensajes nuevos recibidos de un usuario
	 * 
	 * @param user
	 *            El usuario al cual se le contarán sus mensajes nuevos
	 * @return La cantidad de mensajes nuevos
	 */
	public int countNewMessagesFor(User user);

	/**
	 * Obtiene la cantidad de mensajes totales para un usuario
	 * 
	 * @param user
	 *            El usuario del cual se van a buscar los mensajes.
	 * @return La cantidad de mensajes totales.
	 */
	public int countMessagesFor(User user);

	/**
	 * Obtiene la cantidad de mensajes enviados por el usuario.
	 * 
	 * @param user
	 *            The user to search for sent messages.
	 * @return The amount of messages that the user has sent.
	 */
	public int countSentMessagesFrom(User user);

	/**
	 * Obtiene los mensajes recibidos por un usuario
	 * 
	 * @param user
	 *            El usuario del cual se obtendrán sus mensajes
	 * @return La lista con los mensajes
	 */
	public List<Message> getMessagesFor(User user);

	/***
	 * Obtiene los mensajes no leídos para un usuario.
	 * 
	 * @param user
	 *            El usuario del cual se obtendrán sus mensajes
	 * @return La lista con los mensajes
	 */
	public List<Message> getUnreadMessagesFor(User user);

	/***
	 * Obtiene los mensajes leidos para un usuario.
	 * 
	 * @param user
	 *            el usuario del cual se obtendrán sus mensajes.
	 * @return La lista con los mensajes
	 */
	public List<Message> getReadMessagesFor(User user);

	/***
	 * Obtiene los mensajes enviados por un usuario.
	 * 
	 * @param user
	 *            el usuario del cual se obtendrán sus mensajes enviados.
	 * @return La lista de los mensajes enviados.
	 */
	public List<Message> getSentMessagesFrom(User user);
}
