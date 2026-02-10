package cl.k12.core.model.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.Message;
import cl.k12.core.model.entities.MessageBox;
import cl.k12.core.model.entities.User;

public interface MessageBoxDAO extends GenericDAO<MessageBox, Long> {

	/***
	 * Gets the users MessageBox, to store its messages.
	 * 
	 * @param user
	 * @return
	 */
	MessageBox getMessageBoxFor(User user);

	/***
	 * Returns the list of MessageBoxes that contain a certain message
	 * 
	 * @param message
	 *            The message being searched for
	 * @return
	 *         The list of messageBoxes containing the message, or an empty list
	 */
	List<MessageBox> getMessageBoxesContaining(Message message);

	/***
	 * Returns how many MessageBoxes contain a certain message.
	 * 
	 * @param message
	 *            The message being searched for.
	 * @return
	 *         How many MessageBoxes contain the Message.
	 */
	Long getMessageBoxesCountContaining(Message message);

}
