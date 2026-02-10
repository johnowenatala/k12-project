//Copyright 2007, 2008 The Apache Software Foundation

//Licensed under the Apache License, Version 2.0 (the "License");
//you may not use this file except in compliance with the License.
//You may obtain a copy of the License at

//http://www.apache.org/licenses/LICENSE-2.0

//Unless required by applicable law or agreed to in writing, software
//distributed under the License is distributed on an "AS IS" BASIS,
//WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
//See the License for the specific language governing permissions and
//limitations under the License.

package cl.k12.core.services;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.Validator;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.hibernate.HibernateTransactionAdvisor;
import org.apache.tapestry5.internal.InternalConstants;
import org.apache.tapestry5.ioc.Invocation;
import org.apache.tapestry5.ioc.MappedConfiguration;
import org.apache.tapestry5.ioc.MethodAdvice;
import org.apache.tapestry5.ioc.MethodAdviceReceiver;
import org.apache.tapestry5.ioc.ObjectLocator;
import org.apache.tapestry5.ioc.OrderedConfiguration;
import org.apache.tapestry5.ioc.ScopeConstants;
import org.apache.tapestry5.ioc.ServiceBinder;
import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.ioc.annotations.InjectService;
import org.apache.tapestry5.ioc.annotations.Local;
import org.apache.tapestry5.ioc.annotations.Marker;
import org.apache.tapestry5.ioc.annotations.Match;
import org.apache.tapestry5.ioc.annotations.Scope;
import org.apache.tapestry5.ioc.annotations.SubModule;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.ioc.services.Coercion;
import org.apache.tapestry5.ioc.services.CoercionTuple;
import org.apache.tapestry5.ioc.services.PropertyShadowBuilder;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.AssetFactory;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.services.BaseURLSource;
import org.apache.tapestry5.services.BindingFactory;
import org.apache.tapestry5.services.ClasspathAssetAliasManager;
import org.apache.tapestry5.services.ComponentEventResultProcessor;
import org.apache.tapestry5.services.Dispatcher;
import org.apache.tapestry5.services.Environment;
import org.apache.tapestry5.services.EnvironmentalShadowBuilder;
import org.apache.tapestry5.services.LibraryMapping;
import org.apache.tapestry5.services.MarkupRenderer;
import org.apache.tapestry5.services.MarkupRendererFilter;
import org.apache.tapestry5.services.PartialMarkupRenderer;
import org.apache.tapestry5.services.PartialMarkupRendererFilter;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.RequestExceptionHandler;
import org.apache.tapestry5.services.RequestFilter;
import org.apache.tapestry5.services.RequestGlobals;
import org.apache.tapestry5.services.RequestHandler;
import org.apache.tapestry5.services.Response;
import org.apache.tapestry5.services.javascript.JavaScriptStack;
import org.apache.tapestry5.services.javascript.JavaScriptStackSource;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;
import org.apache.tapestry5.services.javascript.StylesheetLink;
import org.apache.tapestry5.util.StringToEnumCoercion;
import org.slf4j.Logger;

