// Copyright 2007, 2008 The Apache Software Foundation
//
// Licensed under the Apache License, Version 2.0 (the "License");
// you may not use this file except in compliance with the License.
// You may obtain a copy of the License at
//
//     http://www.apache.org/licenses/LICENSE-2.0
//
// Unless required by applicable law or agreed to in writing, software
// distributed under the License is distributed on an "AS IS" BASIS,
// WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// See the License for the specific language governing permissions and
// limitations under the License.

package cl.k12.contactform.services;

import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.services.LibraryMapping;

import cl.k12.contactform.ContactFormExtension;
import cl.k12.contactform.ResourceTypes;
import cl.k12.contactform.dao.ContactFormDAO;
import cl.k12.contactform.dao.impl.ContactFormHibernateDAO;
import cl.k12.core.extensions.Extension;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ExtensionRegistry;

/**
 * This module is automatically included as part of the Tapestry IoC Registry,
 * it's a good place to configure and extend Tapestry, or to place your own
 * service definitions.
 */
public class ContactFormModule {
	public static void bind(ServiceBinder binder) {
		binder.bind(ResourceExtension.class, ContactFormExtension.class).withId(
				ExtensionRegistry.Id.forClass(ContactFormExtension.class));
	}
	
	public static ContactFormDAO buildContactFormDAO(DAOFactory factory) {
		return factory.getSitedDAO(ContactFormHibernateDAO.class);
	}
	
	public static void contributeExtensionRegistry(
			MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(ContactFormExtension.class, ContactFormExtension.header);
	}

	public static void contributeTypesRegistry(
			org.apache.tapestry5.ioc.Configuration<ResourceType> configuration) {
		configuration.add(ResourceTypes.contactFormType);
	}

	public static void contributeHibernateEntityPackageManager(
			org.apache.tapestry5.ioc.Configuration<String> configuration) {
		configuration.add("cl.k12.contactform.entities");
	}
	
	public static void contributeComponentClassResolver(org.apache.tapestry5.ioc.Configuration<LibraryMapping> configuration) {
		configuration.add(new LibraryMapping("contactForm","cl.k12.contactform"));
	}
	
	public static void contributeFactoryDefaults(MappedConfiguration<String, String> configuration) {

		// Esto debe ser especificado por cada módulo. Es el lugar en donde se guardarn los assets de los mismos.
		configuration.add("contactform.assets.path", "cl/k12/contactform/assets");

		configuration.add("contactform.css", "classpath:${contactform.assets.path}/${css.relative.path}");
		configuration.add("contactform.js", "classpath:${contactform.assets.path}/${js.relative.path}");
		configuration.add("contactform.images", "classpath:${contactform.assets.path}/${images.relative.path}");
		configuration.add("contactform.lib", "classpath:${contactform.assets.path}/${lib.relative.path}");
	}

	public static void contributeClasspathAssetAliasManager(MappedConfiguration<String, String> configuration,
			@Symbol("contactform.assets.path") String contactformAssetsPath) {
		// Esta contribución debe hacerla cada módulo, para mapear su path de assets a algo que sea "[APP_VERSION]/[MODULO]"
		configuration.add("contactformAssets", contactformAssetsPath);
	}
}
