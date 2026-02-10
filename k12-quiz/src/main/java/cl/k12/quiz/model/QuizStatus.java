/**
 * $Id: QuizStatus.java 2658 2011-01-05 20:42:20Z john $
 */
package cl.k12.quiz.model;

/**
 * 
 */
public enum QuizStatus {

	/**
	 * La prueba ha sido recien creada. No hay resultados, ni preguntas, ni puede ser rendida.
	 */
	CREATED,
	/**
	 * La prueba esta en estado en proceso de edición; no puede ser rendida y no hay resultados
	 */
	DESIGNING,
	/**
	 * La prueba aun puede ser cambiada pero esta a la espera de aprobacion para su publicacion.
	 * No puede ser rendida.
	 */
	AWAITING_APPROVAL,
	/**
	 * La prueba esta "cerrada", es decir, no se puede editar y puede tener resultados, pero
	 * actualmente no puede ser rendida (necesita estar abierta para ello)
	 */
	CLOSED,
	/**
	 * Similar a {@link #CLOSED}, solo que puede ser rendida.
	 */
	OPEN,
	
}
