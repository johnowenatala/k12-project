/**
 * $Id: FilteredRequestExceptionHandler.java 3263 2011-11-10 21:57:07Z john $
 * Created by john
 */
package cl.k12.core.services.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletResponse;

import org.apache.tapestry5.internal.services.RequestPageCache;
import org.apache.tapestry5.internal.structure.Page;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.runtime.Component;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.services.ExceptionReporter;
import org.apache.tapestry5.services.RequestExceptionHandler;
import org.apache.tapestry5.services.Response;
import org.apache.tapestry5.services.ResponseRenderer;
import org.hibernate.ObjectNotFoundException;
import org.slf4j.Logger;

import cl.k12.core.exceptions.AccessToResourceNotAllowedException;
import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.IllegalPageArgumentException;
import cl.k12.core.exceptions.ResourceException;
import cl.k12.core.exceptions.ResourceNotFoundException;
import cl.k12.core.exceptions.WrongSiteConfigurationException;
import cl.k12.core.ipages.ErrorPage;
import cl.k12.core.pages.error.ApplicationError;
import cl.k12.core.pages.error.Forbidden;
import cl.k12.core.pages.error.InternalServerError;
import cl.k12.core.pages.error.PageNotFound;
import cl.k12.core.pages.error.SiteUnavailable;
import cl.k12.core.services.Configuration;
import cl.k12.core.util.K12Utils;

/**
 * @author john
 * 
 */
public class FilteredRequestExceptionHandler implements RequestExceptionHandler {

	/**
	 * Maxima profundidad en la cual se buscara por una excepcion en la lista de causas.
	 */
	private static final int MAX_DEPTH = 5;
	
	
	private final Logger logger;
	private final ResponseRenderer renderer;
	private final RequestPageCache pageCache;
	private final String tapestryErrorPageName;
	private final Response response;
	private final boolean productionMode;
	private ComponentSource componentSource;
	private Configuration configuration;
	
	private long uid = 0;
	private final String sid;

	public FilteredRequestExceptionHandler(final Logger logger, 
			final ResponseRenderer renderer, 
			final RequestPageCache pageCache, 
			final ComponentSource componentSource,
			final Configuration configuration,
			@Inject @Symbol(org.apache.tapestry5.SymbolConstants.EXCEPTION_REPORT_PAGE) final String pageName, final Response response,
			@Symbol(org.apache.tapestry5.SymbolConstants.PRODUCTION_MODE) boolean productionMode) {
		this.logger = logger;
		this.renderer = renderer;
		this.pageCache = pageCache;
		this.componentSource = componentSource;
		this.configuration = configuration;
		this.tapestryErrorPageName = pageName;
		this.response = response;
//		this.productionMode = true;
		this.productionMode = productionMode;
		String serverName = K12Utils.getLocalName();
		this.sid = serverName.substring(0,Math.min(2, serverName.length())).toUpperCase();
	}

