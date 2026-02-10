package cl.k12.docrequest.pages;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.EventContext;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Log;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.Request;

import cl.k12.core.model.LoginFailure;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.Login;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.util.SafeCast;
import cl.k12.docrequest.services.DocRequestManager;

@Import(stylesheet="${docrequest.css}/docRequest.css")
public class ReviewDocRequest {

	@Inject
	private UserSessionState userSessionState;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private DocRequestManager docRequestManager;
	
	@Inject
	private ComponentResources componentResources;

	@InjectPage
	private ResourceHandlingError errorPage;

	@Inject
	private Block configureBlock;
	
	@Inject
	private Block reviewBlock;

	@Inject
	private Request request;

	@Inject
	private PageRenderLinkSource pageRenderLinkSource;

	private String action;

	/**
	 * Para poder acceder a esta página:<br />
	 * <ul>
	 * <li>El sitio tiene que ser un {@link Supporter} (Si no, se redirige a
	 * {@link ResourceHandlingError})</li>
	 * <li>El {@link User usuario} no puede ser el usuario anónimo (Si no, se
	 * redirige a {@link Login})</li>
	 * <li>El {@link User usuario} tiene que tener permisos (Si no, se redirige
	 * a {@link ResourceHandlingError})</li>
	 * <li>El {@link Supporter} tiene que tener el módulo DocRequest activado</li>
	 * </ul>
	 */
	Object onActivate(EventContext context) {
		User currentUser = userSessionState.getCurrentUser();
		Site site = siteLoader.getThisSite();
		Supporter supporter = null;

		if (SafeCast.is(site, Supporter.class)) {
			supporter = SafeCast.cast(site);
		} else {
			return errorPage.setMessage("El sitio desde el cual accede a esta página no es el sitio de un Sostenedor.");
		}

		if (currentUser.equals(User.ANONYMOUS)) {
			return pageRenderLinkSource.createPageRenderLinkWithContext(Login.class, LoginFailure.LOGIN_REQUIRED.encode(),componentResources.getPageName());
		}

		if (!docRequestManager.canUserProcessRequests(currentUser, supporter)) {
			return errorPage.setMessage("El usuario no tiene permisos para atender solicitudes.");
		}
		
		if (!docRequestManager.isActivatedForSupporter(supporter)) {
			return errorPage.setMessage("Este Sostenedor no tiene el módulo de solicitud de documentos activado.");
		}

		if (context.getCount() == 1) {
			try {
				this.action = context.get(String.class, 0);
			} catch (RuntimeException e) {
				this.action = null;
			}
		}

		return null;
	}

	@Log
	String onPassivate() {
		return this.action;
	}

	
	Object onConfigure() {
		if (request.isXHR()) {
			return configureBlock;
		} else {
			return pageRenderLinkSource.createPageRenderLinkWithContext(ReviewDocRequest.class, "Configure");
		}
	}

	Object onShowRequests() {
		if (request.isXHR()) {
			return reviewBlock;
		} else {
			return pageRenderLinkSource.createPageRenderLink(ReviewDocRequest.class);
		}
	}
	
	public Object getCurrentBlock() {
		if("Configure".equals(action)) {
			return configureBlock;
		} else {
			return reviewBlock;
		}
	}
}
