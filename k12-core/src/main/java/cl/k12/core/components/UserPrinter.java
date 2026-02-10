package cl.k12.core.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.model.entities.User;
import cl.k12.core.services.UserManager;

public class UserPrinter {
	
	@Parameter(allowNull=true,defaultPrefix=BindingConstants.PROP,required=true,principal=true)
	private User user;
	
	@Property(write=false)
	private User localUser;
	
	@SuppressWarnings("unused")
	@Parameter(value="true")
	@Property(write=false)
	private boolean inline;
	
	@Parameter(value="true")
	private boolean linkable;
	
	@Inject
	private UserManager manager;
	
	void setupRender() {
		localUser = user;
		if(user == null) {
			localUser = User.ANONYMOUS;
		}
	}
	
	public boolean isNotAdminOrUserAnonymous() {
		try {
			return !manager.isAdmin() || localUser == User.ANONYMOUS;
		} catch (Exception e) {
			return true;
		}
	}
	
	public boolean isNotLinkable() {
		return !(linkable) || isNotAdminOrUserAnonymous();		
	}
	
	public String getMoreInfo() {
		StringBuilder moreInfo = new StringBuilder();
		moreInfo.append(localUser.getUsername());
		moreInfo.append("<br />");
		moreInfo.append(localUser.getCompleteName());
//		if(manager.getSite(user) != null && siteLoader.getThisSite().getId() != manager.getSite(user).getId()) {
//			moreInfo.append("<br />");
//			moreInfo.append(manager.getSite(user).getName());
//		}
		return moreInfo.toString();
	}
}
