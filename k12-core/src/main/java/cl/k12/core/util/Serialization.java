/**
 * $Id: Serialization.java 2209 2010-07-12 23:36:56Z raul $
 */
package cl.k12.core.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;

/**
 * 
 */
public class Serialization {
	public static boolean isSerializable(Object o) {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
	    ObjectOutputStream oos;
		try {
			oos = new ObjectOutputStream(out);
			oos.writeObject(o);
			oos.close();
		} catch (IOException e) {
			e.printStackTrace();
			return false;
		}
		if(out.toByteArray().length > 0) {
			System.out.println("Sí, es serializable");
			return true;
		}
		System.out.println("No, no es serializable");
	    return false;
	}
}
