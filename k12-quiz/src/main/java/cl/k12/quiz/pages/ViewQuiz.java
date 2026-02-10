/**
 * $Id: ViewQuiz.java 2731 2011-01-17 21:55:37Z raul $
 */
package cl.k12.quiz.pages;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.ActionCheckFailureException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.quiz.model.QuizStatus;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.model.entities.QuizSection;

/**
 * @author john
 *
 */
@Import(stylesheet= {"${quiz.css}/quiz.css"}, library= {"${quiz.js}/quiz.js"})
public class ViewQuiz {

	@Inject
	private ResourceManager resourceManager;
	
	@Inject
	private AccessControlManager accessControlManager;
	
	@Inject
	private Messages messages;
	
	@Inject
	private Block viewQuiz;
	
	@Inject
	private Block notReady;
	
	@SuppressWarnings("unused")
	@Property
	private Block viewBlock;
	
	@Property
	private Quiz quiz;
	
	@SuppressWarnings({ "unused", "rawtypes" })
	@Property
	private QuizSection currentQuizSection;

	Object onActivate(long quizId) throws DatabaseException, UnhandleableException, AccessToResourceNotAllowedException {
		quiz = (Quiz) resourceManager.get(quizId, ResourceVersion.NEXT);
		try {
			accessControlManager.check(CoreAction.EDIT_RESOURCE.toAction(), quiz);
		} catch (ActionCheckFailureException e) {
			throw new AccessToResourceNotAllowedException(e.getMessage(), e);
		}
		if (quiz.getStatus() != QuizStatus.OPEN && quiz.getStatus() != QuizStatus.CLOSED) {
			viewBlock = notReady;
		} else {
			viewBlock = viewQuiz;
		}
		
		return true;
	}
	
	Object onActivate() throws ResourceException {
		throw new ResourceException(messages.get("noQuiz"));
	}

	Object onPassivate() {
		if (quiz != null) {
			return quiz.getId();
		} else {
			return null;
		}
	}
}

