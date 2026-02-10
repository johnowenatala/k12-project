package cl.k12.news.pages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.internal.util.CollectionFactory;
import org.hibernate.HibernateException;

import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.EmbeddedResourceContainer;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.SimpleTextEmbeddedResourceContainer;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.news.dao.impl.NewsPostHibernateDAO;
import cl.k12.news.entities.News;
import cl.k12.news.entities.NewsPost;
import cl.k12.news.model.PostStatus;

@Import(stylesheet="${news.css}/news.css")
public class EditPost {

	@Property
	private NewsPost post;

	@Property
	private News news;

	@Property
	private boolean creating = false;

	@Property
	private boolean moreContentFlag;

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
	private DAOFactory factory;

	@Inject
	private ResourceManager resourceManager;

	@Inject
	private AccessControlManager accessControlManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	@Inject
	private Messages messages;
	
	private boolean wannaPublish;

	void onActivate(long newsId, long postId) {
		post = getDAO().doRetrieve(postId, false);
		news = post.getNewsParent();
		if (news.getId() != newsId) {
			post = null;
		}

	}

	Object onActivate(long newsId) {
		if (post == null) {
			try {
				news = (News) resourceManager.get(newsId, ResourceVersion.NEXT);
			} catch (UnhandleableException e) {
				return errorPage.setMessage(e.getLocalizedMessage());
			} catch (DatabaseException e) {
				return errorPage.setMessage(e.getLocalizedMessage());
			}
			creating = true;
			post = new NewsPost();
			post.setNewsParent(news);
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
		if (post == null)
			return null;
		if (post.getId() > 0) {
			return new Object[] { news.getId(), post.getId() };
		} else if (news != null) {
			return news.getId();
		} else {
			return null;
		}
	}

	void onSelectedFromHide() {
		post.setStatus(PostStatus.HIDDEN);
	}

	void onSelectedFromPublish() {
		wannaPublish = true;
	}

	void onPrepareFromCreateNewPost() {
		if (post.getId() == 0) {
			post = new NewsPost();
			post.setContent(new SimpleTextEmbeddedResourceContainer());
			post.setMoreContent(new SimpleTextEmbeddedResourceContainer());
			post.setNewsParent(news);
		}
		if (post.getMoreContent().getText() == null || post.getMoreContent().getText().length() <= 0) {
			moreContentFlag = false;
		} else {
			moreContentFlag = true;
		}
	}

	private SitedGenericDAO<NewsPost, Long> getDAO() {
		return factory.getSitedDAO(NewsPostHibernateDAO.class);
	}

	@Inject
	private UserManager userManager;

	@Inject
	private HibernateSessionManager hsm;

	@Inject
	private EmbeddedResourceManager embeddedResourceManager;

	void onSuccessFromCreateNewPost() {

		if (wannaPublish) {
			if (accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), news)) {
				post.setStatus(PostStatus.PUBLISHED);
			} else {
				errorMessage = messages.get("noModeratedEditing");
			}
		}
		post.setPublishedBy(userManager.getCurrentUser());
		post.setModifiedDate(new Date());
		post.setPublishedDate(new Date());
		
		if (!moreContentFlag) {
			post.getMoreContent().setText("");
		}
		List<EmbeddedResourceContainer> containers = CollectionFactory.newList();
		containers.add(post.getMoreContent());
		containers.add(post.getContent());
		try {
			hsm.getSession().save(post);
			embeddedResourceManager.save(containers, news, getTextEmbeddableResourceTypes());
			hsm.getSession().save(post);
			hsm.commit();
			successMessage = "Diario mural guardado exitosamente.";
		} catch (CantHandleEmbeddedResourceTypeException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (HibernateException e) {
			errorMessage = "Ups! El Diario mural no se pudo guardar.";
		}
	}

	@Inject
	private Configuration config;

	protected List<EmbeddedResourceType> getTextEmbeddableResourceTypes() {
		List<EmbeddedResourceType> wantedTypes = Arrays.asList(config.getLatestAvailableEmbeddedResourceType("Image"),
				config.getLatestAvailableEmbeddedResourceType("Flash"));
		List<EmbeddedResourceType> availableTypes = new ArrayList<EmbeddedResourceType>();
		for (EmbeddedResourceType embeddedResourceType : wantedTypes) {
			if (embeddedResourceType != null) {
				availableTypes.add(embeddedResourceType);
			}
		}
		return availableTypes;
	}

	public String getSaveText() {
		if (creating) {
			return "Crear";
		} else {
			return "Guardar";
		}
	}
	public boolean getCanPublish() {
		return accessControlManager.hasAccess(CoreAction.PUBLISH_RESOURCE.toAction(), news);
	}
}