import ac.simons.akismet.AkismetComment;
import cl.k12.commons.error.EmailErrorReporter;
import cl.k12.commons.error.ErrorReporter;
import cl.k12.commons.mail.MailAccount;
import cl.k12.commons.mail.services.EmailService;
import cl.k12.core.annotations.Error;
import cl.k12.core.annotations.GeneratedProvider;
import cl.k12.core.dispatchers.GeneratedContentDispatcher;
import cl.k12.core.exceptions.WrongSiteConfigurationException;
import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.Extension;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.folder.services.FolderModule;
import cl.k12.core.extensions.internal.BaseResourceAdapter;
import cl.k12.core.extensions.internal.CoreActionsAccessControlExtension;
import cl.k12.core.extensions.internal.EditorAdapter;
import cl.k12.core.extensions.internal.ResourceError;
import cl.k12.core.model.CommentsState;
import cl.k12.core.model.EditorType;
import cl.k12.core.model.InputStreamTemplateLoader;
import cl.k12.core.model.SiteStatus;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.dao.impl.DAOFactoryImpl;
import cl.k12.core.model.entities.Comment;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Site;
import cl.k12.core.resultprocessors.DecoratedRenderComponentEventResultProcessor;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.impl.AccessControlManagerImpl;
import cl.k12.core.services.impl.ActionRegisterImpl;
import cl.k12.core.services.impl.BaseURLSourceModified;
import cl.k12.core.services.impl.CommentsServiceImpl;
import cl.k12.core.services.impl.ConfigurationFactoryImpl;
import cl.k12.core.services.impl.DBPopulator;
import cl.k12.core.services.impl.DBStoredEmailServiceImpl;
import cl.k12.core.services.impl.EmbeddedResourceManagerImpl;
import cl.k12.core.services.impl.FeedbackMessagesSupportImpl;
import cl.k12.core.services.impl.FileManagerImpl;
import cl.k12.core.services.impl.FilteredRequestExceptionHandler;
import cl.k12.core.services.impl.GeneratedAssetFactory;
import cl.k12.core.services.impl.GroupManagerImpl;
import cl.k12.core.services.impl.HTML2TextParserImpl;
import cl.k12.core.services.impl.ImageAssetSourceImpl;
import cl.k12.core.services.impl.ImageInfoSourceImpl;
import cl.k12.core.services.impl.ImageServiceImpl;
import cl.k12.core.services.impl.LocalizedMessagesImpl;
import cl.k12.core.services.impl.LoginManagerImpl;
import cl.k12.core.services.impl.MessageManagerImpl;
import cl.k12.core.services.impl.ModerationManagerImpl;
import cl.k12.core.services.impl.NotificationManagerImpl;
import cl.k12.core.services.impl.PersonManagerImpl;
import cl.k12.core.services.impl.ResourceManagerImpl;
import cl.k12.core.services.impl.SiteLoaderImpl;
import cl.k12.core.services.impl.UserManagerImpl;
import cl.k12.core.services.impl.UserSessionStateSourceImpl;
import cl.k12.core.services.impl.VersionedResourceDataManagerImpl;
import cl.k12.core.services.internal.CSSGenerator;
import cl.k12.core.services.internal.ConcreteGenerator;
import cl.k12.core.services.internal.CoreConstants;
import cl.k12.core.services.internal.GeneratedType;
import cl.k12.core.services.internal.ImageGenerator;
import cl.k12.core.services.internal.JavaScriptGenerator;
import cl.k12.core.services.internal.K12CoreStack;
import cl.k12.core.util.K12Utils;
import cl.k12.core.util.SymbolConstants;
import cl.k12.core.validators.PhoneNumber;
import cl.k12.core.validators.Rut;
import cl.k12.core.validators.Username;
import cl.quilt.tapestry.akismet.services.AkismetSymbols;

import com.google.code.kaptcha.Constants;

import freemarker.template.DefaultObjectWrapper;

/**
 * This module is automatically included as part of the Tapestry IoC Registry,
 * it's a good place to configure and extend Tapestry, or to place your own
 * service definitions.
 */
@SubModule( { FolderModule.class })
public final class CoreModule {
	
	private final Environment environment;
	
	private final EnvironmentalShadowBuilder environmentalBuilder;
	
	public CoreModule(Environment environment, EnvironmentalShadowBuilder environmentalBuilder) {
		this.environment = environment;
		this.environmentalBuilder = environmentalBuilder;
	}
	
