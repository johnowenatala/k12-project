package cl.k12.core.components;

import java.text.Format;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.SymbolConstants;
import org.apache.tapestry5.annotations.Cached;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.grid.GridDataSource;
import org.apache.tapestry5.grid.SortConstraint;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Invokable;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.ioc.services.ParallelExecutor;
import org.apache.tapestry5.services.Request;
import org.slf4j.Logger;

import ac.simons.akismet.AkismetException;
import cl.k12.core.exceptions.CommentsException;
import cl.k12.core.model.Commentable;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.dao.CommentDAO;
import cl.k12.core.model.dao.impl.CommentHibernateDAO;
import cl.k12.core.model.entities.Comment;
import cl.k12.core.model.entities.CommentsContainer;
import cl.k12.core.model.entities.Person;
import cl.k12.core.model.entities.User;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.CommentsService;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.PersonManager;
import cl.k12.core.util.Encrypter;
import cl.k12.core.util.FormatUtils;
import cl.quilt.tapestry.akismet.services.Akismet;

public class CommentsWidget {

	private static final String gravatarBaseURL = "http://www.gravatar.com/avatar/HASH?r=g&d=mm&s=70";

	@Inject
	private CommentsService service;

	@Inject
	private UserSessionState userSessionState;

	@Inject
	private Request request;

	@Inject
	private DAOFactory daoFactory;

	@Inject
	private Akismet<Comment> akismet;

	@Inject
	private PersonManager personManager;

	@Inject
	private Logger logger;

	@Inject
	private HttpServletRequest httpServletRequest;

	@Inject
	private ParallelExecutor executor;

	@Inject
	private UserSessionState sessionState;

	@Inject
	private Messages messages;

	@InjectComponent
	private Zone commentsZone;

	@InjectComponent
	private PaginatedLoop commentsLoop;

	@InjectComponent
	private AnonymousUserCompiler anonymousUserCompiler;

	@Inject
	@Symbol(SymbolConstants.PRODUCTION_MODE)
	private boolean productionMode;

	@Parameter(allowNull = false, required = true)
	@Property
	private Commentable _for;

	@Parameter
	private boolean canAdmin = false;

	@SuppressWarnings("unused")
	@Persist(PersistenceConstants.CLIENT)
	@Property(write = false)
	private boolean viewSpams;

	@Property(write = false)
	private CommentsContainer commentsContainer;

	@Property
	private Comment newComment;

	@Property
	private Comment currentComment;

	@Property(write = false)
	private boolean anonymous;

	@Property(write = false)
	private User user;

	private boolean dataSetup = false;

	void onProgressiveDisplay() {
		setupData();
	}

	void onPrepareForSubmitFromPublishComment() {
		setupData();
	}

	void onPrepareFromPublishComment() {
		newComment = new Comment();
	}

	Object onValidateFromPublishComment() {
		RenderDecorator rd = new RenderDecorator();
		if (isCanComment()) {
			return null;
		}
		if (!commentsContainer.isActive()) {
			return rd.error(messages.get("inactiveComments"));
		}
		if (anonymous && !commentsContainer.isAllowAnonymous()) {
			return rd.error(messages.get("mustBeRegisteredToComment"));
		}
		return null;
	}

	Object onToggleSpams(boolean viewSpams) {
		this.viewSpams = viewSpams && isShowAdministration();
		setupData();
		return commentsZone.getBody();
	}

	@CommitAfter
	Object onSuccessFromPublishComment() {
		RenderDecorator rd = new RenderDecorator(commentsZone.getBody());
		commentsContainer = service.getCommentsFor(_for);

		completeComment(newComment);

		boolean spam = false;
		try {
			if (productionMode) {
				spam = akismet.commentCheck(newComment);
			}
		} catch (AkismetException e) {
			// no hay mucho que hacer...
			logger.warn("Ocurrió un error al conectarse al servicio de Akismet (TypePad, probablemente)", e);
		}
		newComment.setSpam(spam);
		service.addCommentTo(commentsContainer, newComment);
		daoFactory.flush();
		commentsLoop.setCurrentPageToLast();

		if (request.isXHR()) {
			return rd;
		}
		return null;
	}

	@CommitAfter
	Object onDeleteComment(long commentId) {
		setupData();
		RenderDecorator rd = new RenderDecorator(commentsZone.getBody());
		try {
			if (isShowAdministration()) {
				service.deleteCommentOn(_for, commentId);
				rd.success(messages.get("commentEliminated"));
			} else {
				rd.error(messages.get("noPermissionsToModify"));
			}
		} catch (CommentsException e) {
			logger.error("Error al eliminar un comentario.", e);
			rd.error(messages.get("em-commentNotDeleted"));
		}
		if (request.isXHR()) {
			return rd;
		}
		return null;
	}
	
	@CommitAfter
	Object onDeleteAllSpam() {
		setupData();
		RenderDecorator rd = new RenderDecorator(commentsZone.getBody());
		try {
			if (isShowAdministration()) {
				service.deleteAllSpamOn(commentsContainer);
				rd.success(messages.get("spamCommentsEliminated"));
			} else {
				rd.error(messages.get("noPermissionsToModify"));
			}
		} catch (CommentsException e) {
			logger.error("Error al eliminar un comentario.", e);
			rd.error(messages.get("em-spamCommentsNotDeleted"));
		}
		if (request.isXHR()) {
			return rd;
		}
		return null;
	}

