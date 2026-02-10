/**
 * $Id: LoginFailure.java 2593 2010-12-20 21:58:37Z john $
 */
package cl.k12.core.model;


/**
 * @author john
 *
 */
public enum LoginFailure {
	/**
	 * En realidad el login no ha fallado, solo se necesita que el usuario se loguee para poder continuar
	 */
	LOGIN_REQUIRED("LHR"),
	/**
	 * Es requerido validacion por captcha para poder procesar login
	 */
	CAPTCHA_REQUIRED("SIN"),
	/**
	 * Falta información (tal vez campos vacios?)
	 */
	DATA_REQUIRED("LAX"),
	/**
	 * Datos incorrectos, como nombre de usuario o contraseña
	 */
	WRONG_DATA("SCL"),
	/**
	 * El usuario está inactivo
	 */
	INACTIVE_USER("HND"),
	/**
	 * Ha ocurrido un error interno, como con base de datos
	 */
	INTERNAL_ERROR("PEK"),
	/**
	 * Por alguna razon no se pudo chequear el login. Esto no debiera ocurrir
	 */
	CHECK_ERROR("BKK"),
	/**
	 * El usuario esta actualmente logueado
	 */
	WAS_LOGUED_IN_BUT_NOW_DOESNT_THANKS_TO_RAUL("PHL"),
	;
	
	private final String code;

	private LoginFailure(final String code) {
		this.code = code;
	}
	
	public String encode() {
		return code;
	}
	/* (non-Javadoc)
	 * @see java.lang.Enum#toString()
	 */
	@Override
	public String toString() {
		return code;
	}
	
	public static LoginFailure decode(String encoded) {
		for (LoginFailure lf : values()) {
			if (lf.code.equalsIgnoreCase(encoded)) {
				return lf;
			}
		}
		return null;
	}
	public static String encode(LoginFailure lf) {
		return lf == null ? null : lf.code;
	}
}
