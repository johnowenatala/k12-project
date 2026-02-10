package cl.k12.core.pages;

import java.util.Date;

import org.apache.commons.lang.ArrayUtils;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.PageRenderLinkSource;

import cl.k12.commons.mail.MailAccount;
import cl.k12.commons.mail.SimpleMessage;
import cl.k12.commons.mail.services.EmailService;
import cl.k12.core.model.LoginFailure;
import cl.k12.core.model.entities.PasswordRequest;
import cl.k12.core.model.entities.User;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.FeedbackMessagesSupport;
import cl.k12.core.services.LoginManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;

public class Login {
	
	@Persist(PersistenceConstants.FLASH)
	@Property
	private String username;
	
	@Property
	private String password;
	
	@Property
	private String email;
	
	@Inject
	private Block loginBlock;
	
	@Inject
	private Block requestNewPasswordBlock;
	@Inject
	private Block newPasswordSend;
	
	@Inject
	private Messages messages;
	
	@Inject
	private LoginManager loginManager;
	
	@Inject
	private UserManager userManager;
	@Inject
	private SiteLoader siteLoader;
	@Inject
	private HibernateSessionManager hsm;
	@Inject
	private EmailService emailService;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@Environmental
	private FeedbackMessagesSupport feedbackMessagesSupport;
	
	private LoginFailure failureCause;
	
	private Object[] context;
	
	
	
	
	void onActivate(String msgCode, Object... context) {
		this.failureCause = LoginFailure.decode(msgCode);
		this.context = context;
		if (this.context.length > 0) {
			this.context[0] = "";
		}
	}
	
	void onActivate() {
		if (context == null || context.length < 1) {
			context = new Object[]{""};
		}
//		if (userManager.getCurrentUser() != User.ANONYMOUS) {
//			extractContext();
//			if (pageName != null) {
//				return pageRenderLinkSource.createPageRenderLinkWithContext(pageName, pageContext);
//			}
//			return ViewCore.class;
//		}
//		return EventReturnConstants.CONTINUE;
	}

	Object[] onPassivate() {
		return context;
	}
	
	Object onActionFromForgetPasswordLink() {
		return requestNewPasswordBlock;
	}
	Object onActionFromBackFromForgetPasswordLink() {
		return loginBlock;
	}
	Object onActionFromBackFromForgetPasswordLink2() {
		return loginBlock;
	}
	
	void afterRender() {
		if (failureCause != null) {
			feedbackMessagesSupport.error(errorMessage(failureCause));
		}
	}
	
	public boolean getNeedsCaptcha() {
		return loginManager.getRemainingTries() < 1;
	}
	
	public String getWhyCaptchaErrorMessage() {
		return errorMessage(LoginFailure.CAPTCHA_REQUIRED);
	}
	
	private String errorMessage(LoginFailure failureCause) {
		return messages.format(failureCause.name(),username);
	}
	
	Object onSuccessFromLoginForm() {
		LoginFailure lf = loginManager.login(username, password);
		if (lf != null) {
			context[0] = lf.encode();
			return true;
		}
		if (context.length > 1) {
			String pageName = context[1].toString();
			Object[] pageContext = ArrayUtils.subarray(context, 2, context.length);
			return pageRenderLinkSource.createPageRenderLinkWithContext(pageName, pageContext);
		}
		return ViewCore.class;
	}
	