	public void handleRequestException(Throwable exception) throws IOException {

		String exceptionMessage = "[ "
				+ exception.getClass().getName()
				+ "] ";

		Throwable[] exceptions = exceptionStack(exception); 
		
		/*
		 * si la excepcion es totalmente desconocida de por qué pasa, entonces
		 * respondemos con un "lo sentimos, no sabemos que paso, ..." porque
		 * puede ser nuestra culpa. Loguear en este caso, y es deseable
		 * avisarnos. Hay otros casos que sabemos que se gatilla una excepcion,
		 * por ejemplo, si hay algun caracter que tapestry no puede interpretar
		 * (p.e. hay una ','), sabemos que esa URL nunca es valida, y debiéramos
		 * responder 405. Tal vez hayan otros casos que se hagan conocidos,
		 */

		String message;
		
		if ((message = isAccessControlError(exceptions)) != null) {
			forbiddenResponse(exception,message);
		} else if ((message = isDecodePathError(exceptions)) != null) {
			exceptionMessage += message;
			warn("URL invalida: " + exceptionMessage, exception);
			notFoundForEverResponse(exception,message);
		} else if ((message = isUnavailableSite(exceptions)) != null) {
			exceptionMessage += message;
			logger.info("Sitio no disponible: " + exceptionMessage);
			response(SiteUnavailable.class,HttpServletResponse.SC_NOT_FOUND,exception,message);
		} else if ((message = isPageIllegalArgumentException(exceptions)) != null) {
			exceptionMessage += message;
			warn("Argumentos invalidos para la pagina: " + exceptionMessage, exception);
			notFound404Response(exception,message);
		} else if ((message = isResourceNotFound(exceptions)) != null) {
			exceptionMessage += message;
			warn("Material no encontrado: " + exceptionMessage, exception);
			notFound404Response(exception, message);
		} else if ((message = isApplicationError(exceptions)) != null) {
			exceptionMessage += message;
			logger.error("Error interno en la aplicación: " + exceptionMessage, exception);
			applicationErrorResponse(exception, message);
		} else {
			//
			message = "Codigo único para seguimiento: "+sid+getUID();
			exceptionMessage += message;
			logger.error("Excepción inesperada!!!!: " + exceptionMessage, exception);
			internalErrorResponse(exception,message);
		}

	}
	/*
	 * /document/edit/115715
org.apache.tapestry5.ioc.internal.OperationException: cl.k12.core.exceptions.AccessToResourceNotAllowedException: cl.k12.core.exceptions.ActionCheckFailureException: No posee los permisos suficientes para editar el material
	at org.apache.tapestry5.ioc.internal.OperationTrackerImpl.logAndRethrow(OperationTrackerImpl.java:102)
	at org.apache.tapestry5.ioc.internal.OperationTrackerImpl.invoke(OperationTrackerImpl.java:69)
	at org.apache.tapestry5.ioc.internal.PerThreadOperationTracker.invoke(PerThreadOperationTracker.java:68)
	at org.apache.tapestry5.ioc.internal.RegistryImpl.invoke(RegistryImpl.java:1057)
	at org.apache.tapestry5.internal.structure.ComponentPageElementResourcesImpl.invoke(ComponentPageElementResourcesImpl.java:141)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.triggerContextEvent(ComponentPageElementImpl.java:1073)
	at org.apache.tapestry5.internal.structure.InternalComponentResourcesImpl.triggerContextEvent(InternalComponentResourcesImpl.java:287)
	at org.apache.tapestry5.internal.services.PageActivatorImpl.activatePage(PageActivatorImpl.java:34)
	at $PageActivator_12ba5c78588.activatePage($PageActivator_12ba5c78588.java)
	at org.apache.tapestry5.internal.services.PageRenderRequestHandlerImpl.handle(PageRenderRequestHandlerImpl.java:57)
	at org.apache.tapestry5.services.TapestryModule$36.handle(TapestryModule.java:2312)
	at $PageRenderRequestHandler_12ba5c78589.handle($PageRenderRequestHandler_12ba5c78589.java)
	at $PageRenderRequestHandler_12ba5c78583.handle($PageRenderRequestHandler_12ba5c78583.java)
	at org.apache.tapestry5.internal.services.ComponentRequestHandlerTerminator.handlePageRender(ComponentRequestHandlerTerminator.java:48)
	at org.apache.tapestry5.services.InitializeActivePageName.handlePageRender(InitializeActivePageName.java:47)
	at $ComponentRequestHandler_12ba5c78584.handlePageRender($ComponentRequestHandler_12ba5c78584.java)
	at $ComponentRequestHandler_12ba5c78567.handlePageRender($ComponentRequestHandler_12ba5c78567.java)
	at org.apache.tapestry5.internal.services.PageRenderDispatcher.dispatch(PageRenderDispatcher.java:45)
	at $Dispatcher_12ba5c7856b.dispatch($Dispatcher_12ba5c7856b.java)
	at $Dispatcher_12ba5c78562.dispatch($Dispatcher_12ba5c78562.java)
	at org.apache.tapestry5.services.TapestryModule$RequestHandlerTerminator.service(TapestryModule.java:320)
	at cl.k12.core.services.CoreModule$1.service(CoreModule.java:301)
	at $RequestFilter_12ba5c78561.service($RequestFilter_12ba5c78561.java)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.RequestErrorFilter.service(RequestErrorFilter.java:26)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.services.TapestryModule$4.service(TapestryModule.java:982)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.services.TapestryModule$3.service(TapestryModule.java:972)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.StaticFilesFilter.service(StaticFilesFilter.java:90)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:90)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:80)
	at org.apache.tapestry5.ioc.internal.util.ConcurrentBarrier.withRead(ConcurrentBarrier.java:85)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter.service(CheckForUpdatesFilter.java:103)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at $RequestHandler_12ba5c78559.service($RequestHandler_12ba5c78559.java)
	at org.apache.tapestry5.services.TapestryModule$HttpServletRequestHandlerTerminator.service(TapestryModule.java:271)
	at org.apache.tapestry5.internal.gzip.GZipFilter.service(GZipFilter.java:53)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.upload.internal.services.MultipartServletRequestFilter.service(MultipartServletRequestFilter.java:44)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.internal.services.IgnoredPathsFilter.service(IgnoredPathsFilter.java:62)
	at $HttpServletRequestFilter_12ba5c78558.service($HttpServletRequestFilter_12ba5c78558.java)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.services.TapestryModule$2.service(TapestryModule.java:926)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at $HttpServletRequestHandler_12ba5c78556.service($HttpServletRequestHandler_12ba5c78556.java)
	at org.apache.tapestry5.TapestryFilter.doFilter(TapestryFilter.java:147)
	at org.mortbay.jetty.servlet.ServletHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at com.howgoodiwas.util.DisableUrlSessionFilter.doFilter(DisableUrlSessionFilter.java:124)
	at org.mortbay.jetty.servlet.ServletHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at org.mortbay.jetty.servlet.ServletHandler.handle(ServletHandler.java:360)
	at org.mortbay.jetty.security.SecurityHandler.handle(SecurityHandler.java:216)
	at org.mortbay.jetty.servlet.SessionHandler.handle(SessionHandler.java:181)
	at org.mortbay.jetty.handler.ContextHandler.handle(ContextHandler.java:722)
	at org.mortbay.jetty.webapp.WebAppContext.handle(WebAppContext.java:404)
	at org.mortbay.jetty.handler.HandlerWrapper.handle(HandlerWrapper.java:139)
	at org.mortbay.jetty.Server.handle(Server.java:324)
	at org.mortbay.jetty.HttpConnection.handleRequest(HttpConnection.java:505)
	at org.mortbay.jetty.HttpConnection$RequestHandler.headerComplete(HttpConnection.java:828)
	at org.mortbay.jetty.HttpParser.parseNext(HttpParser.java:514)
	at org.mortbay.jetty.HttpParser.parseAvailable(HttpParser.java:211)
	at org.mortbay.jetty.HttpConnection.handle(HttpConnection.java:380)
	at org.mortbay.io.nio.SelectChannelEndPoint.run(SelectChannelEndPoint.java:395)
	at org.mortbay.thread.BoundedThreadPool$PoolThread.run(BoundedThreadPool.java:450)
Caused by: org.apache.tapestry5.runtime.ComponentEventException: cl.k12.core.exceptions.AccessToResourceNotAllowedException: cl.k12.core.exceptions.ActionCheckFailureException: No posee los permisos suficientes para editar el material
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.processEventTriggering(ComponentPageElementImpl.java:1152)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.access$3000(ComponentPageElementImpl.java:72)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl$7.invoke(ComponentPageElementImpl.java:1077)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl$7.invoke(ComponentPageElementImpl.java:1074)
	at org.apache.tapestry5.ioc.internal.OperationTrackerImpl.invoke(OperationTrackerImpl.java:65)
	... 65 more
Caused by: java.lang.RuntimeException: cl.k12.core.exceptions.AccessToResourceNotAllowedException: cl.k12.core.exceptions.ActionCheckFailureException: No posee los permisos suficientes para editar el material
	at cl.k12.document.pages.EditDocument.onActivate(EditDocument.java:192)
	at cl.k12.document.pages.EditDocument$MethodAccess_onActivate_12ba5c785b5.invoke(EditDocument$MethodAccess_onActivate_12ba5c785b5.java)
	at org.apache.tapestry5.internal.transform.BaseEventHandlerMethodInvoker.invokeEventHandlerMethod(BaseEventHandlerMethodInvoker.java:52)
	at org.apache.tapestry5.internal.transform.OnEventWorker$4.invokeEventHandlers(OnEventWorker.java:157)
	at org.apache.tapestry5.internal.transform.OnEventWorker$4.advise(OnEventWorker.java:136)
	at org.apache.tapestry5.internal.services.AbstractComponentMethodInvocation.proceed(AbstractComponentMethodInvocation.java:86)
	at cl.k12.document.pages.EditDocument.dispatchComponentEvent(EditDocument.java)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.dispatchEvent(ComponentPageElementImpl.java:942)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.processEventTriggering(ComponentPageElementImpl.java:1132)
	... 69 more
Caused by: cl.k12.core.exceptions.AccessToResourceNotAllowedException: cl.k12.core.exceptions.ActionCheckFailureException: No posee los permisos suficientes para editar el material
	at cl.k12.document.pages.EditDocument.onActivate(EditDocument.java:167)
	... 77 more
Caused by: cl.k12.core.exceptions.ActionCheckFailureException: No posee los permisos suficientes para editar el material
	at cl.k12.core.services.impl.AccessControlManagerImpl.check(AccessControlManagerImpl.java:79)
	at $AccessControlManager_12ba5c787d3.check($AccessControlManager_12ba5c787d3.java)
	at $AccessControlManager_12ba5c7852d.check($AccessControlManager_12ba5c7852d.java)
	at cl.k12.document.pages.EditDocument.onActivate(EditDocument.java:161)
	... 77 more

	 */
	/**
	 * Dice si es el stack de causas corresponde a una excepcion por
	 * falta de permisos al acceder a un material.
	 * Retorna el mensaje asociado o null si no corresponde este error.
	 * Criterio usado: alguna excepcion en el stack de causas
	 * es {@link AccessToResourceNotAllowedException}
	 */
	public String isAccessControlError(Throwable[] exceptions) {
		for (int i = exceptions.length -1; i >= 0; i--) {
			if (exceptions[i] instanceof AccessToResourceNotAllowedException) {
				return exceptions[i].getMessage();
			}
		}
		return null;
	}

