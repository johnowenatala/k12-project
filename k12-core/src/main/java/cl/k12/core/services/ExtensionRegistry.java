package cl.k12.core.services;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.tapestry5.ioc.ServiceResources;
import org.slf4j.Logger;

import cl.k12.core.exceptions.CoreException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.EmbeddedResourceExtension;
import cl.k12.core.extensions.Extension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.model.AbstractRegistry;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.services.impl.DBPopulator;

public class ExtensionRegistry extends AbstractRegistry<ExtensionHeader> {
	
	private Map<ExtensionType,Map<ExtensionHeader, Extension>> extensions;
	
	@SuppressWarnings("unchecked")
	public ExtensionRegistry(Map<Class,ExtensionHeader> extensionClasses, 
			ServiceResources serviceResources,
			DAOFactory daoFactory,
			DBPopulator dbp,
			Logger logger) throws DatabaseException, CoreException {
		super(daoFactory.getExtensionHeaderDAO(),daoFactory,dbp);
		List<ExtensionHeader> extensionHeaders = new ArrayList<ExtensionHeader>(extensionClasses.values());
		synchronize(extensionHeaders);
		Class<? extends Extension> clazz;
		Class<?> uncheckedClass;
		ExtensionHeader extensionHeader;
		String serviceId;
		Extension extension;
		extensions = new HashMap<ExtensionType, Map<ExtensionHeader,Extension>>();
		for (ExtensionType extensionType : ExtensionType.values()) {
			extensions.put(extensionType, new HashMap<ExtensionHeader, Extension>());
		}
		ExtensionType extensionType;
		try {
			for (Map.Entry<Class,ExtensionHeader> mapEntry : extensionClasses.entrySet()) {
				uncheckedClass = mapEntry.getKey();
				if (!Extension.class.isAssignableFrom(uncheckedClass)) {
					throw new CoreException("Has been contributed a non extension class as an extension");
				}
				clazz = (Class<? extends Extension>)mapEntry.getKey();
				serviceId = Id.forClass(clazz);
				extensionHeader = mapEntry.getValue();
				extensionHeader = extensionHeaders.remove(extensionHeaders.indexOf(extensionHeader));
				extensionType = extensionHeader.getExtension();
				extension = serviceResources.getService(serviceId, extensionType.getInterface());
				if (!extensionType.getInterface().isInstance(extension)) {
					throw new CoreException("A extension has been contributed with wrong extension type");
				}
				if (!extensionHeader.equals(extension.getHeader())) {
					throw new CoreException("A extension has been contributed with a header which is not the same it has");
				}
				extensions.get(extensionType).put(extensionHeader, extension);
			}
		} catch (IndexOutOfBoundsException extensionInfoNotFound) {
			throw new CoreException("A extension has been contributed twice with same header",extensionInfoNotFound);
		}
		StringWriter sw = new StringWriter();
		PrintWriter pw = new PrintWriter(sw);
		pw.println("################# EXTENSION REGISTRY ###########");
		for (Map.Entry<ExtensionType, Map<ExtensionHeader,Extension>> extensionMapEntry : extensions.entrySet()) {
			pw.println(extensionMapEntry.getKey()+" extensions");
			for (Map.Entry<ExtensionHeader,Extension> mapEntry : extensionMapEntry.getValue().entrySet()) {
				extensionHeader = mapEntry.getKey();
				extension = mapEntry.getValue();
				pw.println(extensionHeader+"=>"+(extension != null?("ok:"+extension.getServiceId()):"null"));
			}
		}
		logger.info(sw.toString());
		pw.close(); 
		daoFactory.commit();
	}
	
	public Extension getExtension(ExtensionHeader header) {
		if (header == null || header.getExtension() == null) {
			return null;
		}
		return extensions.get(header.getExtension()).get(header);
	}
	
	public Set<ExtensionHeader> getExtensions(ExtensionType extensionType) {
		return extensions.get(extensionType).keySet();
	}
	
	public ResourceExtension getResourceExtension(ExtensionHeader header) {
		return ResourceExtension.class.cast(getExtension(header));
	}
	
	public EmbeddedResourceExtension getEmbeddedResourceExtension(ExtensionHeader header) {
		return EmbeddedResourceExtension.class.cast(getExtension(header));
	}
	
	public EmbeddedResourceAdapter getEmbeddedResourceAdapter(ExtensionHeader header) {
		return EmbeddedResourceAdapter.class.cast(getExtension(header));
	}
	
	public AccessControlExtension getAccessControlExtension(ExtensionHeader header) {
		return AccessControlExtension.class.cast(getExtension(header));
	}
	
	@Override
	protected void complete(ExtensionHeader sourceElement,
			ExtensionHeader databaseElement) {
		sourceElement.setId(databaseElement.getId());
	}

	public static final class Id {
		private static final Map<String,Class<?>> idsSaved = new HashMap<String, Class<?>>();

		public static final String forClass(Class<? extends Extension> clazz) {
			String id = clazz.getSimpleName();
			Class<?> registredClass = idsSaved.get(id);
			if (clazz.equals(registredClass)) {
				return id;
			}
			if (registredClass == null) {
				idsSaved.put(id, clazz);				
				return id;
			}
			throw new RuntimeException("ExtensionRegistry: id \""+id+"\" already exists!");
		}
	}
}
