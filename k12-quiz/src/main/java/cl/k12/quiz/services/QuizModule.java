package cl.k12.quiz.services;

import java.util.Map;

import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.ObjectLocator;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.ioc.services.StrategyBuilder;
import org.apache.tapestry5.ioc.util.StrategyRegistry;
import org.apache.tapestry5.services.LibraryMapping;

import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.Extension;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ExtensionRegistry;
import cl.k12.quiz.QuizAdapterExtension;
import cl.k12.quiz.QuizExtension;
import cl.k12.quiz.ResourceTypes;
import cl.k12.quiz.dao.QuestionDAO;
import cl.k12.quiz.dao.QuizDAO;
import cl.k12.quiz.dao.impl.QuestionHibernateDAO;
import cl.k12.quiz.dao.impl.QuizHibernateDAO;
import cl.k12.quiz.model.entities.MultipleChoiceAnswer;
import cl.k12.quiz.model.entities.MultipleChoiceQuestion;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSection;
import cl.k12.quiz.model.entities.MultipleChoiceQuizSectionResult;
import cl.k12.quiz.services.impl.MultipleChoiceQuestionManager;
import cl.k12.quiz.services.impl.QuestionAccessControlExtension;
import cl.k12.quiz.services.impl.QuizManagerImpl;

/**
 * This module is automatically included as part of the Tapestry IoC Registry,
 * it's a good place to configure and extend Tapestry, or to place your own
 * service definitions.
 */
public class QuizModule {
	
	public static void bind(ServiceBinder binder) {
		binder.bind(ResourceExtension.class, QuizExtension.class).withId(
				ExtensionRegistry.Id.forClass(QuizExtension.class));
		binder.bind(EmbeddedResourceAdapter.class, QuizAdapterExtension.class).withId(
				ExtensionRegistry.Id.forClass(QuizAdapterExtension.class));
		binder.bind(QuizManager.class, QuizManagerImpl.class);
		binder.bind(AccessControlExtension.class, QuestionAccessControlExtension.class).withId(
				ExtensionRegistry.Id.forClass(QuestionAccessControlExtension.class));
	}

	public static QuizDAO buildQuizDAO(DAOFactory factory) {
		return factory.getSitedDAO(QuizHibernateDAO.class);
	}
	
	public static QuestionDAO buildQuestionDAO(DAOFactory factory) {
		return factory.getGenericDAO(QuestionHibernateDAO.class);
	}
	
	public static void contributeFactoryDefaults(MappedConfiguration<String, String> configuration) {
		configuration.add("quiz.assets.path", "cl/k12/quiz/assets");
		configuration.add("quiz.css", "classpath:${quiz.assets.path}/${css.relative.path}");
		configuration.add("quiz.js", "classpath:${quiz.assets.path}/${js.relative.path}");
		configuration.add("quiz.images", "classpath:${quiz.assets.path}/${images.relative.path}");
		configuration.add("quiz.lib", "classpath:${quiz.assets.path}/${lib.relative.path}");
	}
	
	public static void contributeClasspathAssetAliasManager(MappedConfiguration<String, String> configuration,
			@Symbol("quiz.assets.path") String quizAssetsPath) {
		configuration.add("quizAssets", quizAssetsPath);
	}

	public static void contributeExtensionRegistry(
			MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(QuizExtension.class, QuizExtension.header);
		configuration.add(QuizAdapterExtension.class, QuizAdapterExtension.header);
		configuration.add(QuestionAccessControlExtension.class, QuestionAccessControlExtension.header);
	}

	public static void contributeTypesRegistry(org.apache.tapestry5.ioc.Configuration<ResourceType> configuration) {
		configuration.add(ResourceTypes.quizType);
	}

	public static void contributeHibernateEntityPackageManager(
			org.apache.tapestry5.ioc.Configuration<String> configuration) {
		configuration.add("cl.k12.quiz.model.entities");
	}

	public static void contributeComponentClassResolver(
			org.apache.tapestry5.ioc.Configuration<LibraryMapping> configuration) {
		configuration.add(new LibraryMapping("quiz", "cl.k12.quiz"));
	}
	
	
	public static void contributeQuestionBuilder(@SuppressWarnings("rawtypes") MappedConfiguration<Class, QuestionManager> config, 
			ObjectLocator resources) {
		MultipleChoiceQuestionManager multipleChoiceQuestionBuilder = resources.autobuild(MultipleChoiceQuestionManager.class);
		config.add(MultipleChoiceQuizSection.class, multipleChoiceQuestionBuilder);
		config.add(MultipleChoiceQuestion.class, multipleChoiceQuestionBuilder);
		config.add(MultipleChoiceQuizSectionResult.class, multipleChoiceQuestionBuilder);
		config.add(MultipleChoiceAnswer.class, multipleChoiceQuestionBuilder);
	}
	
	@SuppressWarnings("rawtypes")
	public static QuestionManager buildQuestionBuilder(StrategyBuilder builder, Map<Class, QuestionManager> configuration) {

		StrategyRegistry<QuestionManager> registry = StrategyRegistry.newInstance(QuestionManager.class, configuration);

		return builder.build(registry);
	}
}