	/*
	 * /$cheese
java.lang.IllegalArgumentException: Input string '$cheese' is not valid; the '$' character at position 1 should be followed by another '$' or a four digit hex number (a unicode value).
	at org.apache.tapestry5.internal.services.URLEncoderImpl.decode(URLEncoderImpl.java:138)
	at $URLEncoder_12ba5c78581.decode($URLEncoder_12ba5c78581.java)
	at org.apache.tapestry5.internal.services.ContextPathEncoderImpl.decodePath(ContextPathEncoderImpl.java:84)
	at $ContextPathEncoder_12ba5c78575.decodePath($ContextPathEncoder_12ba5c78575.java)
	at org.apache.tapestry5.internal.services.ComponentEventLinkEncoderImpl.checkIfPage(ComponentEventLinkEncoderImpl.java:342)
	at org.apache.tapestry5.internal.services.ComponentEventLinkEncoderImpl.decodePageRenderRequest(ComponentEventLinkEncoderImpl.java:333)
	at org.apache.tapestry5.internal.services.linktransform.LinkTransformerInterceptor.decodePageRenderRequest(LinkTransformerInterceptor.java:68)
	at $ComponentEventLinkEncoder_12ba5c78568.decodePageRenderRequest($ComponentEventLinkEncoder_12ba5c78568.java)
	at org.apache.tapestry5.internal.services.PageRenderDispatcher.dispatch(PageRenderDispatcher.java:41)
	at $Dispatcher_12ba5c7856b.dispatch($Dispatcher_12ba5c7856b.java)
	at $Dispatcher_12ba5c78562.dispatch($Dispatcher_12ba5c78562.java)
	at org.apache.tapestry5.services.TapestryModule$RequestHandlerTerminator.service(TapestryModule.java:320)
	at cl.k12.core.services.CoreModule$1.service(CoreModule.java:301)
	at $RequestFilter_12ba5c78561.service($RequestFilter_12ba5c78561.java)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.RequestErrorFilter.service(RequestErrorFilter.java:26)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.services.TapestryModule$4.service(TapestryModule.java:982)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.services.TapestryModule$3.service(TapestryModule.java:972)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.StaticFilesFilter.service(StaticFilesFilter.java:90)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:90)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:80)
	at org.apache.tapestry5.ioc.internal.util.ConcurrentBarrier.withRead(ConcurrentBarrier.java:85)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter.service(CheckForUpdatesFilter.java:103)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at $RequestHandler_12ba5c78559.service($RequestHandler_12ba5c78559.java)
	at org.apache.tapestry5.services.TapestryModule$HttpServletRequestHandlerTerminator.service(TapestryModule.java:271)
	at org.apache.tapestry5.internal.gzip.GZipFilter.service(GZipFilter.java:53)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.upload.internal.services.MultipartServletRequestFilter.service(MultipartServletRequestFilter.java:44)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.internal.services.IgnoredPathsFilter.service(IgnoredPathsFilter.java:62)
	at $HttpServletRequestFilter_12ba5c78558.service($HttpServletRequestFilter_12ba5c78558.java)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.services.TapestryModule$2.service(TapestryModule.java:926)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at $HttpServletRequestHandler_12ba5c78556.service($HttpServletRequestHandler_12ba5c78556.java)
	at org.apache.tapestry5.TapestryFilter.doFilter(TapestryFilter.java:147)
	at org.mortbay.jetty.servlet.ServletHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at com.howgoodiwas.util.DisableUrlSessionFilter.doFilter(DisableUrlSessionFilter.java:124)
	at org.mortbay.jetty.servlet.ServletHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at org.mortbay.jetty.servlet.ServletHandler.handle(ServletHandler.java:360)
	at org.mortbay.jetty.security.SecurityHandler.handle(SecurityHandler.java:216)
	at org.mortbay.jetty.servlet.SessionHandler.handle(SessionHandler.java:181)
	at org.mortbay.jetty.handler.ContextHandler.handle(ContextHandler.java:722)
	at org.mortbay.jetty.webapp.WebAppContext.handle(WebAppContext.java:404)
	at org.mortbay.jetty.handler.HandlerWrapper.handle(HandlerWrapper.java:139)
	at org.mortbay.jetty.Server.handle(Server.java:324)
	at org.mortbay.jetty.HttpConnection.handleRequest(HttpConnection.java:505)
	at org.mortbay.jetty.HttpConnection$RequestHandler.headerComplete(HttpConnection.java:828)
	at org.mortbay.jetty.HttpParser.parseNext(HttpParser.java:514)
	at org.mortbay.jetty.HttpParser.parseAvailable(HttpParser.java:211)
	at org.mortbay.jetty.HttpConnection.handle(HttpConnection.java:380)
	at org.mortbay.io.nio.SelectChannelEndPoint.run(SelectChannelEndPoint.java:395)
	at org.mortbay.thread.BoundedThreadPool$PoolThread.run(BoundedThreadPool.java:450)
	 */
	/*
	 * /component/option,com_events/catids,19/task,view_year/year,2009/month,11/day,17/Itemid,29/
java.lang.IllegalArgumentException: Input string 'option,com_events' is not valid; the character ',' at position 7 is not valid.
	at org.apache.tapestry5.internal.services.URLEncoderImpl.decode(URLEncoderImpl.java:144)
	at $URLEncoder_12ba5cfeb25.decode($URLEncoder_12ba5cfeb25.java)
	at org.apache.tapestry5.internal.services.ContextPathEncoderImpl.decodePath(ContextPathEncoderImpl.java:84)
	at $ContextPathEncoder_12ba5cfeb1a.decodePath($ContextPathEncoder_12ba5cfeb1a.java)
	at org.apache.tapestry5.internal.services.ComponentEventLinkEncoderImpl.checkIfPage(ComponentEventLinkEncoderImpl.java:342)
	at org.apache.tapestry5.internal.services.ComponentEventLinkEncoderImpl.decodePageRenderRequest(ComponentEventLinkEncoderImpl.java:333)
	at org.apache.tapestry5.internal.services.linktransform.LinkTransformerInterceptor.decodePageRenderRequest(LinkTransformerInterceptor.java:68)
	at $ComponentEventLinkEncoder_12ba5cfeb0f.decodePageRenderRequest($ComponentEventLinkEncoder_12ba5cfeb0f.java)
	at org.apache.tapestry5.internal.services.PageRenderDispatcher.dispatch(PageRenderDispatcher.java:41)
	at $Dispatcher_12ba5cfeb10.dispatch($Dispatcher_12ba5cfeb10.java)
	at $Dispatcher_12ba5cfeb06.dispatch($Dispatcher_12ba5cfeb06.java)
	at org.apache.tapestry5.services.TapestryModule$RequestHandlerTerminator.service(TapestryModule.java:320)
	at org.apache.tapestry5.internal.services.RequestErrorFilter.service(RequestErrorFilter.java:26)
	at $RequestHandler_12ba5cfeb07.service($RequestHandler_12ba5cfeb07.java)
	at org.apache.tapestry5.services.TapestryModule$4.service(TapestryModule.java:982)
	at $RequestHandler_12ba5cfeb07.service($RequestHandler_12ba5cfeb07.java)
	at org.apache.tapestry5.services.TapestryModule$3.service(TapestryModule.java:972)
	at $RequestHandler_12ba5cfeb07.service($RequestHandler_12ba5cfeb07.java)
	at cl.k12.core.services.CoreModule$1.service(CoreModule.java:301)
	at $RequestFilter_12ba5cfeb03.service($RequestFilter_12ba5cfeb03.java)
	at $RequestHandler_12ba5cfeb07.service($RequestHandler_12ba5cfeb07.java)
	at org.apache.tapestry5.internal.services.StaticFilesFilter.service(StaticFilesFilter.java:90)
	at $RequestHandler_12ba5cfeb07.service($RequestHandler_12ba5cfeb07.java)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:90)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:80)
	at org.apache.tapestry5.ioc.internal.util.ConcurrentBarrier.withRead(ConcurrentBarrier.java:85)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter.service(CheckForUpdatesFilter.java:103)
	at $RequestHandler_12ba5cfeb07.service($RequestHandler_12ba5cfeb07.java)
	at $RequestHandler_12ba5cfeafd.service($RequestHandler_12ba5cfeafd.java)
	at org.apache.tapestry5.services.TapestryModule$HttpServletRequestHandlerTerminator.service(TapestryModule.java:271)
	at org.apache.tapestry5.internal.gzip.GZipFilter.service(GZipFilter.java:53)
	at $HttpServletRequestHandler_12ba5cfeaff.service($HttpServletRequestHandler_12ba5cfeaff.java)
	at org.apache.tapestry5.upload.internal.services.MultipartServletRequestFilter.service(MultipartServletRequestFilter.java:44)
	at $HttpServletRequestHandler_12ba5cfeaff.service($HttpServletRequestHandler_12ba5cfeaff.java)
	at org.apache.tapestry5.internal.services.IgnoredPathsFilter.service(IgnoredPathsFilter.java:62)
	at $HttpServletRequestFilter_12ba5cfeafc.service($HttpServletRequestFilter_12ba5cfeafc.java)
	at $HttpServletRequestHandler_12ba5cfeaff.service($HttpServletRequestHandler_12ba5cfeaff.java)
	at org.apache.tapestry5.services.TapestryModule$2.service(TapestryModule.java:926)
	at $HttpServletRequestHandler_12ba5cfeaff.service($HttpServletRequestHandler_12ba5cfeaff.java)
	at $HttpServletRequestHandler_12ba5cfeafa.service($HttpServletRequestHandler_12ba5cfeafa.java)
	at org.apache.tapestry5.TapestryFilter.doFilter(TapestryFilter.java:147)
	at org.mortbay.jetty.servlet.ServletHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at com.howgoodiwas.util.DisableUrlSessionFilter.doFilter(DisableUrlSessionFilter.java:124)
	at org.mortbay.jetty.servlet.Servode) {
		// logger.error("Excepcion")
		// }letHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at org.mortbay.jetty.servlet.ServletHandler.handle(ServletHandler.java:360)
	at org.mortbay.jetty.security.SecurityHandler.handle(SecurityHandler.java:216)
	at org.mortbay.jetty.servlet.SessionHandler.handle(SessionHandler.java:181)
	at org.mortbay.jetty.handler.ContextHandler.handle(ContextHandler.java:722)
	at org.mortbay.jetty.webapp.WebAppContext.handle(WebAppContext.java:404)
	at org.mortbay.jetty.handler.HandlerWrapper.handle(HandlerWrapper.java:139)
	at org.mortbay.jetty.Server.handle(Server.java:324)
	at org.mortbay.jetty.HttpConnection.handleRequest(HttpConnection.java:505)
	at org.mortbay.jetty.HttpConnection$RequestHandler.headerComplete(HttpConnection.java:828)
	at org.mortbay.jetty.HttpParser.parseNext(HttpParser.java:514)
	at org.mortbay.jetty.HttpParser.parseAvailable(HttpParser.java:211)
	at org.mortbay.jetty.HttpConnection.handle(HttpConnection.java:380)
	at org.mortbay.io.nio.SelectChannelEndPoint.run(SelectChannelEndPoint.java:395)
	at org.mortbay.thread.BoundedThreadPool$PoolThread.run(BoundedThreadPool.java:450)

	 */
	/**
	 * Dice si falla porque la URL es invalida ante Tapestry,
	 * por lo que jamas debiera volver a ser intentada.
	 * Retorna el mensaje asociado o null si no corresponde este error.
	 * Criterio: la primera excepcion es una {@link IllegalArgumentException}
	 * y en su stack trace contiene al metodo
	 * {@link org.apache.tapestry5.internal.services.ContextPathEncoderImpl#decodePath(String)}
	 */
	public String isDecodePathError(Throwable[] exceptions) {
		if (exceptions.length == 0) {
			return null;
		}
		Throwable t = exceptions[0];
		if (t == null || !(t instanceof IllegalArgumentException)) {
			return null;
		}
		StackTraceElement[] stack = t.getStackTrace();
		if (stack != null) {
			for (StackTraceElement stackTraceElement : stack) {
				if (stackTraceElement != null
						&& "org.apache.tapestry5.internal.services.ContextPathEncoderImpl".equals(stackTraceElement.getClassName())
						&& "decodePath".equals(stackTraceElement.getMethodName())) {
					return "Direccion URL invalida";
				}
			}
		}
		return null;
	}

	

