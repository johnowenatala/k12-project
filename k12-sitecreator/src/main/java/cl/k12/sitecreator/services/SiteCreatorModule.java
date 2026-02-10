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

package cl.k12.sitecreator.services;

import java.io.IOException;
import java.util.Arrays;

import org.apache.tapestry5.SymbolConstants;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.OrderedConfiguration;
import org.apache.tapestry5.ioc.Resource;
import org.apache.tapestry5.ioc.ScopeConstants;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.annotations.InjectService;
import org.apache.tapestry5.ioc.annotations.Scope;
import org.apache.tapestry5.ioc.internal.util.ClasspathResource;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.RequestFilter;
import org.apache.tapestry5.services.RequestHandler;
import org.apache.tapestry5.services.Response;
import org.hibernate.FlushMode;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.exceptions.WrongSiteConfigurationException;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.Extension;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Site;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.ConfigurationFactory;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ExtensionRegistry;
import cl.k12.core.services.RequestId;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.impl.RequestIdImpl;
import cl.k12.core.services.impl.SiteLoaderImpl;
import cl.k12.sitecreator.services.impl.PopulatorTemplateServiceImpl;

/**
 * This module is automatically included as part of the Tapestry IoC Registry, it's a good place to
 * configure and extend Tapestry, or to place your own service definitions.
 */
public class SiteCreatorModule {
	
	public static void bind(ServiceBinder binder) {
		binder.bind(EmbeddedResourceAdapter.class, LocalAssetAdapter.class).withId(
				ExtensionRegistry.Id.forClass(LocalAssetAdapter.class));
		binder.bind(RequestId.class,RequestIdImpl.class);
		binder.bind(PopulatorTemplateService.class, PopulatorTemplateServiceImpl.class).scope(ScopeConstants.PERTHREAD);
	}

	public static void contributeApplicationDefaults(
			MappedConfiguration<String, String> configuration) {
		// Contributions to ApplicationDefaults will override any contributions to
		// FactoryDefaults (with the same key). Here we're restricting the supported
		// locales to just "en" (English). As you add localised message catalogs and other assets,
		// you can extend this list of locales (it's a comma seperated series of locale names;
		// the first locale name is the default when there's no reasonable match).

		configuration.add("tapestry.start-page-name", "index");
		/*
		 * Esta linea no se debe modificar manualmente!!!
		 */
		configuration.add(SymbolConstants.APPLICATION_VERSION, "1.4-SNAPSHOT");

		configuration.add(SymbolConstants.SUPPORTED_LOCALES, "es,en");

		// The factory default is true but during the early stages of an application
		// overriding to false is a good idea. In addition, this is often overridden
		// on the command line as -Dtapestry.production-mode=false
		configuration.add(SymbolConstants.PRODUCTION_MODE, "true");
		
		configuration.add(SymbolConstants.COMPRESS_WHITESPACE, "false");
		configuration.add("tapestry.page-pool.hard-limit", "200");
	}
	
	@SuppressWarnings("unchecked")
	public void contributeServiceOverride(MappedConfiguration<Class,Object> configuration,
			@InjectService("SiteLoader2") SiteLoader siteLoaderService,
			@InjectService("Configuration2") Configuration configurationService
		) {
//		configuration.add(ThumbNailService.class, thumbNailService);
//		configuration.add(ImageService.class, imageService);
		configuration.add(SiteLoader.class, siteLoaderService);
		configuration.add(Configuration.class, configurationService);
	}

	public static void contributeVelocityService(MappedConfiguration<String, Resource> configuration) {
		Resource velocityConfig = new ClasspathResource("/velocity.properties");
		configuration.add("velocity.configuration", velocityConfig);
	}

	
	public static void contributeExtensionRegistry(
			MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(LocalAssetAdapter.class, LocalAssetAdapter.header);
	}


	/**
	 * This is a service definition, the service will be named "TimingFilter". The interface,
	 * RequestFilter, is used within the RequestHandler service pipeline, which is built from the
	 * RequestHandler service configuration. Tapestry IoC is responsible for passing in an
	 * appropriate Log instance. Requests for static resources are handled at a higher level, so
	 * this filter will only be invoked for Tapestry related requests.
	 * 
	 * <p>
	 * Service builder methods are useful when the implementation is inline as an inner class
	 * (as here) or require some other kind of special initialization. In most cases,
	 * use the static bind() method instead. 
	 * 
	 * <p>
	 * If this method was named "build", then the service id would be taken from the 
	 * service interface and would be "RequestFilter".  Since Tapestry already defines
	 * a service named "RequestFilter" we use an explicit service id that we can reference
	 * inside the contribution method.
	 */
	public RequestFilter buildTimingFilter(final Logger log, final Session session) {
		return new RequestFilter() {
			public boolean service(Request request, Response response,
					RequestHandler handler) throws IOException {
				long startTime = System.currentTimeMillis();
				try {
					// The reponsibility of a filter is to invoke the corresponding method
					// in the handler. When you chain multiple filters together, each filter
					// received a handler that is a bridge to the next filter.
					
					session.setFlushMode(FlushMode.COMMIT);
					
					
					return handler.service(request, response);
				} finally {
					long elapsed = System.currentTimeMillis() - startTime;

					log.info(String.format("Request time: %d ms (%s)", elapsed, request.getPath()));
				}
			}
		};
	}

	/**
	 * This is a contribution to the RequestHandler service configuration. This is how we extend
	 * Tapestry using the timing filter. A common use for this kind of filter is transaction
	 * management or security.
	 */
	public void contributeRequestHandler(
			OrderedConfiguration<RequestFilter> configuration,
			@InjectService("TimingFilter")
			RequestFilter filter) {
		// Each contribution to an ordered configuration has a name, When necessary, you may
		// set constraints to precisely control the invocation order of the contributed filter
		// within the pipeline.

		configuration.add("Timing", filter);
	}
	
	@Scope(ScopeConstants.PERTHREAD)
	public static Configuration buildConfiguration2(ConfigurationFactory configurationFactory, Request request, Logger log, SiteLoader siteloader) throws WrongSiteConfigurationException {
		Site site = siteloader.getThisSite();
		String[] hostnames = site.getHostnames(); 
		return configurationFactory.getConfiguration(hostnames[0]);
	}

	@Scope(ScopeConstants.PERTHREAD)
	public static SiteLoader buildSiteLoader2(HibernateSessionManager hsm, Request request, Logger log, final ConfigurationFactory factory, DAOFactory DAOfactory) {
		String hostname = getRequestHostname(request, log,factory);
		SiteLoader sl = new SiteLoaderImpl(hsm, hostname,DAOfactory);
//		System.out.println("Este sitio debiera ser: "+sl.getThisSite().getHostnames()[0]);
		return sl;
	}
	
	private static String getRequestHostname(Request request, Logger log, final ConfigurationFactory factory) {
		try { 
			String[] paths = request.getPath().split("/");
//			String hostname = request.getParameter("hostname");
			String hostname = paths.length-1 > 0 ? paths[paths.length-1] : "no-hostname";
			if (hostname == null || hostname.isEmpty() || factory.getSiteFor(hostname) == null) {
				hostname = request.getParameter("t:ac");
				if (factory.getSiteFor(hostname) == null) {
					hostname = (request.getHeader("Host").split(":"))[0];
				}
			}
			// if (hostname.startsWith("www.")) {
			// hostname = hostname.substring(4);
			// }
			return hostname;
		} catch (Exception e) {
			log.error("Error getting hostname from " + request.getHeader("Host") + " - "
					+ Arrays.toString(request.getHeaderNames().toArray()), e);
			return null;
		}
	}
}
