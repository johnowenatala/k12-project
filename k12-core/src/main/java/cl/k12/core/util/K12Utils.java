package cl.k12.core.util;

import java.io.InputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;

import javax.activation.MimetypesFileTypeMap;

import org.apache.commons.lang.StringEscapeUtils;

public class K12Utils {
	
	private static String localName = null;
	private static String instanceName = null;
	private static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";
	
	private static MimetypesFileTypeMap mimetypesFileTypeMap;
	
	static {
		try {
			localName = InetAddress.getLocalHost().getHostName();
		} catch (UnknownHostException e) {
			localName = "?";
		}
		instanceName =  System.getProperty("k12.instanceName");
		instanceName = instanceName == null ? localName : localName + "-" + instanceName; 

		// inicialización de la detección de mimetypes
		InputStream is = K12Utils.class.getResourceAsStream("mime.types");
		mimetypesFileTypeMap = new MimetypesFileTypeMap(is);
	}
	
	public static String getLocalName() {
		return localName;
	}
	
	public static String getInstanceName() {
		return instanceName;
	}
	
	private K12Utils() {
	}
	
	public static String getMimeType(String fileName) {
		return mimetypesFileTypeMap.getContentType(fileName);
	}
	
	public static String getMimeType(String fileName, String candidateContentType) {
		return DEFAULT_CONTENT_TYPE.equals(candidateContentType) ? mimetypesFileTypeMap.getContentType(fileName) : candidateContentType;
	}
	
	/**
	 * Filtra el texto escapando caracteres que crean HTML y además reemplaza los saltos de línea por "<br/>"
	 * para que el resultado pueda ser insertado directamente en HTML de forma segura y respetando los saltos de línea. 
	 * @param text
	 * @return
	 */
	public static String filterNonRichText(String text) {
		if (text == null || text.isEmpty()) {
			return "";
		}
		StringBuilder filteredText = new StringBuilder();
		StringBuilder segment = new StringBuilder();
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			switch (c) {
			case '\r':
				break;
			case '\n':
				filteredText.append(StringEscapeUtils.escapeHtml(segment.toString()));
				filteredText.append("<br />");
				segment.setLength(0);
				break;
			default:
				segment.append(c);
				break;
			}
		}
		filteredText.append(StringEscapeUtils.escapeHtml(segment.toString()));
		return filteredText.toString();
	}
	
	public static String cutTo(String text, final int maxLength) {
		if (text == null || text.length() <= maxLength) {
			return text;
		}
		if (maxLength > 5) {
			return text.substring(0, maxLength-3) + "...";
		}
		if (maxLength > 0) {
			return text.substring(0, maxLength);
		}
		return "";
	}
	
}