	Object onSuccessFromRequestNewPassword() {
		//Busquemos un usuario con el mail dado
		User user = null;
		RenderDecorator failResponse = new RenderDecorator(requestNewPasswordBlock);
		try {
			user = userManager.findByEmail(email);
			if (user == null) {
				return failResponse.error(messages.get("requestNewPassword-user-not-found"));
			}
			//limpiamos intentos previos y expirados
			long now = System.currentTimeMillis();
			hsm.getSession().createQuery("DELETE FROM PasswordRequest pr WHERE pr.user = :user OR pr.expirationTime <= :now")
				.setEntity("user", user)
				.setTimestamp("now", new Date(now))
				.executeUpdate();
			hsm.commit();
			//Luego creamos un passwordRequest y guardamos
			PasswordRequest req = new PasswordRequest(user, siteLoader.getThisSite());
			hsm.getSession().save(req);
			hsm.commit();
			//falta enviar el correo!
			String link = pageRenderLinkSource.createPageRenderLinkWithContext(RequestNewPassword.class, req.getKey()).toAbsoluteURI();
			
			SimpleMessage sm = SimpleMessage.build(email, "k12 - Recuperacion de contrasenia", "Para crear una nueva contrasenia haz clic en "+link+" --k12");
			sm.setReplyTo("no-reply@k12.cl");
			
			emailService.sendMail(
					sm
					, MailAccount.PLATAFORMA);
			
			//Retornamos un mensaje de exito
			return new RenderDecorator(newPasswordSend).success(messages.get("requestNewPassword-success"),(short)10);
		} catch (Exception e) {
			return failResponse.error(messages.get("requestNewPassword-internal-error"));
		}
	}
	
	/// OLD
	
//	@Inject
//	private UserManager userManager;
//
//	@Inject 
//	private AccessControlManager accessControlManager;
//	
//	@Inject
//	private SiteLoader siteLoader;
//	
//	private String pageName = null;
//	private Object[] pageContext = null;
//	
//
//	private static final int maxLoginTries = 5;
//	
//	@Persist
//	private Integer remainingLoginTries;
	
	
	
	
	
	
	
//	public void setContext(String pageName, String context) {
//		this.context = ArrayUtils.addAll(new Object[]{pageName},context==null?null:context.split("/"));
//	}
//	
//	public void extractContext() {
//		if (context != null && context.length > 0) {
//			pageName = context[0].toString();
//			if (context.length > 1) {
//				pageContext = ArrayUtils.remove(context, 0);
//			} else {
//				pageContext = new Object[0];
//			}
//		}
//	}
//	
//	
//	
//	public Object doLogin(String username, String password) {
//		try {
//			//accessControlManager.check(CoreAction.TRY_LOGIN.toAction(), null, username);
//			if(remainingLoginTries == null) {
//				remainingLoginTries = maxLoginTries;
//			}
//			if (this.remainingLoginTries--<=0) {				
//				accessControlManager.check(CoreAction.BLOCK_LOGIN.toAction(), null, username);
////				errorMessage = messages.get("login-fail-block");
//			} else {
//				if (username != null && password != null) {
//					boolean login = false;
//					//manejo temporal del login
//					int atLocation = username.indexOf('@');
//					String loginUsername = username;
//					if (atLocation >= 0) {
//						loginUsername = username.substring(0, atLocation);
//						//primero probamos truncando
//						login = userManager.login(loginUsername, password); 
//						if (!login) {
//							//no funco, entonces probamos cambiando el @ por :
//							loginUsername = username.replace('@', ':');
//							login = userManager.login(loginUsername, password);
//						}
//					} else {
//						//no habia arroba
//						//primero probamos login asi no+
//						login = userManager.login(loginUsername, password); 
//						if (!login) {
//							//no funco, tal vez su username ahora es con : este sitio
//							loginUsername = loginUsername + ":" +  siteLoader.getThisSite().getHostnames()[0];
//							login = userManager.login(loginUsername, password); 
//						}
//					}
//					if (login) {
//						accessControlManager.check(CoreAction.LOGIN_SUCCESS.toAction(), null,loginUsername);
//						this.remainingLoginTries = maxLoginTries;
//						return true;
//					}
//				}
//				accessControlManager.check(CoreAction.LOGIN_FAIL.toAction(), null,username);
////				errorMessage = messages.get("login-fail");
//			}
//		} catch (InactiveUserException e) {
////			errorMessage = messages.format("login-fail-inactive",e.getInactiveUser().getUsername());			
//		} catch (DatabaseException e) {
////			errorMessage = messages.format("database-error",e.getLocalizedMessage());
//		} catch (ActionCheckFailureException e) {
////			errorMessage = e.getLocalizedMessage();
//		}
//		return this;
//	}
	
}
