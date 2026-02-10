package cl.k12.core.model;

import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.LocalizedMessages;

/**
 * Se espera que un objeto moderable:
 * <ul>
 * 	<li>Sea una entidad de hibernate, es decir, se pueda operar con el Session de Hibernate</li>
 * 	<li>Entregue un id único para esa entidad con {@link #getId()}</li>
 * 	<li>Entregue el recurso al cual pertenece (o null si no pertenece a ninguno)</li>
 * 	<li>Entregue la clase original de la entidad (debe ser casteable a esa clase y esa clase debe corresponder a una entidad válida). {@link #getEntityClass()}</li>
 * 	<li>Inicialmente no esté publicado (es decir, {@link #isPublished()} entregue siempre false). Luego de llamarle el método {@link #publish()},
 * 		{@link #isPublished()} debe retornar siempre true. Esto también debe persistir con la entidad</li>
 * </ul>
 * @author John Owen
 *
 */
public interface Moderable {
	
	/**
	 * Entrega el id de la entidad
	 * @return el id de la entidad
	 */
	public long getId();
	
	/**
	 * La clase de la entidad
	 * @return la clase de la entidad
	 */
	public Class<?> getEntityClass();
	
	/**
	 * El recurso al cual pertenece esta entidad o null si no hay ninguno
	 * @return el recurso al cual pertenece esta entidad o null si no hay ninguno
	 */
	public Resource getParentResource();
	
	/**
	 * Retorna true si y solo si esta entidad ya fue publicada.
	 * @return true si y solo si esta entidad ya fue publicada.
	 */
	public boolean isPublished();
	
	/**
	 * Marca esta entidad como publicada
	 */
	public void publish();
	
	/**
	 * Entrega algun nombre o mensaje orientado al usuario que le permita identificar en cierta forma esta entidad (nombre, descripción, ... etc)
	 * @param local el servicio de mensajes localizados
	 * @return el nombre localizado de esta entidad.
	 */
	public String getLocalizedName(LocalizedMessages local);
}
