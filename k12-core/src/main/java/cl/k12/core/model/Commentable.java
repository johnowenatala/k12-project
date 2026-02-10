package cl.k12.core.model;

public interface Commentable {
	
	/**
	 * Debe retornar el id de base de datos.
	 * @return
	 */
	public long getId();
	
	/**
	 * Debe retornar la clase REAL que es, no la modificada por hibernate o algún otro class loader.
	 * @return
	 */
	public Class<?> getCommentableClass();
}