	/*
	 * /icore/viewcore/tomcat
org.apache.tapestry5.ioc.internal.OperationException: Exception in method cl.k12.core.pages.ViewCore.onActivate(long) (at ViewCore.java:124), parameter #1: Coercion of tomcat to type java.lang.Long (via String --> Long) failed: For input string: "tomcat"
	at org.apache.tapestry5.ioc.internal.OperationTrackerImpl.logAndRethrow(OperationTrackerImpl.java:102)
	at org.apache.tapestry5.ioc.internal.OperationTrackerImpl.invoke(OperationTrackerImpl.java:69)
	at org.apache.tapestry5.ioc.internal.PerThreadOperationTracker.invoke(PerThreadOperationTracker.java:68)
	at org.apache.tapestry5.ioc.internal.RegistryImpl.invoke(RegistryImpl.java:1057)
	at org.apache.tapestry5.internal.structure.ComponentPageElementResourcesImpl.invoke(ComponentPageElementResourcesImpl.java:141)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.triggerContextEvent(ComponentPageElementImpl.java:1073)
	at org.apache.tapestry5.internal.structure.InternalComponentResourcesImpl.triggerContextEvent(InternalComponentResourcesImpl.java:287)
	at org.apache.tapestry5.internal.services.PageActivatorImpl.activatePage(PageActivatorImpl.java:34)
	at $PageActivator_12ba5c78588.activatePage($PageActivator_12ba5c78588.java)
	at org.apache.tapestry5.internal.services.PageRenderRequestHandlerImpl.handle(PageRenderRequestHandlerImpl.java:57)
	at org.apache.tapestry5.services.TapestryModule$36.handle(TapestryModule.java:2312)
	at $PageRenderRequestHandler_12ba5c78589.handle($PageRenderRequestHandler_12ba5c78589.java)
	at $PageRenderRequestHandler_12ba5c78583.handle($PageRenderRequestHandler_12ba5c78583.java)
	at org.apache.tapestry5.internal.services.ComponentRequestHandlerTerminator.handlePageRender(ComponentRequestHandlerTerminator.java:48)
	at org.apache.tapestry5.services.InitializeActivePageName.handlePageRender(InitializeActivePageName.java:47)
	at $ComponentRequestHandler_12ba5c78584.handlePageRender($ComponentRequestHandler_12ba5c78584.java)
	at $ComponentRequestHandler_12ba5c78567.handlePageRender($ComponentRequestHandler_12ba5c78567.java)
	at org.apache.tapestry5.internal.services.PageRenderDispatcher.dispatch(PageRenderDispatcher.java:45)
	at $Dispatcher_12ba5c7856b.dispatch($Dispatcher_12ba5c7856b.java)
	at $Dispatcher_12ba5c78562.dispatch($Dispatcher_12ba5c78562.java)
	at org.apache.tapestry5.services.TapestryModule$RequestHandlerTerminator.service(TapestryModule.java:320)
	at cl.k12.core.services.CoreModule$1.service(CoreModule.java:301)
	at $RequestFilter_12ba5c78561.service($RequestFilter_12ba5c78561.java)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.RequestErrorFilter.service(RequestErrorFilter.java:26)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.services.TapestryModule$4.service(TapestryModule.java:982)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.services.TapestryModule$3.service(TapestryModule.java:972)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.StaticFilesFilter.service(StaticFilesFilter.java:90)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:90)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:80)
	at org.apache.tapestry5.ioc.internal.util.ConcurrentBarrier.withRead(ConcurrentBarrier.java:85)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter.service(CheckForUpdatesFilter.java:103)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at $RequestHandler_12ba5c78559.service($RequestHandler_12ba5c78559.java)
	at org.apache.tapestry5.services.TapestryModule$HttpServletRequestHandlerTerminator.service(TapestryModule.java:271)
	at org.apache.tapestry5.internal.gzip.GZipFilter.service(GZipFilter.java:53)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.upload.internal.services.MultipartServletRequestFilter.service(MultipartServletRequestFilter.java:44)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.internal.services.IgnoredPathsFilter.service(IgnoredPathsFilter.java:62)
	at $HttpServletRequestFilter_12ba5c78558.service($HttpServletRequestFilter_12ba5c78558.java)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.services.TapestryModule$2.service(TapestryModule.java:926)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at $HttpServletRequestHandler_12ba5c78556.service($HttpServletRequestHandler_12ba5c78556.java)
	at org.apache.tapestry5.TapestryFilter.doFilter(TapestryFilter.java:147)
	at org.mortbay.jetty.servlet.ServletHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at com.howgoodiwas.util.DisableUrlSessionFilter.doFilter(DisableUrlSessionFilter.java:124)
	at org.mortbay.jetty.servlet.ServletHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at org.mortbay.jetty.servlet.ServletHandler.handle(ServletHandler.java:360)
	at org.mortbay.jetty.security.SecurityHandler.handle(SecurityHandler.java:216)
	at org.mortbay.jetty.servlet.SessionHandler.handle(SessionHandler.java:181)
	at org.mortbay.jetty.handler.ContextHandler.handle(ContextHandler.java:722)
	at org.mortbay.jetty.webapp.WebAppContext.handle(WebAppContext.java:404)
	at org.mortbay.jetty.handler.HandlerWrapper.handle(HandlerWrapper.java:139)
	at org.mortbay.jetty.Server.handle(Server.java:324)
	at org.mortbay.jetty.HttpConnection.handleRequest(HttpConnection.java:505)
	at org.mortbay.jetty.HttpConnection$RequestHandler.headerComplete(HttpConnection.java:828)
	at org.mortbay.jetty.HttpParser.parseNext(HttpParser.java:514)
	at org.mortbay.jetty.HttpParser.parseAvailable(HttpParser.java:211)
	at org.mortbay.jetty.HttpConnection.handle(HttpConnection.java:380)
	at org.mortbay.io.nio.SelectChannelEndPoint.run(SelectChannelEndPoint.java:395)
	at org.mortbay.thread.BoundedThreadPool$PoolThread.run(BoundedThreadPool.java:450)
Caused by: org.apache.tapestry5.runtime.ComponentEventException: Exception in method cl.k12.core.pages.ViewCore.onActivate(long) (at ViewCore.java:124), parameter #1: Coercion of tomcat to type java.lang.Long (via String --> Long) failed: For input string: "tomcat"
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.processEventTriggering(ComponentPageElementImpl.java:1152)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.access$3000(ComponentPageElementImpl.java:72)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl$7.invoke(ComponentPageElementImpl.java:1077)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl$7.invoke(ComponentPageElementImpl.java:1074)
	at org.apache.tapestry5.ioc.internal.OperationTrackerImpl.invoke(OperationTrackerImpl.java:65)
	... 65 more
Caused by: java.lang.IllegalArgumentException: Exception in method cl.k12.core.pages.ViewCore.onActivate(long) (at ViewCore.java:124), parameter #1: Coercion of tomcat to type java.lang.Long (via String --> Long) failed: For input string: "tomcat"
	at org.apache.tapestry5.internal.services.ComponentEventImpl.coerceContext(ComponentEventImpl.java:87)
	at org.apache.tapestry5.internal.transform.OnEventWorker$8.valueForEventHandlerMethodParameter(OnEventWorker.java:345)
	at org.apache.tapestry5.internal.transform.OnEventWorker$7.constructParameters(OnEventWorker.java:331)
	at org.apache.tapestry5.internal.transform.BaseEventHandlerMethodInvoker.invokeEventHandlerMethod(BaseEventHandlerMethodInvoker.java:52)
	at org.apache.tapestry5.internal.transform.OnEventWorker$4.invokeEventHandlers(OnEventWorker.java:157)
	at org.apache.tapestry5.internal.transform.OnEventWorker$4.advise(OnEventWorker.java:136)
	at org.apache.tapestry5.internal.services.AbstractComponentMethodInvocation.proceed(AbstractComponentMethodInvocation.java:86)
	at cl.k12.core.pages.ViewCore.dispatchComponentEvent(ViewCore.java)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.dispatchEvent(ComponentPageElementImpl.java:942)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.processEventTriggering(ComponentPageElementImpl.java:1132)
	... 69 more
Caused by: java.lang.RuntimeException: Coercion of tomcat to type java.lang.Long (via String --> Long) failed: For input string: "tomcat"
	at org.apache.tapestry5.ioc.internal.services.TypeCoercerImpl$TargetCoercion.coerce(TypeCoercerImpl.java:76)
	at org.apache.tapestry5.ioc.internal.services.TypeCoercerImpl.coerce(TypeCoercerImpl.java:144)
	at $TypeCoercer_12ba5c784f5.coerce($TypeCoercer_12ba5c784f5.java)
	at org.apache.tapestry5.internal.services.TypeCoercedValueEncoderFactory$1.toValue(TypeCoercedValueEncoderFactory.java:45)
	at org.apache.tapestry5.internal.services.ContextValueEncoderImpl.toValue(ContextValueEncoderImpl.java:47)
	at $ContextValueEncoder_12ba5c78580.toValue($ContextValueEncoder_12ba5c78580.java)
	at org.apache.tapestry5.internal.URLEventContext.get(URLEventContext.java:43)
	at org.apache.tapestry5.internal.services.ComponentEventImpl.coerceContext(ComponentEventImpl.java:83)
	... 78 more
Caused by: java.lang.NumberFormatException: For input string: "tomcat"
	at java.lang.NumberFormatException.forInputString(NumberFormatException.java:48)
	at java.lang.Long.parseLong(Long.java:410)
	at java.lang.Long.<init>(Long.java:678)
	at org.apache.tapestry5.ioc.services.TapestryIOCModule$8.coerce(TapestryIOCModule.java:199)
	at org.apache.tapestry5.ioc.services.TapestryIOCModule$8.coerce(TapestryIOCModule.java:196)
	at org.apache.tapestry5.ioc.services.CoercionTuple$CoercionWrapper.coerce(CoercionTuple.java:53)
	at org.apache.tapestry5.ioc.internal.services.TypeCoercerImpl$TargetCoercion.coerce(TypeCoercerImpl.java:72)
	... 85 more

	 */
	/**
	 * Determina si la excepcion corresponde a una pagina o componente de k12 a la cual se le entrego
	 * un parametro incorrecto para su activacion o ejecucion.
	 * Retorna el mensaje asociado o null si no corresponde este error.
	 * Criterio:
	 * en algun lugar hay un {@link IllegalPageArgumentException} en el stack de excepciones o
	 * en algun lugar hay una IllegalArgumentException cuyo texto:
	 * -comienza con "Exception in method cl.k12."
	 * -contiene la palabra pages o components
	 */
	public String isPageIllegalArgumentException(Throwable[] exceptions) {
		for (int i = 0; i < exceptions.length; i++) {
			if (exceptions[i] instanceof IllegalPageArgumentException) {
				return exceptions[i].getMessage();
			}
			if (exceptions[i] instanceof IllegalArgumentException) {
				String message = exceptions[i].getMessage();
				if (message != null 
						&& message.startsWith("Exception in method cl.k12.") 
						&& (message.indexOf("pages",28) > -1
								|| message.indexOf("components",28) > -1)) {
					return "Direccion invalida";
				} else {
					return null;
				}
			}
		}
		return null;
	}

