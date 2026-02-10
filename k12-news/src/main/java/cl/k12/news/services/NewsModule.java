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

package cl.k12.news.services;

import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.ioc.services.CoercionTuple;
import org.apache.tapestry5.services.LibraryMapping;
import org.apache.tapestry5.util.StringToEnumCoercion;

import cl.k12.core.extensions.Extension;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ExtensionRegistry;
import cl.k12.news.NewsExtension;
import cl.k12.news.ResourceTypes;
import cl.k12.news.dao.NewsDAO;
import cl.k12.news.dao.impl.NewsHibernateDAO;
import cl.k12.news.model.PostStatus;


/**
 * This module is automatically included as part of the Tapestry IoC Registry,
 * it's a good place to configure and extend Tapestry, or to place your own
 * service definitions.
 */
public class NewsModule {
	public static void bind(ServiceBinder binder) {
		binder.bind(ResourceExtension.class, NewsExtension.class).withId(
				ExtensionRegistry.Id.forClass(NewsExtension.class));
	}
	
	public static NewsDAO buildNewsDAO(DAOFactory factory) {
		return factory.getSitedDAO(NewsHibernateDAO.class);
	}
	
	public static void contributeExtensionRegistry(
			MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(NewsExtension.class, NewsExtension.header);
	}

	public static void contributeTypesRegistry(
			org.apache.tapestry5.ioc.Configuration<ResourceType> configuration) {
		configuration.add(ResourceTypes.newsType);
	}

	public static void contributeHibernateEntityPackageManager(
			org.apache.tapestry5.ioc.Configuration<String> configuration) {
		configuration.add("cl.k12.news.entities");
	}
	
	public static void contributeComponentClassResolver(org.apache.tapestry5.ioc.Configuration<LibraryMapping> configuration) {
		configuration.add(new LibraryMapping("news","cl.k12.news"));
	}
	
	public static void contributeFactoryDefaults(MappedConfiguration<String, String> configuration) {
		// Esto debe ser especificado por cada módulo. Es el lugar en donde se guardarn los assets de los mismos.
		configuration.add("news.assets.path", "cl/k12/news/assets");

		configuration.add("news.css", "classpath:${news.assets.path}/${css.relative.path}");
		configuration.add("news.js", "classpath:${news.assets.path}/${js.relative.path}");
		configuration.add("news.images", "classpath:${news.assets.path}/${images.relative.path}");
		configuration.add("news.lib", "classpath:${news.assets.path}/${lib.relative.path}");
	}

	public static void contributeClasspathAssetAliasManager(MappedConfiguration<String, String> configuration,
			@Symbol("news.assets.path") String newsAssetsPath) {
		// Esta contribución debe hacerla cada módulo, para mapear su path de assets a algo que sea "[APP_VERSION]/[MODULO]"
		configuration.add("newsAssets", newsAssetsPath);
	}
	
	public static void contributeTypeCoercer(@SuppressWarnings("rawtypes") final org.apache.tapestry5.ioc.Configuration<CoercionTuple> configuration) {
		
		configuration.add(new CoercionTuple<String, PostStatus>(String.class, PostStatus.class, StringToEnumCoercion.create(PostStatus.class)));
		
	}
}