	@SuppressWarnings("unchecked")
	public static void bind(ServiceBinder binder) {

		binder.bind(DBPopulator.class).eagerLoad();
//
//		// Make bind() calls on the binder object to define most IoC services.
//		// Use service builder methods (example below) when the implementation
//		// is provided inline, or requires more initialization than simply
//		// invoking the constructor.
		binder.bind(TypesRegistry.class).eagerLoad();
		binder.bind(ExtensionRegistry.class).eagerLoad();
		binder.bind(ConfigurationFactory.class, ConfigurationFactoryImpl.class);
		binder.bind(DAOFactory.class, DAOFactoryImpl.class);
		binder.bind(ResourceExtension.class, ResourceError.class).withMarker(Error.class);
		binder.bind(ResourceManager.class, ResourceManagerImpl.class);
		binder.bind(VersionedResourceDataManager.class, VersionedResourceDataManagerImpl.class);
		binder.bind(EmbeddedResourceManager.class, EmbeddedResourceManagerImpl.class);
		binder.bind(ActionRegister.class, ActionRegisterImpl.class);
		binder.bind(UserManager.class, UserManagerImpl.class);
		binder.bind(GroupManager.class, GroupManagerImpl.class);
		binder.bind(FileManager.class, FileManagerImpl.class);
		binder.bind(ModerationManager.class, ModerationManagerImpl.class);
		binder.bind(ImageAssetSource.class, ImageAssetSourceImpl.class);
		binder.bind(MessageManager.class, MessageManagerImpl.class);
		binder.bind(NotificationManager.class, NotificationManagerImpl.class);
		binder.bind(AccessControlManager.class, AccessControlManagerImpl.class).scope(ScopeConstants.PERTHREAD);
		binder.bind(LocalizedMessages.class, LocalizedMessagesImpl.class); // .scope(ScopeConstants.PERTHREAD);

		binder.bind(ConcreteGenerator.class, CSSGenerator.class).withId(GeneratedType.CSS.name()).scope(
				ScopeConstants.PERTHREAD);
		binder.bind(ConcreteGenerator.class, JavaScriptGenerator.class).withId(GeneratedType.JAVASCRIPT.name()).scope(
				ScopeConstants.PERTHREAD);
		binder.bind(ConcreteGenerator.class, ImageGenerator.class).withId(GeneratedType.IMAGE.name()).scope(
				ScopeConstants.PERTHREAD);

		binder.bind(EmbeddedResourceAdapter.class, EditorAdapter.class).withId(
				ExtensionRegistry.Id.forClass(EditorAdapter.class));
		binder.bind(EmbeddedResourceAdapter.class, BaseResourceAdapter.class).withId(
				ExtensionRegistry.Id.forClass(BaseResourceAdapter.class));
		binder.bind(AccessControlExtension.class, CoreActionsAccessControlExtension.class).withId(
				ExtensionRegistry.Id.forClass(CoreActionsAccessControlExtension.class));

		binder.bind(CommentsService.class, CommentsServiceImpl.class);
		binder.bind(ImageInfoSource.class, ImageInfoSourceImpl.class);

		binder.bind(ServiceLocator.class);

		binder.bind(RequestExceptionHandler.class, FilteredRequestExceptionHandler.class).withId("FilteredRequestExceptionHandler");
		binder.bind(UserSessionStateSource.class, UserSessionStateSourceImpl.class).scope(ScopeConstants.PERTHREAD);

		binder.bind(BindingFactory.class, PMessageBindingFactory.class).withId("PMessageBindingFactory");
		
		binder.bind(ImageService.class, ImageServiceImpl.class);
//		binder.bind(TemplatedEmailService.class, MemoryPooledLocalEmailServiceImpl.class);
		binder.bind(TemplatedEmailService.class, DBStoredEmailServiceImpl.class).eagerLoad();
		binder.bind(LoginManager.class, LoginManagerImpl.class);
		binder.bind(HTML2TextParser.class, HTML2TextParserImpl.class);
		binder.bind(PersonManager.class, PersonManagerImpl.class);
		
	}
	
