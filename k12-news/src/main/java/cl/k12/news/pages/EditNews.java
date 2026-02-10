package cl.k12.news.pages;

import java.text.Format;
import java.util.HashMap;
import java.util.Map;

import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;

import cl.k12.core.components.InPlaceEditor;
import cl.k12.core.components.MultipleToggle.MultipleToggleResponse;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.Action;
import cl.k12.core.model.Commentable;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.core.util.FormatUtils;
import cl.k12.news.dao.NewsPostDAO;
import cl.k12.news.dao.impl.NewsPostHibernateDAO;
import cl.k12.news.entities.News;
import cl.k12.news.entities.NewsPost;
import cl.k12.news.model.PostStatus;

@Import(stylesheet="${news.css}/news.css", library = "${news.js}/news.js")
public class EditNews {
	
	private static final Map<PostStatus, String> statusCSSClasses = new HashMap<PostStatus, String>();

	static {
		statusCSSClasses.put(PostStatus.HIDDEN, "no-post");
		statusCSSClasses.put(PostStatus.PUBLISHED, "post");
		statusCSSClasses.put(PostStatus.HIGHLIGHTED, "leading-post");
	}

	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private DAOFactory factory;
	
	@Property
	private News news;
	
	@Property
	private NewsPost currentPost;
	
	@SuppressWarnings("unused")
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String infoMessage;
	@SuppressWarnings("unused")
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String warningMessage;
	@SuppressWarnings("unused")
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String errorMessage;
	@SuppressWarnings("unused")
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String successMessage;
	
	@Inject
	private AccessControlManager accessControlManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	
	@Property(write=false)
	private ValueEncoder<NewsPost> encoder = new ValueEncoder<NewsPost>() {
		
		@Override
		public NewsPost toValue(String clientValue) {
			NewsPost post = factory.getSitedDAO(NewsPostHibernateDAO.class).doRetrieve(Long.parseLong(clientValue), false);
			return post;
		}
		
		@Override
		public String toClient(NewsPost value) {
			return String.valueOf(value.getId());
		}
	};

	@Inject
	@Property(write=false)
	private Messages messages;
	
	@SuppressWarnings("unused")
	@Component(parameters = {"value=news.title", "context=news.id", "size=10", "elementId=prop:news.id"})
	private InPlaceEditor newsTitleEditor;
	
	Object onActivate(long newsId) {
		try {
			news = (News)resourceManager.get(newsId,ResourceVersion.NEXT);
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		try {
			accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), news);
			if (!accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), news)) {
				warningMessage = messages.get("noModeratedEditing");
			}
		} catch (ActionCheckFailureException e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}

	Object onActivate() {
		return errorPage.setMessage("No se especificó qué diario mural editar.");
	}

	Object onPassivate() {
		if(news != null) {
			return news.getId();
		} else {
			return null;
		}
	}

	MultipleToggleResponse onValueToggled(long postId, PostStatus newStatus) throws ActionCheckFailureException {
		currentPost = factory.getSitedDAO(NewsPostHibernateDAO.class).doRetrieve(postId, false);
		if (!currentPost.getNewsParent().equals(news)) {
			throw new ActionCheckFailureException(CoreAction.EDIT_RESOURCE.toAction(), messages.get("noPermissionsToChangePost"));
		}
		if (currentPost != null) {
			currentPost.setStatus(newStatus);
			factory.commit();
			RenderDecorator rd = new RenderDecorator();
			rd.addCustomValue("callback", "K12.News.updatePostStatusInList");
			rd.addCustomValue("callbackParams", new JSONObject().put("newStatusText", messages.get(newStatus.name())).toCompactString());
			return new MultipleToggleResponse(rd, newStatus);
		} else {
			throw new RuntimeException(messages.get("noPostException"));
		}
	}
	
	Commentable onLoadCommentable(long postId) throws ActionCheckFailureException {
		NewsPostDAO postsDao = factory.getSitedDAO(NewsPostHibernateDAO.class);
		NewsPost post = postsDao.doRetrieve(postId, false);
		if (news.equals(post.getNewsParent())) {
			return post;
		}
		throw new ActionCheckFailureException(CoreAction.EDIT_RESOURCE.toAction(), messages.get("noPermissionsToChangePost"));
	}
	
	@OnEvent(value = InPlaceEditor.SAVE_EVENT,component="newsTitleEditor")
	boolean actionFromNewsTitleEditor(long id, String newName) throws DatabaseException {
		executeActionFromNewsTitleEditor(id, newName);
		return false;
	}

	void onClickFromActivateComments() {
	//		onActivate(newsId);
			try {
				accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), news);
				news.setSupportComments(true);
				factory.commit();
			} catch (ActionCheckFailureException e) {
	//			errorMessage = e.getLocalizedMessage(); //actualmente esto solo genera ruido, pues se ignora por ajax
			}
		}

	void onClickFromDisableComments() {
	//		onActivate(newsId);
			try {
				accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), news);
				news.setSupportComments(false);
				factory.commit();
			} catch (ActionCheckFailureException e) {
	//			errorMessage = e.getLocalizedMessage(); //actualmente esto solo genera ruido, pues se ignora por ajax
			}
		}

	void onClickFromActivateAnonymousComments() {
	//		onActivate(newsId);
			try {
				accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), news);
				news.setSupportAnonymousComments(true);
				factory.commit();
			} catch (ActionCheckFailureException e) {
	//			errorMessage = e.getLocalizedMessage(); //actualmente esto solo genera ruido, pues se ignora por ajax
			}
		}

	void onClickFromDisableAnonymousComments() {
	//		onActivate(newsId);
			try {
				accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), news);
				news.setSupportAnonymousComments(false);
				factory.commit();
			} catch (ActionCheckFailureException e) {
	//			errorMessage = e.getLocalizedMessage(); //actualmente esto solo genera ruido, pues se ignora por ajax
			}
		}

	public String getRowClass() {
		return statusCSSClasses.get(currentPost.getStatus());
	}
	
	public Class<PostStatus> getPostStatusClass() {
		return PostStatus.class;
	}
	
	public Format getToolTipDateFormat() {
		return FormatUtils.getDateTimeFormat();
	}
	public Format getDateFormat() {
		return FormatUtils.getMiniDateFormat();
	}
	
	public String getCompletePostPublishedDate() {
		return getToolTipDateFormat().format(currentPost.getPublishedDate());
	}
	
	public boolean getActivateComments() {
		return true;
	}
	
	public boolean getDisableComments() {
		return false;
	}
	
	public boolean getActivateAnonymousComments() {
		return true;
	}
	
	public boolean getDisableAnonymousComments() {
		return false;
	}
	
	public boolean isCanAdminComments() {
		return accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), news);
	}
	
	private void executeActionFromNewsTitleEditor(long newsId, String newTitle) throws DatabaseException {
			try {
				accessControlManager.check(CoreAction.PUBLISH_RESOURCE.toAction(), news);
				news = (News)resourceManager.get(newsId,ResourceVersion.NEXT);
				news.setTitle(newTitle);
				factory.commit();
			} catch (ActionCheckFailureException e) {
	//			errorMessage = e.getLocalizedMessage(); //actualmente esto solo genera ruido, pues se ignora por ajax
			} catch (Exception e) {
				throw new DatabaseException("No pudimos cambiarle el título!");
			}
		}
	
}
