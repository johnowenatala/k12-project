/**
 * $Id: PasswordGenerator.java 2862 2011-03-28 23:24:53Z john $
 */
package cl.k12.sitecreator.model;

import java.util.Random;

import org.apache.commons.lang.ArrayUtils;

/**
 * @author john
 *
 */
public class PasswordGenerator {

	private static final String basicKeys = "abcdefghijkmnopqrstuvwxyzABCDEFGHIJKLMNPQRSTUVWXYZ01234567890123456789";
	private static final String xtraKeys = "_#.<>+:";
	private static final int length = basicKeys.length();
	private static final int xtraLength = xtraKeys.length();
	
	private static Random random = new Random();
	
	public static String next() {
		return next(8);
	}
	public static String next(int size) {
		char[] pass = new char[size];
		int i = 0;
		for (; i < size*0.8; i++) {
			pass[i] = basicKeys.charAt(random.nextInt(length));
		}
		for (; i < size; i++) {
			pass[i] = xtraKeys.charAt(random.nextInt(xtraLength));
		}
		char tmp;
		for (int j = 0; j < pass.length; j++) {
			i = random.nextInt(size);
			tmp = pass[j];
			pass[j] = pass[i];
			pass[i] = tmp;
		}
		return String.valueOf(pass);
	}
}