	/**
	 * Este método DEBE ser static pues de alguna forma tiene problemas con el servicio Alias si es que se inyecta Request en el módulo 
	 */
	public static void contributeTypeCoercer(@InjectService("RequestGlobals") final RequestGlobals requestGlobals,
			@SuppressWarnings("rawtypes") final org.apache.tapestry5.ioc.Configuration<CoercionTuple> configuration) {
		
		configuration.add(new CoercionTuple<String, EditorType>(String.class, EditorType.class, StringToEnumCoercion.create(EditorType.class)));
		configuration.add(new CoercionTuple<String, CommentsState>(String.class, CommentsState.class, StringToEnumCoercion.create(CommentsState.class)));
		
		configuration.add(new CoercionTuple<Comment, AkismetComment>(Comment.class, AkismetComment.class, new Coercion<Comment, AkismetComment>() {

					@Override
					public AkismetComment coerce(Comment input) {
						AkismetComment output = new AkismetComment();
						output.setCommentAuthor(input.getAuthor().getCompleteName());
						output.setCommentAuthorEmail(input.getAuthor().getEmail());
						output.setCommentContent(input.getBody());
						output.setCommentType("comment");
						output.setReferrer(input.getReferer());
						output.setUserAgent(input.getUserAgent());
						output.setUserIp(input.getUserIp());
						return output;
					}

				}));
	}
	
	public static void contributeServiceOverride(@SuppressWarnings("rawtypes") final MappedConfiguration<Class,Object> configuration, @Local final RequestExceptionHandler handler, @Local final ImageService imageService) {
		configuration.add(RequestExceptionHandler.class, handler);
		configuration.add(ImageService.class,imageService);
	}
	
	public static BaseURLSource decorateBaseURLSource(Request request, @Symbol(org.apache.tapestry5.SymbolConstants.PRODUCTION_MODE) boolean productionMode) {
		return new BaseURLSourceModified(request);
	}

    public FeedbackMessagesSupport buildFeedbackMessagesSupport()
    {
        return environmentalBuilder.build(FeedbackMessagesSupport.class);
    }
	
	public UserSessionState build(PropertyShadowBuilder shadowBuilder, UserSessionStateSource source) {
		return shadowBuilder.build(source, "current", UserSessionState.class);
	}

	@Scope(ScopeConstants.PERTHREAD)
	public Configuration build(ConfigurationFactory configurationFactory, Request request, Logger log) throws WrongSiteConfigurationException {
		return configurationFactory.getConfiguration(getRequestHostname(request, log));
	}

	@Scope(ScopeConstants.PERTHREAD)
	public SiteLoader build(HibernateSessionManager hsm, Request request, Logger log, DAOFactory factory) {
		return new SiteLoaderImpl(hsm, getRequestHostname(request, log), factory);
	}
	
	public ErrorReporter build(EmailService emailService) {
		return new EmailErrorReporter(emailService, "error@k12.cl", MailAccount.PLATAFORMA_ING, "k12-plattform@"+K12Utils.getLocalName());
	}

	public RequestFilter buildConfigurationChecker(final Logger log, final ConfigurationFactory factory) {
		return new RequestFilter() {
			public boolean service(Request request, Response response, RequestHandler handler) throws IOException {
				// TODO: con esto se puede dejar "libre" un path de manera que
				// NO sea manejado por el filtro de tapestry
				// if("/blabla".equals(request.getPath())) {
				// return false;
				// }
				String hostname = getRequestHostname(request, log);
				boolean startWithWWW = hostname != null
						&& hostname.startsWith("www.")
						&& !hostname.equals("www.k12.cl");
				boolean isK12Cl = "k12.cl".equals(hostname);
				
				if (startWithWWW || isK12Cl ) {
					String newURL = "http"
						+ (request.isSecure() ? "s" : "")
						+ "://"
						+ (isK12Cl ? "www.k12.cl" : hostname.substring(4))
						+ getPortURL(request)
						+ request.getPath();
					permanentForward(response, newURL);
					return true;
				}
				if (oldCoreFW(request,response,hostname)) {
					return true;
				}
				//SiteStatus factory.getStatusFor(hostname)
				Site site = factory.getSiteFor(hostname);
				
				if (site == null) {
					response.sendRedirect("/pages/notFound.html?url="+hostname);
					return true;
				}
				SiteStatus status = site.getStatus();
				switch (status) {
				case CLOSED_BY_END_OF_CONTRACT:
					response.sendRedirect("/pages/closed.html?sid="+site.getWebTrackingCode());
					return true;
				case TEMPORALY_SUSPENDED:
					response.sendRedirect("/pages/suspended.html?sid="+site.getWebTrackingCode());
					return true;
				default:
				}

				return handler.service(request, response);
			}
		};
	}
	
