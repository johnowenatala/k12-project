package cl.k12.core.util;

public final class K12Constants {

	/**
	 * Expresión regular para validar un e-mail
	 */
	public static final String EMAIL_REGEXP = "^\\w+[\\w\\.\\+_-]*@\\w+[\\w\\.\\+_-]*\\.\\w\\w+$";
	
	/**
	 * Expresión regular para validar varios e-mails separados por coma
	 */
	public static final String EMAILS_REGEXP = "^(\\w+[\\w\\.\\+_-]*@\\w+[\\w\\.\\+_-]*\\.\\w\\w+)(\\x2C[ ]*\\w+[\\w\\.\\+_-]*@\\w+[\\w\\.\\+_-]*\\.\\w\\w+)*$";
	
	private K12Constants() {}
}
