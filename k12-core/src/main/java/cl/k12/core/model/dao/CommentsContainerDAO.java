package cl.k12.core.model.dao;

import cl.k12.core.model.entities.CommentsContainer;

public interface CommentsContainerDAO extends SitedGenericDAO<CommentsContainer, Long> {

	public CommentsContainer getCommentsFor(long forId, String forClass);
	
}
