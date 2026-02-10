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

package cl.k12.webapp.services;

import org.apache.tapestry5.SymbolConstants;
import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.ScopeConstants;
import org.apache.tapestry5.ioc.ServiceBinder;

import cl.k12.core.services.RequestId;
import cl.k12.core.services.impl.RequestIdImpl;

/**
 * This module is automatically included as part of the Tapestry IoC Registry,
 * it's a good place to configure and extend Tapestry, or to place your own
 * service definitions.
 */
public class K12Module {

	public static void bind(ServiceBinder binder) {
		binder.bind(RequestId.class, RequestIdImpl.class).scope(ScopeConstants.PERTHREAD);
	}

	public static void contributeApplicationDefaults(MappedConfiguration<String, String> configuration) {
		// Contributions to ApplicationDefaults will override any contributions
		// to
		// FactoryDefaults (with the same key). Here we're restricting the
		// supported
		// locales to just "en" (English). As you add localised message catalogs
		// and other assets,
		// you can extend this list of locales (it's a comma seperated series of
		// locale names;
		// the first locale name is the default when there's no reasonable
		// match).

		configuration.add("tapestry.start-page-name", "icore/viewcore");
		/*
		 * Esta linea no se debe modificar manualmente!!!
		 */
		configuration.add(SymbolConstants.APPLICATION_VERSION, "1.4-SNAPSHOT");

		configuration.add(SymbolConstants.SUPPORTED_LOCALES, "es");

		// The factory default is true but during the early stages of an
		// application
		// overriding to false is a good idea. In addition, this is often
		// overridden
		// on the command line as -Dtapestry.production-mode=false
		configuration.add(SymbolConstants.PRODUCTION_MODE, "true");
		configuration.add(SymbolConstants.FILE_CHECK_INTERVAL, "1 y");
		configuration.add(SymbolConstants.BLACKBIRD_ENABLED, String.format("!${%s}", SymbolConstants.PRODUCTION_MODE));

		configuration.add("tapestry.page-pool.hard-limit", "200");
	}

//	@SuppressWarnings("unchecked")
//	public static void contributeAlias(Configuration<AliasContribution> configuration) {
//		configuration.add(AliasContribution.create(MarkupWriterFactory.class, new XhtmlMarkupWriterFactoryImpl()));
//	}

//	/**
//	 * This is a service definition, the service will be named "TimingFilter".
//	 * The interface, RequestFilter, is used within the RequestHandler service
//	 * pipeline, which is built from the RequestHandler service configuration.
//	 * Tapestry IoC is responsible for passing in an appropriate Log instance.
//	 * Requests for static resources are handled at a higher level, so this
//	 * filter will only be invoked for Tapestry related requests.
//	 * 
//	 * <p>
//	 * Service builder methods are useful when the implementation is inline as
//	 * an inner class (as here) or require some other kind of special
//	 * initialization. In most cases, use the static bind() method instead.
//	 * 
//	 * <p>
//	 * If this method was named "build", then the service id would be taken from
//	 * the service interface and would be "RequestFilter". Since Tapestry
//	 * already defines a service named "RequestFilter" we use an explicit
//	 * service id that we can reference inside the contribution method.
//	 */
//	public RequestFilter buildTimingFilter(final Logger log) {
//		return new RequestFilter() {
//			public boolean service(Request request, Response response, RequestHandler handler) throws IOException {
//				if (log.isTraceEnabled()) {
//					long startTime = System.currentTimeMillis();
//					try {
//						// The reponsibility of a filter is to invoke the
//						// corresponding method
//						// in the handler. When you chain multiple filters
//						// together, each filter
//						// received a handler that is a bridge to the next
//						// filter.
//
//						return handler.service(request, response);
//					} finally {
//						long elapsed = System.currentTimeMillis() - startTime;
//						log.trace(String.format("Request time: %d ms (%s)", elapsed, request.getPath()));
//					}
//				} else {
//					return handler.service(request, response);
//				}
//			}
//		};
//	}
//
//	/**
//	 * This is a contribution to the RequestHandler service configuration. This
//	 * is how we extend Tapestry using the timing filter. A common use for this
//	 * kind of filter is transaction management or security.
//	 */
//	public void contributeRequestHandler(OrderedConfiguration<RequestFilter> configuration,
//			@InjectService("TimingFilter") RequestFilter filter) {
//		// Each contribution to an ordered configuration has a name, When
//		// necessary, you may
//		// set constraints to precisely control the invocation order of the
//		// contributed filter
//		// within the pipeline.
//
//		configuration.add("Timing", filter);
//	}
}
