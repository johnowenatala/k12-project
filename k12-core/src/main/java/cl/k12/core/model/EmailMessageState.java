/**
 * $Id: EmailMessageState.java 3054 2011-05-23 20:41:51Z john $
 */
package cl.k12.core.model;

/**
 * @author john
 *
 */
public enum EmailMessageState {
	/**
	 * Equivalente a null. El email se creo, pero no se ha echo nada con el
	 */
	CREATED,
	/**
	 * Alguien esta intentando enviarlo
	 */
	SENDING,
	/**
	 * Enviado. Este es un estado final
	 */
	SENT,
	/**
	 * El envio fallo por alguna razon que amerita reintentarlo (p.e. el servidor no esta disponible)
	 */
	FAILED,
	/**
	 * El envio fallo por alguna razon permanente (p.e. la direccion de correo es invalida). Este es un estado final
	 */
	PERMANENT_FAILED;
	
	public static EmailMessageState getDefault() {
		return CREATED;
	}
}
