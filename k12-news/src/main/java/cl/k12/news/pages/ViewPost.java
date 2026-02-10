package cl.k12.news.pages;

import java.text.Format;

import org.apache.tapestry5.annotations.Cached;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.ResourceNotFoundException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.util.FormatUtils;
import cl.k12.news.dao.impl.NewsPostHibernateDAO;
import cl.k12.news.entities.News;
import cl.k12.news.entities.NewsPost;

@Import(stylesheet="${news.css}/news.css")
public class ViewPost {
	
	@Property
	private NewsPost post;
	
	@Property
	private News news;
	
	@Inject
	private DAOFactory factory;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	void onActivate(long newsId, long postId) throws AccessToResourceNotAllowedException {
		post = getDAO().doRetrieve(postId, false);
		news = post.getNewsParent();
		try {
			accessControlManager.check(CoreAction.VIEW_RESOURCE.toAction(), news, postId);
		} catch (ActionCheckFailureException e) {
			throw new AccessToResourceNotAllowedException(e.getMessage(), e);
		}
		if (post.getNewsParent().getId() != newsId) {
			post = null;
		}
	}
	
	void onActivate() throws ResourceNotFoundException {
		if(post == null) {
			throw new ResourceNotFoundException();
		}
	}
	
	Object[] onPassivate() {
		if(post != null && news != null) {
			return new Object[]{news.getId(), post.getId()};
		} else {
			return null;
		}
	}
	
	private SitedGenericDAO<NewsPost, Long> getDAO() {
		return factory.getSitedDAO(NewsPostHibernateDAO.class);
	}
		
	public Format getDateFormat() {
		return FormatUtils.getLongDateTimeFormat();
	}
	
	@Cached
	public boolean isEditPermissions() {
		return accessControlManager.hasAccess(CoreAction.EDIT_RESOURCE.toAction(), news);
	}

}
