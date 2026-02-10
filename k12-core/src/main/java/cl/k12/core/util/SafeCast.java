/**
 * $Id: SafeCast.java 1889 2010-03-29 18:48:23Z john $
 */
package cl.k12.core.util;

import org.hibernate.proxy.HibernateProxy;

/**
 * @author john
 *
 */
public final class SafeCast {

	private SafeCast() {}
	
	/**
	 * Si el objeto es un proxy a una entidad, retorna la entidad real; en caso
	 * contrario, retorna el mismo objeto entregado.
	 * @param <T>
	 * @param object
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static <T> T unproxy(T object) {
		if (object != null && object instanceof HibernateProxy ) {
			object =  (T)( ( HibernateProxy ) object ).getHibernateLazyInitializer().getImplementation();
		}
		return object;
	}
	
	@SuppressWarnings("unchecked")
	public static <T, S extends T>  S cast(T object) throws ClassCastException {
		object = unproxy(object);
		return (S) object;
	}
	public static <T, S extends T>  S cast(T object, Class<S> clazz) throws ClassCastException {
		object = unproxy(object);
		return clazz.cast(object);
	}
	
	public static <T, S extends T> boolean is(T object, Class<S> clazz) {
		if (object == null) {
			return false;
		}
		object = unproxy(object);
		Class<?> realClass = object.getClass();
		return clazz.isAssignableFrom(realClass);
	}
}
