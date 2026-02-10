package cl.k12.formbox.services;

import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.services.LibraryMapping;

import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.Extension;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ExtensionRegistry;
import cl.k12.formbox.FormBoxAdapterExtension;
import cl.k12.formbox.FormBoxExtension;
import cl.k12.formbox.ResourceTypes;
import cl.k12.formbox.dao.FormBoxDAO;
import cl.k12.formbox.dao.impl.FormBoxHibernateDAO;
import cl.k12.formbox.services.impl.DeliveryDataManagerImpl;

/**
 * This module is automatically included as part of the Tapestry IoC Registry,
 * it's a good place to configure and extend Tapestry, or to place your own
 * service definitions.
 */
public class FormBoxModule {
	public static void bind(ServiceBinder binder) {
		binder.bind(ResourceExtension.class, FormBoxExtension.class).withId(
				ExtensionRegistry.Id.forClass(FormBoxExtension.class));
		binder.bind(EmbeddedResourceAdapter.class, FormBoxAdapterExtension.class).withId(
				ExtensionRegistry.Id.forClass(FormBoxAdapterExtension.class));
		binder.bind(DeliveryDataManager.class, DeliveryDataManagerImpl.class);
	}

	public static FormBoxDAO buildFormBoxDAO(DAOFactory factory) {
		return factory.getSitedDAO(FormBoxHibernateDAO.class);
	}

	public static void contributeExtensionRegistry(
			MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(FormBoxExtension.class, FormBoxExtension.header);
		configuration.add(FormBoxAdapterExtension.class, FormBoxAdapterExtension.header);
	}

	public static void contributeTypesRegistry(org.apache.tapestry5.ioc.Configuration<ResourceType> configuration) {
		configuration.add(ResourceTypes.formBoxType);
	}

	public static void contributeHibernateEntityPackageManager(
			org.apache.tapestry5.ioc.Configuration<String> configuration) {
		configuration.add("cl.k12.formbox.entities");
	}

	public static void contributeComponentClassResolver(
			org.apache.tapestry5.ioc.Configuration<LibraryMapping> configuration) {
		configuration.add(new LibraryMapping("formbox", "cl.k12.formbox"));
	}
	
	public static void contributeFactoryDefaults(MappedConfiguration<String, String> configuration) {
		// Esto debe ser especificado por cada módulo. Es el lugar en donde se guardarn los assets de los mismos.
		configuration.add("formbox.assets.path", "cl/k12/formbox/assets");

		configuration.add("formbox.css", "classpath:${formbox.assets.path}/${css.relative.path}");
		configuration.add("formbox.js", "classpath:${formbox.assets.path}/${js.relative.path}");
		configuration.add("formbox.images", "classpath:${formbox.assets.path}/${images.relative.path}");
		configuration.add("formbox.lib", "classpath:${formbox.assets.path}/${lib.relative.path}");
	}

	public static void contributeClasspathAssetAliasManager(MappedConfiguration<String, String> configuration,
			@Symbol("formbox.assets.path") String formboxAssetsPath) {
		// Esta contribución debe hacerla cada módulo, para mapear su path de assets a algo que sea "[APP_VERSION]/[MODULO]"
		configuration.add("formboxAssets", formboxAssetsPath);
	}
}
