/**
 * $Id: ImageService.java 2470 2010-11-05 20:44:23Z john $
 */
package cl.k12.core.services;

import java.io.IOException;

import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.model.RealFile;

/**
 * @author john
 *
 */
public interface ImageService {

	/**
	 * 
	 * @param source
	 * @param output
	 * @param maxWidth
	 * @param maxHeight
	 * @throws FileNotFoundException si no se encuentra el archivo de origen
	 * @throws IOException si falla el proceso de lectura o escritura para escalar una imagen
	 */
	void scaleImage(RealFile source, RealFile output, int maxWidth, int maxHeight) throws FileNotFoundException, IOException;

	public boolean isGIFContentType(String contentType);

	public boolean isPNGContentType(String contentType);

	public boolean isJPGContentType(String contentType);

}