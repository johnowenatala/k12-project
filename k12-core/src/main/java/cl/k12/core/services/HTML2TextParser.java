/**
 * $Id: HTML2TextParser.java 2649 2011-01-04 15:23:16Z john $
 */
package cl.k12.core.services;

/**
 * @author john
 *
 */
public interface HTML2TextParser {
	
	/**
	 * Recibe un trozo de texto html y entrega una representacion en texto plano.
	 * Similar a {@link #parse(String, int)} pero sin limite de tamaño
	 * @param html
	 * @return
	 */
	public String parse(String html);
	
	/**
	 * Recibe un trozo de texto html y entrega una representacion en texto plano.
	 * Este metodo opera con un largo maximo (maxLength), si el texto resultante supera dicho
	 * tamaño máximo, se corta 3 caracteres antes y se termina con "...".
	 * Un maxLength menor a 4 es equivalente a ignorar el largo máximo y se entrega todo el texto. 
	 * @param html el texto en html.
	 * @param maxLength Largo maximo, igual o superior a 4 o se ignorará.
	 * @return Texto plano
	 */
	public String parse(String html, int maxLength);
}
