package cl.k12.core.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Encrypter {

	public static String SHA256(String input) {
		return encrypt(input, "SHA-256");
//		if(input == null) return null;
//		java.security.MessageDigest md = null;
//		try {
//			md = MessageDigest.getInstance("SHA-256");
//		} catch (NoSuchAlgorithmException e) {
//		}
//		md.reset();
//		md.update(input.getBytes());
//		byte[] raw = md.digest();
//		StringBuffer sb = new StringBuffer(raw.length * 2);
//		for (int i = 0; i < raw.length; i++){
//			int v = raw[i] & 0xff;
//			if (v < 16) {
//				sb.append('0');
//			}
//			sb.append(Integer.toHexString(v));
//		}
//		return sb.toString();
	}
	
	public static String MD5(String input) {
		return encrypt(input, "MD5");
	}

	
	private static String encrypt(String input, String algorithm) {
		if(input == null) return null;
		MessageDigest md = null;
		try {
			md = MessageDigest.getInstance(algorithm);
		} catch (NoSuchAlgorithmException e) {
		}
		md.reset();
		md.update(input.getBytes());
		byte[] raw = md.digest();
		StringBuffer sb = new StringBuffer(raw.length * 2);
		for (int i = 0; i < raw.length; i++){
			int v = raw[i] & 0xff;
			if (v < 16) {
				sb.append('0');
			}
			sb.append(Integer.toHexString(v));
		}
		return sb.toString();
	}

}