	/*
	 * /icore/viewcore/115
org.apache.tapestry5.ioc.internal.OperationException: No row with the given identifier exists: [cl.k12.core.model.entities.Resource#115]
	at org.apache.tapestry5.ioc.internal.OperationTrackerImpl.logAndRethrow(OperationTrackerImpl.java:102)
	at org.apache.tapestry5.ioc.internal.OperationTrackerImpl.invoke(OperationTrackerImpl.java:69)
	at org.apache.tapestry5.ioc.internal.PerThreadOperationTracker.invoke(PerThreadOperationTracker.java:68)
	at org.apache.tapestry5.ioc.internal.RegistryImpl.invoke(RegistryImpl.java:1057)
	at org.apache.tapestry5.internal.structure.ComponentPageElementResourcesImpl.invoke(ComponentPageElementResourcesImpl.java:141)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.triggerContextEvent(ComponentPageElementImpl.java:1073)
	at org.apache.tapestry5.internal.structure.InternalComponentResourcesImpl.triggerContextEvent(InternalComponentResourcesImpl.java:287)
	at org.apache.tapestry5.internal.services.PageActivatorImpl.activatePage(PageActivatorImpl.java:34)
	at $PageActivator_12ba5c78588.activatePage($PageActivator_12ba5c78588.java)
	at org.apache.tapestry5.internal.services.PageRenderRequestHandlerImpl.handle(PageRenderRequestHandlerImpl.java:57)
	at org.apache.tapestry5.services.TapestryModule$36.handle(TapestryModule.java:2312)
	at $PageRenderRequestHandler_12ba5c78589.handle($PageRenderRequestHandler_12ba5c78589.java)
	at $PageRenderRequestHandler_12ba5c78583.handle($PageRenderRequestHandler_12ba5c78583.java)
	at org.apache.tapestry5.internal.services.ComponentRequestHandlerTerminator.handlePageRender(ComponentRequestHandlerTerminator.java:48)
	at org.apache.tapestry5.services.InitializeActivePageName.handlePageRender(InitializeActivePageName.java:47)
	at $ComponentRequestHandler_12ba5c78584.handlePageRender($ComponentRequestHandler_12ba5c78584.java)
	at $ComponentRequestHandler_12ba5c78567.handlePageRender($ComponentRequestHandler_12ba5c78567.java)
	at org.apache.tapestry5.internal.services.PageRenderDispatcher.dispatch(PageRenderDispatcher.java:45)
	at $Dispatcher_12ba5c7856b.dispatch($Dispatcher_12ba5c7856b.java)
	at $Dispatcher_12ba5c78562.dispatch($Dispatcher_12ba5c78562.java)
	at org.apache.tapestry5.services.TapestryModule$RequestHandlerTerminator.service(TapestryModule.java:320)
	at cl.k12.core.services.CoreModule$1.service(CoreModule.java:301)
	at $RequestFilter_12ba5c78561.service($RequestFilter_12ba5c78561.java)
	at $RequestHandler_12ba5c78563.serviceode) {
		// logger.error("Excepcion")
		// }($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.RequestErrorFilter.service(RequestErrorFilter.java:26)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.services.TapestryModule$4.service(TapestryModule.java:982)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.services.TapestryModule$3.service(TapestryModule.java:972)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.StaticFilesFilter.service(StaticFilesFilter.java:90)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:90)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter$2.invoke(CheckForUpdatesFilter.java:80)
	at org.apache.tapestry5.ioc.internal.util.ConcurrentBarrier.withRead(ConcurrentBarrier.java:85)
	at org.apache.tapestry5.internal.services.CheckForUpdatesFilter.service(CheckForUpdatesFilter.java:103)
	at $RequestHandler_12ba5c78563.service($RequestHandler_12ba5c78563.java)
	at $RequestHandler_12ba5c78559.service($RequestHandler_12ba5c78559.java)
	at org.apache.tapestry5.services.TapestryModule$HttpServletRequestHandlerTerminator.service(TapestryModule.java:271)
	at org.apache.tapestry5.internal.gzip.GZipFilter.service(GZipFilter.java:53)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.upload.internal.services.MultipartServletRequestFilter.service(MultipartServletRequestFilter.java:44)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.internal.services.IgnoredPathsFilter.service(IgnoredPathsFilter.java:62)
	at $HttpServletRequestFilter_12ba5c78558.service($HttpServletRequestFilter_12ba5c78558.java)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at org.apache.tapestry5.services.TapestryModule$2.service(TapestryModule.java:926)
	at $HttpServletRequestHandler_12ba5c7855b.service($HttpServletRequestHandler_12ba5c7855b.java)
	at $HttpServletRequestHandler_12ba5c78556.service($HttpServletRequestHandler_12ba5c78556.java)
	at org.apache.tapestry5.TapestryFilter.doFilter(TapestryFilter.java:147)
	at org.mortbay.jetty.servlet.ServletHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at com.howgoodiwas.util.DisableUrlSessionFilter.doFilter(DisableUrlSessionFilter.java:124)
	at org.mortbay.jetty.servlet.ServletHandler$CachedChain.doFilter(ServletHandler.java:1084)
	at org.mortbay.jetty.servlet.ServletHandler.handle(ServletHandler.java:360)
	at org.mortbay.jetty.security.SecurityHandler.handle(SecurityHandler.java:216)
	at org.mortbay.jetty.servlet.SessionHandler.handle(SessionHandler.java:181)
	at org.mortbay.jetty.handler.ContextHandler.handle(ContextHandler.java:722)
	at org.mortbay.jetty.webapp.WebAppContext.handle(WebAppContext.java:404)
	at org.mortbay.jetty.handler.HandlerWrapper.handle(HandlerWrapper.java:139)
	at org.mortbay.jetty.Server.handle(Server.java:324)
	at org.mortbay.jetty.HttpConnection.handleRequest(HttpConnection.java:505)
	at org.mortbay.jetty.HttpConnection$RequestHandler.headerComplete(HttpConnection.java:828)
	at org.mortbay.jetty.HttpParser.parseNext(HttpParser.java:514)
	at org.mortbay.jetty.HttpParser.parseAvailable(HttpParser.java:211)
	at org.mortbay.jetty.HttpConnection.handle(HttpConnection.java:380)
	at org.mortbay.io.nio.SelectChannelEndPoint.run(SelectChannelEndPoint.java:395)
	at org.mortbay.thread.BoundedThreadPool$PoolThread.run(BoundedThreadPool.java:450)
Caused by: org.apache.tapestry5.runtime.ComponentEventException: No row with the given identifier exists: [cl.k12.core.model.entities.Resource#115]
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.processEventTriggering(ComponentPageElementImpl.java:1152)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.access$3000(ComponentPageElementImpl.java:72)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl$7.invoke(ComponentPageElementImpl.java:1077)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl$7.invoke(ComponentPageElementImpl.java:1074)
	at org.apache.tapestry5.ioc.internal.OperationTrackerImpl.invoke(OperationTrackerImpl.java:65)
	... 65 more
Caused by: org.hibernate.ObjectNotFoundException: No row with the given identifier exists: [cl.k12.core.model.entities.Resource#115]
	at cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO.retrieveOnSite(AbstractHibernateSitedDAO.java:34)
	at cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO.retrieveOnThisSite(AbstractHibernateSitedDAO.java:38)
	at cl.k12.core.services.impl.ResourceManagerImpl.getResource(ResourceManagerImpl.java:493)
	at cl.k12.core.services.impl.ResourceManagerImpl.getResource(ResourceManagerImpl.java:455)
	at cl.k12.core.services.impl.ResourceManagerImpl.get(ResourceManagerImpl.java:142)
	at $ResourceManager_12ba5c787c6.get($ResourceManager_12ba5c787c6.java)
	at $ResourceManager_12ba5c785b2.get($ResourceManager_12ba5c785b2.java)
	at cl.k12.core.pages.ViewCore._$advised$onActivate(ViewCore.java:124)
	at cl.k12.core.pages.ViewCore$onActivate$invocation_12ba5c840da.invokeAdvisedMethod(ViewCore$onActivate$invocation_12ba5c840da.java)
	at org.apache.tapestry5.internal.services.AbstractComponentMethodInvocation.proceed(AbstractComponentMethodInvocation.java:77)
	at org.apache.tapestry5.ioc.internal.services.LoggingAdvice.advise(LoggingAdvice.java:37)
	at org.apache.tapestry5.internal.transform.LogWorker$1.advise(LogWorker.java:54)
	at org.apache.tapestry5.internal.services.AbstractComponentMethodInvocation.proceed(AbstractComponentMethodInvocation.java:86)
	at cl.k12.core.pages.ViewCore.onActivate(ViewCore.java)
	at cl.k12.core.pages.ViewCore$MethodAccess_onActivate_12ba5c78820.invoke(ViewCore$MethodAccess_onActivate_12ba5c78820.java)
	at org.apache.tapestry5.internal.transform.BaseEventHandlerMethodInvoker.invokeEventHandlerMethod(BaseEventHandlerMethodInvoker.java:52)
	at org.apache.tapestry5.internal.transform.OnEventWorker$4.invokeEventHandlers(OnEventWorker.java:157)
	at org.apache.tapestry5.internal.transform.OnEventWorker$4.advise(OnEventWorker.java:136)
	at org.apache.tapestry5.internal.services.AbstractComponentMethodInvocation.proceed(AbstractComponentMethodInvocation.java:86)
	at cl.k12.core.pages.ViewCore.dispatchComponentEvent(ViewCore.java)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.dispatchEvent(ComponentPageElementImpl.java:942)
	at org.apache.tapestry5.internal.structure.ComponentPageElementImpl.processEventTriggering(ComponentPageElementImpl.java:1132)
	... 69 more

	 */
	/**
	 * Determina si la excepcion corresponde a la respuesta de un intento de ver un material
	 * que no existe (al menos no para este sitio)
	 * Retorna el mensaje asociado o null si no corresponde este error.
	 * Criterio:
	 * hay un {@link ObjectNotFoundException} en el stack de excepciones
	 */
	public String isResourceNotFound(Throwable[] exceptions) {
		for (int i = 0; i < exceptions.length; i++) {
			if (exceptions[i] instanceof ResourceNotFoundException) {
				return "Material no encontrado";
			} 
			if (exceptions[i] instanceof FileNotFoundException) {
				return "Archivo no encontrado";
			}
			if (exceptions[i] instanceof ObjectNotFoundException) {
				return "ObjectNotFound";
			}
		}
		return null;
	}
	
