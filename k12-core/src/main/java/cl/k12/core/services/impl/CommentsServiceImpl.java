package cl.k12.core.services.impl;

import org.apache.tapestry5.ioc.Invokable;
import org.apache.tapestry5.ioc.services.ParallelExecutor;
import org.chenillekit.hibernate.utils.QueryParameter;

import ac.simons.akismet.AkismetException;

import cl.k12.core.exceptions.CommentsException;
import cl.k12.core.model.Commentable;
import cl.k12.core.model.CommentsState;
import cl.k12.core.model.dao.CommentDAO;
import cl.k12.core.model.dao.CommentsContainerDAO;
import cl.k12.core.model.dao.impl.CommentHibernateDAO;
import cl.k12.core.model.dao.impl.CommentsContainerHibernateDAO;
import cl.k12.core.model.entities.Comment;
import cl.k12.core.model.entities.CommentsContainer;
import cl.k12.core.services.CommentsService;
import cl.k12.core.services.DAOFactory;
import cl.quilt.tapestry.akismet.services.Akismet;

public class CommentsServiceImpl implements CommentsService {

	private DAOFactory factory;

	private CommentsContainerDAO commentsContainerDAO;
	
	private CommentDAO commentDAO;
	
	private Akismet<Comment> akismet;
	
	private ParallelExecutor parallelExecutor;

	public CommentsServiceImpl(DAOFactory factory, Akismet<Comment> akismet, ParallelExecutor parallelExecutor) {
		this.factory = factory;
		commentsContainerDAO = factory.getSitedDAO(CommentsContainerHibernateDAO.class);
		commentDAO = factory.getSitedDAO(CommentHibernateDAO.class);
		this.akismet = akismet;
		this.parallelExecutor = parallelExecutor;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.core.services.CommentsService#getOrCreateCommentsFor(cl.k12.core
	 * .model.Commentable)
	 */
	@Override
	public CommentsContainer getOrCreateCommentsFor(Commentable commentable) throws CommentsException {
		try {
			CommentsContainer commentsContainer = commentsContainerDAO.getCommentsFor(commentable.getId(), commentable.getCommentableClass()
					.getCanonicalName());
			if (commentsContainer == null) {
				return startCommenting(commentable);
			}
			return commentsContainer;
		} catch (Exception e) {
			throw new CommentsException(e);
		}
	}

	public CommentsContainer getCommentsFor(Commentable commentable) {
		try {
			return commentsContainerDAO.getCommentsFor(commentable.getId(), commentable.getCommentableClass().getCanonicalName());
		} catch (Exception e) {
			return null;
		}
	}

	public CommentsContainer startCommenting(Commentable commentable) throws CommentsException {
		CommentsContainer commentsContainer = new CommentsContainer();
		commentsContainer.setTarget(commentable);
		commentsContainer.setState(CommentsState.ANONYMOUS);
		try {
			saveComments(commentsContainer);
			return commentsContainer;
		} catch (Exception e) {
			throw new CommentsException(e);
		}
	}

	public void saveComments(CommentsContainer comments) throws CommentsException {
		try {
			commentsContainerDAO.doSave(comments);
			factory.commit();
		} catch (Exception e) {
			throw new CommentsException(e);
		}
	}

	public void addCommentTo(Commentable commentable, Comment comment) throws CommentsException {
		CommentsContainer commentsContainer = getCommentsFor(commentable);
		if (commentsContainer == null) {
			throw new CommentsException("No comments.");
		}
		addCommentTo(commentsContainer, comment);
	}

	@Override
	public void addCommentTo(CommentsContainer commentsContainer, Comment comment) {
		commentsContainer.addComment(comment);
		factory.flush();
	}

	public void deleteCommentOn(Commentable commentable, long commentId) throws CommentsException {
		CommentsContainer commentsContainer = getCommentsFor(commentable);
		if (commentsContainer == null) {
			throw new CommentsException("No comments");
		}
		deleteCommentOn(commentsContainer, commentId);
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.services.CommentsService#deleteCommentOn(cl.k12.core.model.entities.CommentsContainer, long)
	 */
	@Override
	public void deleteCommentOn(CommentsContainer commentsContainer, long commentId) throws CommentsException {
		try {
			Comment toDelete = commentDAO.doRetrieve(commentId, false);
			if (toDelete.getContainer().getId() != commentsContainer.getId()) {
				throw new CommentsException("Comment doesn't belong to container");
			}
			commentsContainer.getComments().remove(toDelete);
			commentDAO.doDelete(toDelete);
			factory.flush();
		} catch (Exception e) {
			throw new CommentsException(e);
		}
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.CommentsService#deleteAllSpamOn(cl.k12.core.model.entities.CommentsContainer)
	 */
	@Override
	public void deleteAllSpamOn(CommentsContainer commentsContainer) throws CommentsException {
		try {
			commentDAO.deleteByQuery("DELETE FROM Comment AS c WHERE c.container = :container AND c.spam = true", new QueryParameter("container", commentsContainer));
		} catch (Exception e) {
			throw new CommentsException(e);
		}
			
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.CommentsService#markSpam(cl.k12.core.model.entities.Comment)
	 */
	@Override
	public void markSpam(final Comment comment) {
		comment.setSpam(true);
		factory.commit();
		parallelExecutor.invoke(new Invokable<Void>() {

			@Override
			public Void invoke() {
				try {
					akismet.submitSpam(comment);
				} catch (AkismetException e) {
					// doesn't matter
				}
				return null;
			}
			
		});
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.CommentsService#markHam(cl.k12.core.model.entities.Comment)
	 */
	@Override
	public void markHam(final Comment comment) {
		comment.setSpam(false);
		factory.commit();
		parallelExecutor.invoke(new Invokable<Void>() {

			@Override
			public Void invoke() {
				try {
					akismet.submitHam(comment);
				} catch (AkismetException e) {
					// doesn't matter
				}
				return null;
			}
			
		});
	}

}
