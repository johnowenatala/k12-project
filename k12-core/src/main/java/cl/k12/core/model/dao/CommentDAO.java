package cl.k12.core.model.dao;

import java.util.List;

import cl.k12.core.model.entities.Comment;
import cl.k12.core.model.entities.CommentsContainer;

public interface CommentDAO extends SitedGenericDAO<Comment, Long> {

	List<Comment> getCleanCommentsOf(CommentsContainer commentsContainer);
	
	List<Comment> getSpamCommentsOf(CommentsContainer commentsContainer);
	
}