	@CommitAfter
	Object onMarkSpamComment(final Comment comment) {
		setupData();
		RenderDecorator rd = new RenderDecorator(commentsZone.getBody());
		if (isShowAdministration()) {
			comment.setSpam(true);
			if (productionMode) {
				executor.invoke(new Invokable<Void>() {
					public Void invoke() {
						try {
							akismet.submitSpam(comment);
						} catch (AkismetException e) {
							e.printStackTrace();
						}
						return null;
					}
				});
			}
			rd.success(messages.get("commentSpam"));
		} else {
			rd.error(messages.get("noPermissionsToModify"));
		}
		if (request.isXHR()) {
			return rd;
		}
		return null;
	}

	@CommitAfter
	Object onMarkHamComment(final Comment comment) {
		setupData();
		RenderDecorator rd = new RenderDecorator(commentsZone.getBody());
		if (isShowAdministration()) {
			comment.setSpam(false);
			if (productionMode) {
				executor.invoke(new Invokable<Void>() {
					public Void invoke() {
						try {
							akismet.submitHam(comment);
						} catch (AkismetException e) {
							e.printStackTrace();
						}
						return null;
					}
				});
			}
			rd.success(messages.get("commentHam"));
		} else {
			rd.error(messages.get("noPermissionsToModify"));
		}
		if (request.isXHR()) {
			return rd;
		}
		return null;
	}

	@Cached
	public GridDataSource getNotSpamCommentsSource() {
		return getCommentsSource(true);
	}

	@Cached
	public GridDataSource getSpamCommentsSource() {
		return getCommentsSource(false);
	}

	public List<Comment> getComments(boolean notSpam) {
		return notSpam ? getCleanComments() : getSpamComments();
	}

	@Cached
	public boolean isCanComment() {
		return commentsContainer.isAllowAnonymous() ||	// si todos pueden 
				(commentsContainer.isActive() && !anonymous) || // si está activo y el usuario no es anónimo
				isShowAdministration(); // o si un admin está viendo la interfaz de administración
	}

	/**
	 * Entrega la URL de gravatar de una persona
	 * @param person
	 * @return
	 */
	public String getPersonGravatarURL(Person person) {
		return getGravatarURL(person.getEmail());
	}

	/**
	 * Entrega la URL de gravatar del usuario actual (incluso si es anónimo)
	 * @return
	 */
	public String getUserGravatarURL() {
		if (anonymous) {
			return gravatarBaseURL;
		}
		return getGravatarURL(user.getEmail());
	}

	public String getCurrentCommentDate() {
		return getDateFormat().format(currentComment.getCreatedAt());
	}

	@Cached
	public boolean isShowAdministration() {
		return canAdmin && sessionState.isEditMode();
	}

	public String getSpamCommentsSummary() {
		return messages.format("spamCommentsSummary", getSpamCommentsSource().getAvailableRows());
	}

	public String getCommentsSummary() {
		return messages.format("commentsSummary", getNotSpamCommentsSource().getAvailableRows());
	}
	
	@Cached
	public boolean isShowComments() {
		return !commentsContainer.isHidden() || isShowAdministration();
	}
	
	@Cached
	public String getCantCommentMessage() {
		if (!isCanComment()) {
			if (!commentsContainer.isActive()) {
				return messages.get("commentsClosed");
			} else {
				return messages.get("youCantComment");
			}
		}
		return null;
	}

	@Cached
	private List<Comment> getSpamComments() {
		return getCommentDAO().getSpamCommentsOf(commentsContainer);
	}

	private void completeComment(Comment comment) {
		Person author = null;
		if (anonymous) {
			author = personManager.getOrCreatePersonFor(anonymousUserCompiler.getAnonymousUser());
		} else {
			author = personManager.getOrCreatePersonFor(user);
		}
		comment.setAuthor(author);
		comment.setContainer(commentsContainer);
		comment.setReferer(httpServletRequest.getHeader("Referer"));
		comment.setUserAgent(httpServletRequest.getHeader("User-Agent"));
		comment.setUserIp(httpServletRequest.getRemoteAddr());
		comment.onCreate();
		comment.onUpdate();
	}

	private GridDataSource getCommentsSource(final boolean notSpam) {
		setupData();
		GridDataSource commentsSource = new GridDataSource() {

			private List<Comment> comments = new ArrayList<Comment>();

			private int startIndex = 0;

			@Override
			public void prepare(int startIndex, int endIndex, List<SortConstraint> sortConstraints) {
				this.startIndex = startIndex;
				List<Comment> allComments = getComments(notSpam);
				int size = allComments.size();
				comments = allComments.subList(startIndex, endIndex < size ? endIndex + 1 : size);
			}

			@Override
			public Object getRowValue(int index) {
				return comments.get(index - startIndex);
			}

			@SuppressWarnings("rawtypes")
			@Override
			public Class getRowType() {
				return Comment.class;
			}

			@Override
			public int getAvailableRows() {
				return getComments(notSpam).size();
			}
		};
		return commentsSource;
	}

	private String getGravatarURL(String email) {
		return gravatarBaseURL.replace("HASH", Encrypter.MD5(email));
	}

	@Cached
	private Format getDateFormat() {
		return FormatUtils.getDateTimeFormat();
	}

	@Cached
	private List<Comment> getCleanComments() {
		return getCommentDAO().getCleanCommentsOf(commentsContainer);
	}

	@Cached
	private CommentDAO getCommentDAO() {
		return daoFactory.getGenericDAO(CommentHibernateDAO.class);
	}

	private void setupData() {
		if (dataSetup) {
			return;
		}
		dataSetup = true;
		try {
			commentsContainer = service.getOrCreateCommentsFor(_for);
		} catch (CommentsException e) {
			e.printStackTrace();
		} finally {
			if (commentsContainer == null) {
				return;
			}
		}

		if (isShowComments()) {
			user = userSessionState.getCurrentUser();
			anonymous = !userSessionState.isLoggedIn();
		}
	}

}