	public String isUnavailableSite(Throwable[] exceptions) {
		try {
			configuration.getIndexResource();
		} catch (Exception e) {
			exceptions = exceptionStack(e);
		}
		for (int i = exceptions.length -1; i >= 0; i--) {
//			System.out.println("##### " + exceptions[i].getClass().getSimpleName());
//			Throwable e = exceptions[i].getCause();
//			System.out.println("##### " + (e == null ? "null" : e.getClass().getSimpleName()));
			if (exceptions[i] instanceof WrongSiteConfigurationException) {
				WrongSiteConfigurationException ex = (WrongSiteConfigurationException) exceptions[i];
				if (ex.getSiteConfiguration() == null) {
					//cuando la configuracion esta mala porque es null,
					//es un caso conocido de un sitio de baja
					return exceptions[i].getMessage();
				}
			}
		}
		return null;
	}
	
	public String isApplicationError(Throwable[] exceptions) {
		for (int i = exceptions.length -1; i >= 0; i--) {
			if (exceptions[i] instanceof ResourceException) {
				return exceptions[i].getMessage();
			}
		}
		return null;
	}

	private void warn(String message, Throwable exception) {
		if (productionMode) {
			logger.warn(message);
		} else {
			logger.warn(message, exception);
		}
	}
	
	private void forbiddenResponse(Throwable exception, String message) throws IOException {
		response(Forbidden.class,HttpServletResponse.SC_FORBIDDEN,exception,message);
	}


