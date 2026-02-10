package cl.k12.docrequest.pages;

import java.io.IOException;

import org.apache.tapestry5.ajax.MultiZoneUpdate;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.ComponentEventResultProcessor;

import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.Login;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.SafeCast;
import cl.k12.docrequest.services.DocRequestManager;

@Import(stylesheet="${docrequest.css}/docRequest.css")
public class CreateDocRequest {
	@Inject
	private UserSessionState userSessionState;

	@Inject
	private UserManager userManager;

	@Inject
	private SiteLoader siteLoader;
	
	@Inject
	private DocRequestManager docRequestManager;
	
	@InjectPage
	private ResourceHandlingError errorPage;

	@InjectComponent
	private Zone docRequestsArea;

	@SuppressWarnings("unchecked")
	@Environmental
	private ComponentEventResultProcessor componentEventResultProcessor;

	/**
	 * <p>
	 * Revisa si el sitio que está viendo esta página es un {@link Supporter} o
	 * un {@link School} asociado a un {@link Supporter} Si no es, entonces se
	 * va a {@link ResourceHandlingError}.
	 * </p>
	 * 
	 * <p>
	 * Luego, revisa el {@link User}. Si es anónimo, lo redirige al
	 * {@link Login}. Si no, revisa si es un trabajador dependiente de un
	 * {@link Supporter}. Si es así, entonces continúa con el resto del request
	 * a la página. Si no, entonces redirige a {@link ResourceHandlingError}.
	 * </p>
	 * 
	 * <p>
	 * Si lo es, revisa si el {@link Supporter} tiene el módulo activado.
	 * </p>
	 * 
	 * @return
	 */
	Object onActivate() {
		// TODO: Implementar esto usando un AccessControlManager!
		// La lata de esto que, segun el AccessControlManager, los
		// administradores siempre pueden hacer lo qeu quieran. Sin embargo, en
		// este caso, por mucho qeu sea un administrador, si el sitio no tiene
		// un Supporter asociado, entonces el administrador no debiera poder
		// hacer nada... por eso, para los usuarios normales esto no hay
		// problema, pero para los administradores esto falla.
		
		// Una vez que los cambios hechos en AccessControlManager para que los
		// Administradores también tengan una revisión de permisos basada al
		// menos en el sitio sobre el cual son administradores, la
		// implementación sería como la que está más abajo.
		
//		try {
//			accessControlManager.check(DocRequestAction.CREATE_DOC_REQUEST.toAction(), null, site);
//		} catch (ActionCheckFailureException e) {
//			return errorPage.setMessage(e.getLocalizedMessage());
//		}
//		
//		return null;
		
		User currentUser = userSessionState.getCurrentUser();
		Site site = siteLoader.getThisSite();

		School school = null;
		Supporter supporter = null;
		
		if (SafeCast.is(site, School.class)) {
			school = SafeCast.cast(site);
			if (school.getSupporter() == null) {
				return errorPage.setMessage("Está accediendo a esta página desde un sitio que no tiene un Sostenedor asociado.");
			} else {
				supporter = school.getSupporter();
			}
		} else if(SafeCast.is(site, Supporter.class)) {
			supporter = SafeCast.cast(site);
		} else { 
			return errorPage.setMessage("Está accediendo a esta página desde un sitio que no es un Supporter o un School.");
		}

		

		if(!docRequestManager.isActivatedForSupporter(supporter)) {
			return errorPage.setMessage("Está accediendo a esta página pero el Sostenedor asociado no tiene activado el módulo de solicitud de documentos.");
		}

		if (currentUser.equals(User.ANONYMOUS)) {
			return Login.class;
		}

		if (userManager.isDependantWorker(currentUser, site)) {
			return null;
		}

		return errorPage.setMessage("Sólo los usuarios dependientes de un sostenedor pueden acceder a esta página. Le recomendamos que revise su Rol en su cuenta.");
	}

	@SuppressWarnings("unchecked")
	void onRefresh() throws IOException {
		componentEventResultProcessor.processResultValue(new MultiZoneUpdate("docRequestsArea", docRequestsArea
				.getBody()));
	}

}
