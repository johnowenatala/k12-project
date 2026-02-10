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

package cl.k12.photoalbum.services;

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
import cl.k12.photoalbum.PhotoAlbumAdapterExtension;
import cl.k12.photoalbum.PhotoAlbumExtension;
import cl.k12.photoalbum.ResourceTypes;
import cl.k12.photoalbum.dao.PhotoAlbumDAO;
import cl.k12.photoalbum.dao.impl.PhotoAlbumHibernateDAO;

/**
 * This module is automatically included as part of the Tapestry IoC Registry,
 * it's a good place to configure and extend Tapestry, or to place your own
 * service definitions.
 */
public class PhotoAlbumModule {
	public static void bind(ServiceBinder binder) {
		binder.bind(ResourceExtension.class, PhotoAlbumExtension.class).withId(
				ExtensionRegistry.Id.forClass(PhotoAlbumExtension.class));
		binder.bind(EmbeddedResourceAdapter.class, PhotoAlbumAdapterExtension.class).withId(ExtensionRegistry.Id.forClass(PhotoAlbumAdapterExtension.class));
	}
	
	public static PhotoAlbumDAO buildPhotoAlbumDAO(DAOFactory factory) {
		return factory.getSitedDAO(PhotoAlbumHibernateDAO.class);
	}

	public static void contributeExtensionRegistry(
			MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(PhotoAlbumExtension.class, PhotoAlbumExtension.header);
		configuration.add(PhotoAlbumAdapterExtension.class, PhotoAlbumAdapterExtension.header);
	}

	public static void contributeTypesRegistry(
			org.apache.tapestry5.ioc.Configuration<ResourceType> configuration) {
		configuration.add(ResourceTypes.photoAlbumType);
	}

	public static void contributeHibernateEntityPackageManager(
			org.apache.tapestry5.ioc.Configuration<String> configuration) {
		configuration.add("cl.k12.photoalbum.entities");
	}
	
	public static void contributeComponentClassResolver(org.apache.tapestry5.ioc.Configuration<LibraryMapping> configuration) {
		configuration.add(new LibraryMapping("photoalbum","cl.k12.photoalbum"));
	}
	
	public static void contributeFactoryDefaults(MappedConfiguration<String, String> configuration) {
		// Esto debe ser especificado por cada módulo. Es el lugar en donde se guardarn los assets de los mismos.
		configuration.add("photoalbum.assets.path", "cl/k12/photoalbum/assets");

		configuration.add("photoalbum.css", "classpath:${photoalbum.assets.path}/${css.relative.path}");
		configuration.add("photoalbum.js", "classpath:${photoalbum.assets.path}/${js.relative.path}");
		configuration.add("photoalbum.images", "classpath:${photoalbum.assets.path}/${images.relative.path}");
		configuration.add("photoalbum.lib", "classpath:${photoalbum.assets.path}/${lib.relative.path}");
	}

	public static void contributeClasspathAssetAliasManager(MappedConfiguration<String, String> configuration,
			@Symbol("photoalbum.assets.path") String photoalbumAssetsPath) {
		// Esta contribución debe hacerla cada módulo, para mapear su path de assets a algo que sea "[APP_VERSION]/[MODULO]"
		configuration.add("photoalbumAssets", photoalbumAssetsPath);
	}
}
