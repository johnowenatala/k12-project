/**
 * $Id: LoginManager.java 2593 2010-12-20 21:58:37Z john $
 */
package cl.k12.core.services;

import cl.k12.core.model.LoginFailure;

/**
 * @author john
 *
 */
public interface LoginManager {

	/**
	 * Intenta hacer login. Si el login falla, retorna la página de Login
	 * con su mensaje de error adecuado.
	 * @param username
	 * @param plainPassword
	 * @return
	 */
	public abstract LoginFailure login(String username, String plainPassword);

	/**
	 * Solo se debe usar para hacer login que necesite la aplicacion, NUNCA para
	 * usuarios
	 * 
	 * @param username
	 * @return solo retorna true si pudo loguearse de manera exitosa.
	 */
	public boolean privateLogin(String username);

	/**
	 * Intenta hacer login, con el requisito adicional de que si ha sobrepasado
	 * cierto numero de intentos de login, este método fallará irremediablemente.
	 * En otras palabras, equivalente a {@link #login(String, String)}, pero que
	 * también falla el login luego de cierto número de intentos fallidos 
	 * (almacenados directamente en cookie) 
	 * @param username
	 * @param plainPassword
	 * @return
	 */
	public abstract LoginFailure loginWithTriesLimit(String username, String plainPassword);

	/**
	 * Entrega el numero de intentos de login restantes
	 * @return
	 */
	public int getRemainingTries();
	
	/**
	 * Cierra e invalida la sesion
	 */
	public void logout();
}