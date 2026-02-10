package cl.k12.file.services;

import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.services.LibraryMapping;

import cl.k12.core.extensions.EmbeddedResourceExtension;
import cl.k12.core.extensions.Extension;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.model.Type;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ExtensionRegistry;
import cl.k12.core.services.FileManager;
import cl.k12.file.EmbeddedFileExtension;
import cl.k12.file.EmbeddedResourceTypes;
import cl.k12.file.FileExtension;
import cl.k12.file.ResourceTypes;
import cl.k12.file.dao.EmbeddedFileDAO;
import cl.k12.file.dao.FileDAO;
import cl.k12.file.dao.VersionedFileDataDAO;
import cl.k12.file.dao.impl.EmbeddedFileHibernateDAO;
import cl.k12.file.dao.impl.FileHibernateDAO;
import cl.k12.file.dao.impl.VersionedFileDataHibernateDAO;

/**
 * This module is automatically included as part of the Tapestry IoC Registry, it's a good place to
 * configure and extend Tapestry, or to place your own service definitions.
 */
public class FileModule {
	public static void bind(ServiceBinder binder) {
		binder.bind(ResourceExtension.class, FileExtension.class).withId(
				ExtensionRegistry.Id.forClass(FileExtension.class));
		binder.bind(EmbeddedResourceExtension.class, EmbeddedFileExtension.class).withId(
				ExtensionRegistry.Id.forClass(EmbeddedFileExtension.class));
	}
	
	public static FileDAO buildFileDAO(DAOFactory factory) {
		return factory.getSitedDAO(FileHibernateDAO.class);
	}
	
	public static VersionedFileDataDAO buildVersionedFileDataDAO(DAOFactory factory) {
		return factory.getSitedDAO(VersionedFileDataHibernateDAO.class);
	}
	
	public static EmbeddedFileDAO buildEmbeddedFileDAO(DAOFactory factory, FileManager fileManager) {
		EmbeddedFileDAO dao = factory.getSitedDAO(EmbeddedFileHibernateDAO.class);
		dao.setFileManager(fileManager);
		return dao;
	}
	
	public static void contributeExtensionRegistry(
			MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(FileExtension.class, FileExtension.header);
		configuration.add(EmbeddedFileExtension.class, EmbeddedFileExtension.header);
	}

	public static void contributeTypesRegistry(
			org.apache.tapestry5.ioc.Configuration<Type> configuration) {
		configuration.add(ResourceTypes.fileType);
//		configuration.add(ResourceTypes.imageType);
//		configuration.add(ResourceTypes.flashType);
		configuration.add(EmbeddedResourceTypes.imageType);
		configuration.add(EmbeddedResourceTypes.flashType);
		configuration.add(EmbeddedResourceTypes.generalType);
	}

	public static void contributeHibernateEntityPackageManager(
			org.apache.tapestry5.ioc.Configuration<String> configuration) {
		configuration.add("cl.k12.file.entities");
	}
	
	public static void contributeComponentClassResolver(org.apache.tapestry5.ioc.Configuration<LibraryMapping> configuration) {
		configuration.add(new LibraryMapping("file","cl.k12.file"));
	}
	
	public static void contributeFactoryDefaults(MappedConfiguration<String, String> configuration) {
		// Esto debe ser especificado por cada módulo. Es el lugar en donde se guardarn los assets de los mismos.
		configuration.add("file.assets.path", "cl/k12/file/assets");

		configuration.add("file.css", "classpath:${file.assets.path}/${css.relative.path}");
		configuration.add("file.js", "classpath:${file.assets.path}/${js.relative.path}");
		configuration.add("file.images", "classpath:${file.assets.path}/${images.relative.path}");
		configuration.add("file.lib", "classpath:${file.assets.path}/${lib.relative.path}");
	}

	public static void contributeClasspathAssetAliasManager(MappedConfiguration<String, String> configuration,
			@Symbol("file.assets.path") String fileAssetsPath) {
		// Esta contribución debe hacerla cada módulo, para mapear su path de assets a algo que sea "[APP_VERSION]/[MODULO]"
		configuration.add("fileAssets", fileAssetsPath);
	}
}