	@Marker(GeneratedProvider.class)
	public AssetFactory buildGeneratedAssetFactory(Configuration configuration, SiteLoader siteLoader, Request request,
			final ClasspathAssetAliasManager aliasManager, ServiceResources resources) {
		return new GeneratedAssetFactory(request, configuration, resources);
	}

//	public void contributePageRenderLinkTransformer(OrderedConfiguration<PageRenderLinkTransformer> configuration, final TypeCoercer typeCoercer) {
//		configuration.add("coreRedirect", new PageRenderLinkTransformer() {
//			
//			private static final String start = "/core/view/";
//			
//			@Override
//			public Link transformPageRenderLink(Link defaultLink, PageRenderRequestParameters parameters) {
//				return null;
//			}
//			
//			@Override
//			public PageRenderRequestParameters decodePageRenderRequest(Request request) {
//				// TODO: esto es mejor hacerlo con un filtro parece... pues esto igual muestra la misma url, no redirige y sería mejor que sí lo hiciese… o al menos buscar una forma de que igual redirija.
//				System.out.println("Tranformando: " + request.getPath());
//				String url = request.getPath();
//				if("GET".equals(request.getMethod()) && request.getParameterNames().isEmpty() && url.startsWith(start)) {
//					String idString = url.substring(start.length());
//					try {
//						long id = Long.parseLong(idString);
//						if(idString.equals(String.valueOf(id))) {
//							PageRenderRequestParameters params = new PageRenderRequestParameters("icore/viewcore", new ArrayEventContext(typeCoercer, id), false);
//							return params;
//						}
//					} catch (Exception e) {
//					}
//					return null;
//				} else {
//					return null;
//				}
//			}
//		});
//	}
	
	public static void contributeJavaScriptStackSource(MappedConfiguration<String, JavaScriptStack> configuration) {
		configuration.addInstance(CoreConstants.K12_CORE_STACK_NAME, K12CoreStack.class);
	}
	
	public void contributeMarkupRenderer(OrderedConfiguration<MarkupRendererFilter> configuration) {
		MarkupRendererFilter feedbackMessagesSupport = new MarkupRendererFilter() {
			public void renderMarkup(MarkupWriter writer, MarkupRenderer renderer) {
				JavaScriptSupport javaScriptSupport = environment.peekRequired(JavaScriptSupport.class);

				FeedbackMessagesSupportImpl feedbackMessagesSupport = new FeedbackMessagesSupportImpl(javaScriptSupport);

				environment.push(FeedbackMessagesSupport.class, feedbackMessagesSupport);

				renderer.renderMarkup(writer);

				environment.pop(FeedbackMessagesSupport.class);

				feedbackMessagesSupport.commit();
			}
		};

		configuration.add("FeedbackMessagesSupport", feedbackMessagesSupport, "after:JavaScriptSupport");
	}
	
