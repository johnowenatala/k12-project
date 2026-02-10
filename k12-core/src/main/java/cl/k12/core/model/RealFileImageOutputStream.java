/**
 * $Id: RealFileImageOutputStream.java 2462 2010-11-03 21:52:21Z john $
 */
package cl.k12.core.model;

import java.io.File;
import java.io.IOException;

import javax.imageio.stream.FileImageOutputStream;


/**
 * @author john
 *
 */
public class RealFileImageOutputStream extends FileImageOutputStream {

	/**
	 * @param file
	 * @throws IOException 
	 */
	public RealFileImageOutputStream(RealFile file) throws IOException {
		super(getFileToWrite(file));
	}
	
	private static File getFileToWrite(RealFile file) {
		if (!(file instanceof ShadowRealFile)) {
			throw new IllegalArgumentException("No se como escribir en este tipo de archivos");
		}
		try {
			return ((ShadowRealFile)file).getFile();
		} catch (cl.k12.core.exceptions.FileNotFoundException e) {
			//aunque la clase abstracta dice que puede lanzar esta excepcion, 
			//la implementacion Shadow no la lanza, por lo que esto es imposible.
			throw new RuntimeException(e);
		}
	}

}