	private void notFoundForEverResponse(Throwable exception, String message) throws IOException {
//		response(InternalServerError.class,HttpServletResponse.SC_GONE,exception,message);
		notFoundResponse(HttpServletResponse.SC_GONE, exception, message);
	}

	private void notFound404Response(Throwable exception, String message) throws IOException {
		notFoundResponse(HttpServletResponse.SC_NOT_FOUND, exception, message);
	}

	/**
	 * Uso interno para una respuesta de not found
	 * @param exception
	 * @throws IOException
	 */
	private void notFoundResponse(int statusCodex, Throwable exception, String message) throws IOException {
		response(PageNotFound.class,statusCodex,exception,message);
	}
	/**
	 * Uso interno para un errores que no interfieren con el layout
	 * @param exception
	 * @throws IOException
	 */
	private void applicationErrorResponse(Throwable exception, String message) throws IOException {
		response(ApplicationError.class,HttpServletResponse.SC_INTERNAL_SERVER_ERROR,exception,message);
	}

	/**
	 * 
	 * @param exception
	 * @throws IOException
	 */
	private void internalErrorResponse(Throwable exception, String message) throws IOException {
		response(InternalServerError.class,HttpServletResponse.SC_INTERNAL_SERVER_ERROR,exception,message);
	}

	private void response(Class<? extends ErrorPage> pageClass, int statusCodex, Throwable exception, String message) throws IOException {
		int sc = statusCodex;
		if (!productionMode) {
			defaultTapestryHandler(sc, exception);
			return;
		}
		
		response.setStatus(sc);
//		response.setHeader("X-Tapestry-ErrorMessage", InternalUtils.toMessage(exception));
		
		Component page = componentSource.getPage(pageClass);
		
		ErrorPage errorPage = (ErrorPage) page;
		
		// Let the page set up for the new exception.
		
		errorPage.setDetailMessage(message);
		
		renderer.renderPageMarkupResponse(page.getComponentResources().getCompleteId());
	}
	