	public void contributePartialMarkupRenderer(OrderedConfiguration<PartialMarkupRendererFilter> configuration) {
		PartialMarkupRendererFilter feedbackMessagesSupport = new PartialMarkupRendererFilter() {
			public void renderMarkup(MarkupWriter writer, JSONObject reply, PartialMarkupRenderer renderer) {
				JavaScriptSupport javaScriptSupport = environment.peekRequired(JavaScriptSupport.class);

				FeedbackMessagesSupportImpl feedbackMessagesSupport = new FeedbackMessagesSupportImpl(javaScriptSupport);

				environment.push(FeedbackMessagesSupport.class, feedbackMessagesSupport);

				renderer.renderMarkup(writer, reply);

				feedbackMessagesSupport.commit();

				environment.pop(FeedbackMessagesSupport.class);

			}
		};

		configuration.add("FeedbackMessagesSupport", feedbackMessagesSupport, "after:JavaScriptSupport");
	}

	public void contributeBindingSource(MappedConfiguration<String, BindingFactory> configuration,
			@InjectService("PMessageBindingFactory") BindingFactory pMessageBindingFactory) {
		configuration.add("p" + BindingConstants.MESSAGE, pMessageBindingFactory);
	}

	public void contributeAjaxComponentEventResultProcessor(
			@SuppressWarnings("rawtypes") MappedConfiguration<Class, ComponentEventResultProcessor> configuration) {
		configuration.addInstance(RenderDecorator.class, DecoratedRenderComponentEventResultProcessor.class);
	}

	public void contributeFieldValidatorSource(@SuppressWarnings("rawtypes") MappedConfiguration<String, Validator> configuration) {
		configuration.add("rut", new Rut());
		configuration.add("username", new Username());
		configuration.add("phoneNumber", new PhoneNumber());
	}

	public void contributeExtensionRegistry(
			MappedConfiguration<Class<? extends Extension>, ExtensionHeader> configuration) {
		configuration.add(BaseResourceAdapter.class, BaseResourceAdapter.header);
		configuration.add(EditorAdapter.class, EditorAdapter.header);
		configuration.add(CoreActionsAccessControlExtension.class, CoreActionsAccessControlExtension.header);
	}

	/**
	 * This is a contribution to the RequestHandler service configuration. This
	 * is how we extend Tapestry using the timing filter. A common use for this
	 * kind of filter is transaction management or security.
	 */
	public void contributeRequestHandler(OrderedConfiguration<RequestFilter> configuration,
			@InjectService("ConfigurationChecker") RequestFilter configurationChecker) {
		configuration.add("ConfigurationChecker", configurationChecker, "after:StaticFiles");
	}

	public void contributeHibernateEntityPackageManager(
			org.apache.tapestry5.ioc.Configuration<String> configuration) {
		configuration.add("cl.k12.core.model.entities");
	}
	
	public void contributeFactoryDefaults(MappedConfiguration<String, String> configuration) {

		configuration.add("css.relative.path", "css");
		configuration.add("js.relative.path", "js");
		configuration.add("images.relative.path", "images");
		configuration.add("lib.relative.path", "lib");

		// Esto debe ser especificado por cada módulo. Es el lugar en donde se
		// guardarn los assets de los mismos.
		configuration.add("core.assets.path", "cl/k12/core/assets");

		configuration.add("core.css", "classpath:${core.assets.path}/${css.relative.path}");
		configuration.add("core.js", "classpath:${core.assets.path}/${js.relative.path}");
		configuration.add("core.images", "classpath:${core.assets.path}/${images.relative.path}");
		configuration.add("core.lib", "classpath:${core.assets.path}/${lib.relative.path}");

		// This is for the TinyMCE Editor. To change the version, we just add
		// the new release and change this symbol.
		configuration.add("tinymce.path", "tiny_mce_3_4_2");
		configuration.add("core.tinymce", "${core.lib}/${tinymce.path}");

		// This is for the File Manager
		configuration.add(SymbolConstants.FILES_LOCATION, "/var/k12files");
		configuration.add(SymbolConstants.MOUNT_VERIFICATION_FILE, "ALIVE_FLARE");

	}
	
