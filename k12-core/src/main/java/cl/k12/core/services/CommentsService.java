package cl.k12.core.services;

import cl.k12.core.exceptions.CommentsException;
import cl.k12.core.model.Commentable;
import cl.k12.core.model.entities.Comment;
import cl.k12.core.model.entities.CommentsContainer;

public interface CommentsService {

	/**
	 * Obtiene los comentarios para un objeto dado. Si no existen, los crea con {@link #startCommenting(Commentable)}
	 * @param commentable
	 * @return El objeto {@link CommentsContainer} asociado a {@link Commentable} o null si éste no existe
	 */
	public CommentsContainer getCommentsFor(Commentable commentable);
	
	/**
	 * Obtiene los comentarios para un objeto dado. Si no existen, los crea con {@link #startCommenting(Commentable)}
	 * @param commentable
	 * @return El objeto {@link CommentsContainer} asociado a {@link Commentable} o null si éste no existe
	 * @throws CommentsException si no existe el contenedor de comentarios y no puede crearlo
	 */
	public CommentsContainer getOrCreateCommentsFor(Commentable commentable) throws CommentsException;
	
	/**
	 * Guarda el {@link CommentsContainer} asociado al objeto {@link Commentable} para guardar cambios en la
	 * configuración del {@link CommentsContainer}. Por ejemplo, que ya no esté activo ({@link CommentsContainer#getActive()})
	 * @param comments
	 * @throws CommentsException 
	 */
	public void saveComments(CommentsContainer comments) throws CommentsException;
	
	/**
	 * Crea un {@link CommentsContainer} asociado al {@link Commentable} para que se puedan empezar a publicar mensajes.
	 * Si ya tiene un contenedor de comentarios, entonces no hace nada.
	 * @param commentable
	 * @return la instancia de {@link CommentsContainer} asociada.
	 * @throws CommentsException si no puede crear el contenedor de comentarios
	 */
	public CommentsContainer startCommenting(Commentable commentable) throws CommentsException;
	
	/**
	 * Inserta un nuevo comentario en el objeto {@link Commentable} dado. Si el objeto aún no tiene asociado un 
	 * {@link CommentsContainer} entonces se lanzará una exception.
	 * @param commentable
	 * @param comment
	 */
	public void addCommentTo(Commentable commentable, Comment comment) throws CommentsException;
	
	/**
	 * Inserta un nuevo comentario en el {@link CommentsContainer} dado.
	 * @param commentsContainer
	 * @param comment
	 */
	public void addCommentTo(CommentsContainer commentsContainer, Comment comment);
	
	/**
	 * Elimina un {@link Comment} asociado a un objeto.
	 * @param commentable
	 * @param commentId Id del {@link Comment} a eliminar.
	 * @throws CommentsException si no hay un contenedor de comentarios asociado o si el id de comentario no existe en este contenedor
	 */
	public void deleteCommentOn(Commentable commentable, long commentId) throws CommentsException;
	
	/**
	 * Elimina un {@link Comment} asociado a un {@link CommentsContainer}.
	 * @param commentable
	 * @param commentId Id del {@link Comment} a eliminar.
	 * @throws CommentsException si no existe el id de comentario en este contenedor
	 */
	public void deleteCommentOn(CommentsContainer commentsContainer, long commentId) throws CommentsException;
	
	/**
	 * Elimina todos los spam asociados a un {@link CommentsContainer}
	 * @param commentsContainer
	 * @throws CommentsException
	 */
	public void deleteAllSpamOn(CommentsContainer commentsContainer) throws CommentsException;
	
	/**
	 * Marca un comentario como Spam
	 * @param comment
	 */
	public void markSpam(final Comment comment);
	
	/**
	 * Marca un comentario como Ham
	 * @param comment
	 */
	public void markHam(final Comment comment);
}
