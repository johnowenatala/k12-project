package cl.k12.quiz.pages;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.components.AnonymousUserCompiler;
import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.quiz.model.QuizStatus;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.Result;
import cl.k12.quiz.services.QuizManager;

@Import(stylesheet="${quiz.css}/quiz.css", library={"${core.js}/core.js","${quiz.js}/quiz.js"})
public class TakeQuiz {

	@Property(write=false)
	private Quiz quiz;
	
	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	@Inject
	private Messages messages;
	
	@InjectComponent
	private AnonymousUserCompiler anonymousUserCompiler;
	
	@Property(write=false)
	private Result result;

	@Inject
	private QuizManager manager;

	@Inject
	private Block userQuizSetup;

	@Inject
	private Block userQuizResolving;

	@Inject
	private UserSessionState userSessionState;

	Object onActivate(long quizId) throws DatabaseException, UnhandleableException, AccessToResourceNotAllowedException {
		quiz = (Quiz) resourceManager.get(quizId, ResourceVersion.CURRENT);
		try {
			accessControlManager.check(CoreAction.VIEW_RESOURCE.toAction(), quiz);
		} catch (ActionCheckFailureException e) {
			throw new AccessToResourceNotAllowedException(e.getMessage(), e);
		}
		if (!isCapableOfAnswerThisQuiz()) {
			throw new AccessToResourceNotAllowedException(messages.get("noAccessToQuiz"));
		}
		return true;
	}
	
	Object onActivate() throws ResourceException {
		throw new ResourceException(messages.get("noQuiz"));
	}

	Quiz onPassivate() {
		return quiz;
	}

	@CommitAfter
	Block onSuccessFromUserQuizSetupInfo() {
		result = manager.createResultFor(quiz, anonymousUserCompiler.getAnonymousUser());
		return userQuizResolving;
	}
	
	Block onFailureFromUserQuizSetupInfo() {
		return userQuizSetup;
	}
	
	public Block getUserTakingQuiz() {
		return result != null ? userQuizResolving : userQuizSetup;
	}
	
	public boolean isQuizOpen() {
		return quiz.getStatus() == QuizStatus.OPEN;
	}

	private boolean isCapableOfAnswerThisQuiz() {
		return userSessionState.isLoggedIn() || quiz.isAllowAnonymousUsers();
	}

	public boolean isAnonUser() {
		return userSessionState.getCurrentUser().equals(User.ANONYMOUS);
	}
	
}