	/**
	 * Este metodo es una copia del método
	 * {@link org.apache.tapestry5.internal.services.DefaultRequestExceptionHandler#handleRequestException(Throwable)}
	 * pero con las siguientes diferencias:
	 * <ul>
	 * <li>El statusCode es un parametro y no es fijo SC_INTERNAL_SERVER_ERROR</li>
	 * <li>No loguea</li>
	 * </ul>
	 * 
	 * @param statusCode
	 *            un HttpServletResponse.SC_...
	 * @param exception
	 * @throws IOException
	 */
	private void defaultTapestryHandler(int statusCode, Throwable exception) throws IOException {

		// TAP5-233: Make sure the client knows that an error occurred.

		response.setStatus(statusCode);
//		response.setHeader("X-Tapestry-ErrorMessage", InternalUtils.toMessage(exception));

		Page page = pageCache.get(tapestryErrorPageName);

		ExceptionReporter rootComponent = (ExceptionReporter) page.getRootComponent();

		// Let the page set up for the new exception.

		rootComponent.reportException(exception);

		renderer.renderPageMarkupResponse(page.getName());
	}
	
	private Throwable[] exceptionStack(Throwable throwable) {
		List<Throwable> throwableList = new ArrayList<Throwable>();
		Throwable last = null;
		int depth = 0;
		while (throwable != null && throwable != last) {
			throwableList.add(throwable);
			last = throwable;
			throwable = throwable.getCause();
			if (++depth >= MAX_DEPTH) {
				//alcanzamos la profundidad maxima!
				break;
			}
		}
		return throwableList.toArray(new Throwable[throwableList.size()]);
	}
	
	private synchronized long getUID() {
		return uid++;
	}
}
