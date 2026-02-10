package cl.k12.docrequest.services;

import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.services.LibraryMapping;

import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.extensions.Extension;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ExtensionRegistry;
import cl.k12.docrequest.extensions.DocRequestAccessControlExtension;
import cl.k12.docrequest.model.dao.DocRequestDAO;
import cl.k12.docrequest.model.dao.DocRequestPermissionDAO;
import cl.k12.docrequest.model.dao.DocRequestTypeDAO;
import cl.k12.docrequest.model.dao.impl.DocRequestHibernateDAO;
import cl.k12.docrequest.model.dao.impl.DocRequestPermissionHibernateDAO;
import cl.k12.docrequest.model.dao.impl.DocRequestTypeHibernateDAO;
import cl.k12.docrequest.services.impl.DocRequestManagerImpl;

public class DocRequestModule {
	public static void bind(ServiceBinder binder) {
		binder.bind(DocRequestManager.class, DocRequestManagerImpl.class);
		binder.bind(AccessControlExtension.class, DocRequestAccessControlExtension.class).withId(
				ExtensionRegistry.Id.forClass(DocRequestAccessControlExtension.class));;
	}
	
	public static DocRequestDAO buildDocRequestDAO(DAOFactory factory) {
		return factory.getGenericDAO(DocRequestHibernateDAO.class);
	}

	public static DocRequestTypeDAO buildDocRequestTypeDAO(DAOFactory factory) {
		return factory.getGenericDAO(DocRequestTypeHibernateDAO.class);
	}
	
	public static DocRequestPermissionDAO buildDocRequestPermissionDAO(DAOFactory factory) {
		return factory.getGenericDAO(DocRequestPermissionHibernateDAO.class);
	}

	public static void contributeHibernateEntityPackageManager(
			org.apache.tapestry5.ioc.Configuration<String> configuration) {
		configuration.add("cl.k12.docrequest.model.entities");
	}

	public static void contributeComponentClassResolver(
			org.apache.tapestry5.ioc.Configuration<LibraryMapping> configuration) {
		configuration.add(new LibraryMapping("docrequest", "cl.k12.docrequest"));
	}
	
	public static void contributeFactoryDefaults(MappedConfiguration<String, String> configuration) {
		// Esto debe ser especificado por cada módulo. Es el lugar en donde se guardarn los assets de los mismos.
		configuration.add("docrequest.assets.path", "cl/k12/docrequest/assets");

		configuration.add("docrequest.css", "classpath:${docrequest.assets.path}/${css.relative.path}");
		configuration.add("docrequest.js", "classpath:${docrequest.assets.path}/${js.relative.path}");
		configuration.add("docrequest.images", "classpath:${docrequest.assets.path}/${images.relative.path}");
		configuration.add("docrequest.lib", "classpath:${docrequest.assets.path}/${lib.relative.path}");
	}

	public static void contributeClasspathAssetAliasManager(MappedConfiguration<String, String> configuration,
			@Symbol("docrequest.assets.path") String docrequestAssetsPath) {
		// Esta contribución debe hacerla cada módulo, para mapear su path de assets a algo que sea "[APP_VERSION]/[MODULO]"
		configuration.add("docrequestAssets", docrequestAssetsPath);
	}
	
	public static void contributeExtensionRegistry(MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(DocRequestAccessControlExtension.class, DocRequestAccessControlExtension.header);
	}
	
}
