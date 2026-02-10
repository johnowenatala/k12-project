/**
 * $Id: PermissionAssigner.java 2547 2010-12-07 14:10:07Z john $
 */
package cl.k12.docrequest.components;

import java.util.List;

import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;

import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.SafeCast;
import cl.k12.docrequest.components.base.AbstractDocRequestMessages;
import cl.k12.docrequest.pages.ReviewDocRequest;
import cl.k12.docrequest.services.DocRequestManager;

/**
 * @author reacuna
 * 
 */
public class PermissionAssigner extends AbstractDocRequestMessages {

	/**
	 * Limite de cuantos usuarios se buscan.
	 */
	private static final int USERS_RESULTS_LIMIT = 10;

	private static final String PERMISSION_ASSIGNER_ZONE_CLIENT_ID = "permissionAssignerZoneClientId";

	@Inject
	private DocRequestManager docRequestManager;

	@Inject
	private SiteLoader siteLoader;

	@Inject
	private UserManager userManager;

	@Inject
	private Request request;

	@Inject
	private Messages messages;

	@SuppressWarnings("unused")
	@Property
	private User user;

	@Property
	private Long userId;

	@InjectComponent
	private Zone permissionAssignerZone;

	public List<User> getUsersWithPermissions() {
		return docRequestManager.getUsersWithPermissions(SafeCast.cast(siteLoader.getThisSite(), Supporter.class));
	}

	/**
	 * Este componente sólo se despliega para los Administradores de un
	 * {@link Supporter}.
	 * 
	 * @return
	 */
	boolean setupRender() {
		return userManager.isAdmin();
	}

	List<User> onProvideCompletions(String partialUserText) {
		List<User> users = userManager.findUsersStartingWith(partialUserText, USERS_RESULTS_LIMIT, null);
		return users;
	}

	@CommitAfter
	Object onSuccess() {
		RenderDecorator dr = new RenderDecorator(permissionAssignerZone.getBody());
		if (userManager.isAdmin()) {
			User user = userManager.loadUser(userId.intValue());
			Supporter supporter = SafeCast.cast(siteLoader.getThisSite());
			if (!docRequestManager.canUserProcessRequests(user, supporter)) {
				docRequestManager.givePermission(user, supporter);
				dr.success(messages.format("user-permission-granted", user.getDisplayName()));
			} else {
				if (userManager.isAdmin(user)) {
					dr.info(messages.get("administrators-always-can"));
				} else {
					dr.warn(messages.format("user-permission-granted", user.getDisplayName()));
				}
			}
		} else {
			dr.error(messages.get("user-not-allowed"));
		}

		if (request.isXHR()) {
			return dr;
		} else {
			return ReviewDocRequest.class;
		}
	}

	@CommitAfter
	Object onRemovePermission(User user) {
		RenderDecorator dr = new RenderDecorator(permissionAssignerZone.getBody());
		if (userManager.isAdmin()) {
			docRequestManager.removePermission(user, SafeCast.cast(siteLoader.getThisSite(),Supporter.class) );
			dr.success(messages.format("user-permission-removed", user.getDisplayName()));
		} else {
			dr.error(messages.get("user-not-allowed"));
		}

		if (request.isXHR()) {
			return dr;
		} else {
			return ReviewDocRequest.class;
		}
	}

	public String getPermissionAssignerClientId() {
		return PERMISSION_ASSIGNER_ZONE_CLIENT_ID;
	}
}
