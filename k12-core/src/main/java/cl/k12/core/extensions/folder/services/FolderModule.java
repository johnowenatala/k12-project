package cl.k12.core.extensions.folder.services;

import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.services.LibraryMapping;

import cl.k12.core.extensions.Extension;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.folder.FolderExtension;
import cl.k12.core.extensions.folder.ResourceTypes;
import cl.k12.core.extensions.folder.dao.FolderDAO;
import cl.k12.core.extensions.folder.dao.impl.FolderHibernateDAO;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ExtensionRegistry;

public class FolderModule {
	
	public static void bind(ServiceBinder binder) {
		//Extensiones de core
		binder.bind(ResourceExtension.class, FolderExtension.class).withId(ExtensionRegistry.Id.forClass(FolderExtension.class));
	}
	
	public static void contributeHibernateEntityPackageManager(org.apache.tapestry5.ioc.Configuration<String> configuration) {
		configuration.add("cl.k12.core.extensions.folder.entities");
	}
	
	public static void contributeExtensionRegistry(MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(FolderExtension.class, FolderExtension.header);
	}
	
	public static void contributeTypesRegistry(org.apache.tapestry5.ioc.Configuration<ResourceType> configuration) {
		configuration.add(ResourceTypes.folderType);
	}
	
	public static void contributeComponentClassResolver(org.apache.tapestry5.ioc.Configuration<LibraryMapping> configuration) {
		configuration.add(new LibraryMapping("folder","cl.k12.core.extensions.folder"));
	}
	
	public static FolderDAO buildDAO(DAOFactory factory) {
		return factory.getSitedDAO(FolderHibernateDAO.class);
	}
	
	public static void contributeFactoryDefaults(MappedConfiguration<String, String> configuration) {

		// Esto debe ser especificado por cada módulo. Es el lugar en donde se guardarn los assets de los mismos.
		configuration.add("folder.assets.path", "cl/k12/core/extensions/folder/assets");

		configuration.add("folder.css", "classpath:${folder.assets.path}/${css.relative.path}");
		configuration.add("folder.js", "classpath:${folder.assets.path}/${js.relative.path}");
		configuration.add("folder.images", "classpath:${folder.assets.path}/${images.relative.path}");
		configuration.add("folder.lib", "classpath:${folder.assets.path}/${lib.relative.path}");
	}

	public static void contributeClasspathAssetAliasManager(MappedConfiguration<String, String> configuration,
			@Symbol("folder.assets.path") String folderAssetsPath) {
		// Esta contribución debe hacerla cada módulo, para mapear su path de assets a algo que sea "[APP_VERSION]/[MODULO]"
		configuration.add("folderAssets", folderAssetsPath);
	}
}
