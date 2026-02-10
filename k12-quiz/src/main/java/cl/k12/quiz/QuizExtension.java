package cl.k12.quiz;

import java.util.Arrays;
import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.services.PageRenderLinkSource;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.extensions.AbstractUnversionedResourceExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.impl.Messages;
import cl.k12.quiz.dao.QuizDAO;
import cl.k12.quiz.model.entities.Quiz;
import cl.k12.quiz.pages.EditQuiz;
import cl.k12.quiz.pages.TakeQuiz;

public class QuizExtension extends AbstractUnversionedResourceExtension implements ResourceExtension {

	public static final String name = "QuizExtension";
	public static final short version = 1;

	public static final ExtensionHeader header = new ExtensionHeader(name, version, ExtensionType.ResourceExtension);

	public static final List<ResourceType> types = Arrays.asList(ResourceTypes.quizType);
	
	private QuizDAO quizDAO;

	
	private PageRenderLinkSource pageRenderLinkSource;

	public QuizExtension(LocalizedMessages localizedMessages,
			QuizDAO quizDAO,
			ServiceResources serviceResources,
			ComponentSource componentSource,
			ComponentClassResolver resolver,
			DAOFactory factory,
			PageRenderLinkSource pageRenderLinkSource) {
		super(localizedMessages, serviceResources, componentSource, resolver, factory);
		this.pageRenderLinkSource = pageRenderLinkSource;
		this.quizDAO = quizDAO;
	}

	public String name() {
		return name;
	}

	public List<ResourceType> types() {
		return types;
	}

	public short version() {
		return version;
	}

	public ExtensionHeader getHeader() {
		return header;
	}

	public Object getResponse(ResourceExtensionAction action, Resource resource) throws ResourceException {
//		Component page = getPage(QuizPage.class);
		try {
//			Quiz quiz = (Quiz) resource;
//			IQuizPage quizPage = IQuizPage.class.cast(page);
//			quizPage.setQuiz(quiz);
		} catch (Exception e) {
			e.printStackTrace();
		}
		switch (action) {
		case VIEW:
//			return page.getComponentResources().getBlock("view");
			return pageRenderLinkSource.createPageRenderLinkWithContext(TakeQuiz.class, resource.getId());
		case EDIT:
			return pageRenderLinkSource.createPageRenderLinkWithContext(EditQuiz.class, resource.getId());
		default:
			throw new UnsupportedOperationException("Not supported.");
		}
	}
	
	@Override
	public ResponseType getResponseType(ResourceExtensionAction action, Resource resource) {
		if(ResourceExtensionAction.EDIT.equals(action) || ResourceExtensionAction.VIEW.equals(action)) {
			return ResponseType.PAGE;
		}
		return super.getResponseType(action, resource);
	}

	@Override
	public Resource createNew(ResourceType type) throws CantHandleResourceTypeException {
		Quiz quiz = (Quiz) super.createNew(type);
		Messages messages = localizedMessages.forClass(QuizExtension.class);
		quiz.setInstructions(messages.get("defaultInstructions"));
		quiz.setTitle(messages.get("defaultTitle"));
		return quiz;
	}

	public void delete(Resource resource) {
		// TODO: hay q hacerlo!!
		super.delete(resource);
	}

	@Override
	protected Class<? extends Resource> getClass(ResourceType type) {
		if (ResourceTypes.quizType.equals(type)) {
			return Quiz.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends Resource> SitedGenericDAO<T, Long> getDAO(Class<T> clazz) {
		if (clazz.equals(Quiz.class)) {
			return (SitedGenericDAO<T, Long>) quizDAO;
		}
		return null;
	}

}