	public void contributeApplicationDefaults(MappedConfiguration<String, String> configuration) {
		configuration.add(AkismetSymbols.API_CONSUMER, "http://k12.cl");
		configuration.add(AkismetSymbols.API_KEY, "f72cc7bd087019f8f5fc659b9f3b59e5");
	}

	public void contributeClasspathAssetAliasManager(MappedConfiguration<String, String> configuration,
			@Symbol("core.assets.path") String coreAssetsPath,
			@Symbol("lib.relative.path") String libRelativePath,
			@Symbol("tinymce.path") String tinymceRelativePath) {
		// Esta contribución debe hacerla cada módulo, para mapear su path de
		// assets a algo que sea "[APP_VERSION]/[MODULO]"
		configuration.add("coreAssets", coreAssetsPath);
		configuration.add("tinymce", coreAssetsPath + "/" + libRelativePath + "/" + tinymceRelativePath);
	}

	public void contributeFreeMarkerService(DAOFactory factory,
			MappedConfiguration<String, freemarker.template.Configuration> configuration) {
		freemarker.template.Configuration fmConfiguration = new freemarker.template.Configuration();
		fmConfiguration.setObjectWrapper(new DefaultObjectWrapper());
		fmConfiguration.setWhitespaceStripping(false);
		fmConfiguration.setClassForTemplateLoading(fmConfiguration.getClass(), "/");
		fmConfiguration.setTemplateLoader(new InputStreamTemplateLoader());
		configuration.add("freemarker.configuration", fmConfiguration);
	}

	public void contributeAssetSource(MappedConfiguration<String, AssetFactory> configuration,
			@GeneratedProvider AssetFactory generatedAssetFactory) {
		configuration.add("generated", generatedAssetFactory);
	}

	public void contributeMasterDispatcher(OrderedConfiguration<Dispatcher> configuration, ObjectLocator locator) {
		// Looks for the root path and renders the start page. This is
		// maintained for compatibility
		// with earlier versions of Tapestry 5, it is recommended that an Index
		// page be used instead.

		configuration.add("GenCSS", locator.autobuild(GeneratedContentDispatcher.class), "before:Asset");
	}

	public void contributeComponentClassResolver(org.apache.tapestry5.ioc.Configuration<LibraryMapping> configuration) {
		configuration.add(new LibraryMapping("icore", "cl.k12.core"));
	}

	public void contributeValidationMessagesSource(OrderedConfiguration<String> configuration) {
		configuration.add("k12-Default", "cl/k12/core/validators/ValidationMessages", "before:*");
	}
	
	public void contributeKaptchaProducer(MappedConfiguration<String, String> config) {
		config.add(Constants.KAPTCHA_TEXTPRODUCER_FONT_NAMES, "Comic Sans MS, Trebuchet MS, Arial");
		config.add(Constants.KAPTCHA_TEXTPRODUCER_FONT_SIZE, "36");
		config.add(Constants.KAPTCHA_TEXTPRODUCER_FONT_COLOR, "221,218,209");
		config.add(Constants.KAPTCHA_NOISE_COLOR, "147,188,216");
		config.add(Constants.KAPTCHA_BACKGROUND_CLR_FROM, "52,52,52");
		config.add(Constants.KAPTCHA_BACKGROUND_CLR_TO, "83,83,83");
		config.add(Constants.KAPTCHA_BORDER, "yes");
		config.add(Constants.KAPTCHA_BORDER_COLOR, "102,102,102");
		config.add(Constants.KAPTCHA_BORDER_THICKNESS, "2");
		config.add(Constants.KAPTCHA_IMAGE_HEIGHT, "50");
		config.add(Constants.KAPTCHA_IMAGE_WIDTH, "200");
		config.add(Constants.KAPTCHA_TEXTPRODUCER_CHAR_LENGTH, "5");
	}
	
	@Match( { "*Manager", "*DAO" })
	public void adviseTransactions(HibernateTransactionAdvisor advisor, MethodAdviceReceiver receiver) {
		advisor.addTransactionCommitAdvice(receiver);
	}
	
	public void adviseJavaScriptStackSource(final AssetSource assetSource, final JavaScriptStackSource javaScriptStackSource, MethodAdviceReceiver receiver) {
		final Asset jquery = assetSource.getExpandedAsset("${core.lib}/jquery/jquery-1.4.4.min.js");
		MethodAdvice advice = new MethodAdvice() {
			
			class NewCoreJavaScriptStack implements JavaScriptStack {
				
				private JavaScriptStack delegate;
				
				public NewCoreJavaScriptStack(JavaScriptStack delegate) {
					this.delegate = delegate;
				}
				
				@Override
				public List<StylesheetLink> getStylesheets() {
					return delegate.getStylesheets();
				}
				
				@Override
				public List<String> getStacks() {
					return delegate.getStacks();
				}
				
				@Override
				public List<Asset> getJavaScriptLibraries() {
					List<Asset> assets = delegate.getJavaScriptLibraries();
					assets.add(0, jquery);
					return assets;
				}
				
				@Override
				public String getInitialization() {
					return delegate.getInitialization();
				}
				
			}
			
			@Override
			public void advise(Invocation invocation) {
				invocation.proceed();
				try {
					String stackName = (String) invocation.getParameter(0);
					if (InternalConstants.CORE_STACK_NAME.equals(stackName)) {
						final JavaScriptStack jss = (JavaScriptStack) invocation.getResult();
						JavaScriptStack newJss = new NewCoreJavaScriptStack(jss);
						invocation.overrideResult(newJss);
					}
				} catch (Exception e) {
				}
			}
		};
		
		try {
			receiver.adviseMethod(JavaScriptStackSource.class.getMethod("getStack", String.class), advice);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void permanentForward(Response response,String url) throws IOException {
		response.setStatus(HttpServletResponse.SC_MOVED_PERMANENTLY);
		response.setHeader("Location", url);
		PrintWriter out = response.getPrintWriter("text/html");
		out.print("<html><body><a href=\"" + url + "\">Continuar</a></body></html>");
	}
	
	private boolean oldCoreFW(Request request, Response response, String hostname) throws IOException {
		String newURLPath = null;
		String path = request.getPath();
		String pathLowerCased = path.toLowerCase();
		if (!pathLowerCased.startsWith("/core")) {
			return false;
		}
		if (pathLowerCased.startsWith("/core/view/")) {
			newURLPath = "/icore/viewcore/"+path.substring(11); 
		} else if (pathLowerCased.equals("/core/view")) {
			newURLPath = "/icore/viewcore";
		} else if (pathLowerCased.startsWith("/core/embeddedresourcepage/")) {
			newURLPath = "/i"+path.substring(1); 
		}
		if (newURLPath != null) {
			String newURL = "http"
				+ (request.isSecure() ? "s" : "")
				+ "://"
				+ hostname
				+ getPortURL(request)
				+ newURLPath;
			permanentForward(response, newURL);
			return true;
		}

		
		return false;
	}
	
	private String getRequestHostname(Request request, Logger log) {
		try {
			String hostname = (request.getHeader("Host").split(":"))[0];
			return hostname;
		} catch (Exception e) {
			log.error("Error getting hostname from "
					+ request.getHeader("Host")
					+ " - "
					+ Arrays.toString(request.getHeaderNames().toArray()), e);
			return null;
		}
	}

	private String getPortURL(Request request) {
		try {
			String port = (request.getHeader("Host").split(":"))[1];
			if (port != null && !"80".equals(port)) {
				return ":" + port;
			}
		} catch (Exception e) {
		}
		return "";
	}
	
	
}
