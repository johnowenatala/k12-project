/**
 * $Id: DBStoredEmailServiceImpl.java 3227 2011-10-26 17:02:59Z john $
 */
package cl.k12.core.services.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.mail.MessagingException;

import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.hibernate.HibernateSessionSource;
import org.apache.tapestry5.internal.hibernate.HibernateSessionManagerImpl;
import org.apache.tapestry5.ioc.Resource;
import org.apache.tapestry5.ioc.services.RegistryShutdownHub;
import org.apache.tapestry5.ioc.services.RegistryShutdownListener;
import org.chenillekit.template.services.FreeMarker;
import org.chenillekit.template.services.TemplateService;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.commons.mail.InstantLocalMailServiceImpl;
import cl.k12.commons.mail.MailAccount;
import cl.k12.commons.mail.SimpleMessage;
import cl.k12.commons.mail.services.EmailService;
import cl.k12.core.model.EmailMessageState;
import cl.k12.core.model.entities.EmailMessage;
import cl.k12.core.services.TemplatedEmailService;
import cl.k12.core.util.K12Utils;

/**
 * @author john
 * 
 * Estrategia:
 * 1.- todos los que tengan mi nombre, "liberar" (nombre = null, tiempo_expiracion_lock = null)
 * 2.- selecciona k ids de correos que (no tengan nombre o NOW() > tiempo_expiracion_lock) y 
 *     estado != SENT y estado != PERMANENTE_FAILED
 * 3.- actualiza con mi nombre, tiempo_expiracion_lock y estado SENDING en los correos que (
 *     (no tengan nombre o NOW() > tiempo_expiracion_lock) y su id este en la lista obtenida en (2)
 * 4.- actualizar los correos segun el resultado
 * 5.- esperar t minutos
 */
public class DBStoredEmailServiceImpl implements TemplatedEmailService, RegistryShutdownListener {

	/**
	 * t = Cada cuanto tiempo checkea
	 */
	private static final int POLLING_MILLIES = 5 * (60 * 1000); //5 min = 300.000 mseg
	
	/**
	 * t + epsilon = Tiempo máximo que es valido el lock sobre un grupo de correos
	 */
	private static final int LOCK_TIMEOUT_SECONDS = (POLLING_MILLIES / 1000) + 60 ; // POLLING_MILLIES + 60 seg
	
	/**
	 * k = numero de correos que se tomaran por vez.
	 */
	private static final int QUEUE_SIZE = 10;
	
	/**
	 * Al leer un template, el tamanio inicial estimado del resultado
	 */
	private static final int ESTIMATED_OUTPUT_BYTES = 3000;
	
	private static final String QUERY_CLEAR = "UPDATE EmailMessage " +
			"SET serverLock = NULL, lockExpirationTime = NULL, updatedAt = :now " +
			"WHERE " +
			"state != :SENT AND state != :PERMANENT_FAILED AND " +
			"( serverLock = :thisServer OR lockExpirationTime < :now )";
	
	private static final String QUERY_PRESELECT = "SELECT id FROM EmailMessage " +
			"WHERE " +
			"state != :SENT AND state != :PERMANENT_FAILED AND " +
			" serverLock is null " +
			"ORDER BY priority DESC";
	private static final String QUERY_LOCK = "UPDATE EmailMessage " +
			"SET serverLock = :thisServer, lockExpirationTime = :expirationTime, state = :SENDING, updatedAt = :now " +
			"WHERE " +
			"id in (:preSelectedIds) AND " +
			"state != :SENT AND state != :PERMANENT_FAILED AND " +
			" serverLock is null ";
	
	private static final String QUERY_SELECT = "SELECT id FROM EmailMessage " +
			"WHERE " +
			"state != :SENT AND state != :PERMANENT_FAILED AND " +
			"serverLock = :thisServer ";
	
	private boolean running;
	
	private EmailService instantEmailService;
	private final TemplateService templateService;
	private final Logger log;
	/**
	 * Para obtener sessiones thread-independent
	 */
	private final HibernateSessionSource hss;
	/**
	 * Este hsm no debe usarse por el thread interno
	 */
	private HibernateSessionManager hsm;
	
	/**
	 * Este hsm es exclusivamente para el thread interno
	 */
	private HibernateSessionManager internalHsm;
	
	private final String name;
	/**
	 * Cada pollingMillies o cuando se llama wakeup
	 * llama al metodo trySend.
	 */
	private final Runnable worker;
	
	/**
	 * 
	 */
	public DBStoredEmailServiceImpl(RegistryShutdownHub registryShutdownHub,
			@FreeMarker TemplateService templateService,
			Logger log,
			HibernateSessionSource sessionSource,
			HibernateSessionManager sessionManager
			) {
		instantEmailService = new InstantLocalMailServiceImpl();
		// para propositos de debug
		// notReally();
		this.templateService = templateService;
		this.log = log;
		this.hss = sessionSource;
		this.hsm = sessionManager;
		running = true;
		name = K12Utils.getInstanceName();
		worker = new Runnable() {
			@Override
			public void run() {
				while(running) {
					HibernateSessionManagerImpl hsmImpl = new HibernateSessionManagerImpl(hss); 
					internalHsm = hsmImpl;
					trySend();
					hsmImpl.threadDidCleanup();
					try {
						synchronized (this) {
							wait(POLLING_MILLIES);
						}
					} catch (InterruptedException e) {
					}
				}
			}
		};
		Thread workerThread = new Thread(worker,"Database backed EmailService");
		workerThread.start();
		registryShutdownHub.addRegistryShutdownListener(this);
	}
	
	/**
	 * Guarda el email en base de datos y commitea la transaccion. Si falla, abortará la transaccion completa.
	 * @see cl.k12.commons.mail.services.EmailService#sendMail(cl.k12.commons.mail.SimpleMessage, cl.k12.commons.mail.MailAccount)
	 */
	@Override
	public boolean sendMail(SimpleMessage message, MailAccount account) throws MessagingException {
		EmailMessage entity;
		try {
			entity = EmailMessage.build(message, account);
			hsm.getSession().save(entity);
			hsm.commit();
		} catch (RuntimeException e) {
			hsm.abort();
			throw e;
		} catch (Exception e) {
			hsm.abort();
			throw new MessagingException(e.getMessage(), e);
		}
		wakeup();
		return true;
	}
	
	
	private void wakeup() {
		synchronized (worker) {
			worker.notify();
		}
	}
	
	private synchronized void trySend() {
		long now = System.currentTimeMillis();
		Session session = internalHsm.getSession();
		// 1.- todos los que tengan mi nombre, "liberar" (nombre = null, tiempo_expiracion_lock = null)
		try {
			log.trace("Comenzando limpieza");
			int c = session.createQuery(QUERY_CLEAR).
					setParameter("SENT", EmailMessageState.SENT).
					setParameter("PERMANENT_FAILED", EmailMessageState.PERMANENT_FAILED).
					setString("thisServer", name).
					setTimestamp("now", new Date(now)).
					executeUpdate();
			internalHsm.commit();
			log.debug("Limpiado "+c);
		} catch (Exception e) {
			log.error("Fallo limpieza: ",e);
		}
		// ahora me voy a tomar algunos correos
		try {
			log.trace("Pre-seleccionando correos ");
			@SuppressWarnings("unchecked")
			List<Integer> preSelected = internalHsm.getSession().createQuery(QUERY_PRESELECT).
					setParameter("SENT", EmailMessageState.SENT).
					setParameter("PERMANENT_FAILED", EmailMessageState.PERMANENT_FAILED).
					setMaxResults(QUEUE_SIZE).
					list();
			log.debug("Preseleccionados: "+preSelected.size());

			if (preSelected.size() < 1) {
				//nada que procesar
				return;
			}
			
			log.trace("Tomando emails");
			int c = session.createQuery(QUERY_LOCK).
					setParameter("SENT", EmailMessageState.SENT).
					setParameter("PERMANENT_FAILED", EmailMessageState.PERMANENT_FAILED).
					setParameter("SENDING", EmailMessageState.SENDING).
					setString("thisServer", name).
					setTimestamp("expirationTime", new Date(now + 1000L*LOCK_TIMEOUT_SECONDS)).
					setTimestamp("now", new Date(now)).
					setParameterList("preSelectedIds", preSelected).
					executeUpdate();
			internalHsm.commit();
			log.debug("Tomados: "+c);
		} catch (Exception e) {
			log.error("Fallo la toma: ",e);
		}
		
		// tengo mis correos, a obtenerlos
		try {
			log.trace("Leyendo correos");
			@SuppressWarnings("unchecked")
			List<Integer> messages = session.createQuery(QUERY_SELECT).
					setParameter("SENT", EmailMessageState.SENT).
					setParameter("PERMANENT_FAILED", EmailMessageState.PERMANENT_FAILED).
					setString("thisServer", name).
					list();
			log.debug("Leidos: "+messages.size());
			if (messages.size() < 1) {
				//nada que procesar
				return;
			}
			EmailMessage emailMessage;
			for (Integer emailMessageId : messages) {
				emailMessage = (EmailMessage) session.load(EmailMessage.class, emailMessageId);
				log.trace("Leido: "+emailMessage.getId());
				//aqui recorremos enviando cada uno
				boolean sent = false;
				if (emailMessage.getLockExpirationTime().getTime() < System.currentTimeMillis()) {
					// que lastima, ya expiro. Lo omitimos.
					continue;
				}
				try {
					SimpleMessage message = emailMessage.toSimpleMessage();
					MailAccount account = emailMessage.getMailAccount();
					sent = instantEmailService.sendMail(message, account);
				} catch (Exception e) {
					log.debug("Exception en el envio!",e);
					sent = false;
				}
				if (sent) {
					emailMessage.setState(EmailMessageState.SENT);
				} else {
					// fallo el envio
					// veamos que prioridad tenia
					if (emailMessage.getPriority() == EmailMessage.PRIORITY_NONE) {
						// fallo un mensaje sin prioridad ... lo marcamos como fallo permanente
						emailMessage.setState(EmailMessageState.PERMANENT_FAILED);
					} else {
						// le bajamos la prioridad para la proxima vez...
						emailMessage.decreasePriority();
						// y lo marcamos como fallido
						emailMessage.setState(EmailMessageState.FAILED);
					}
				}
				// sea cual sea el resultado, ya lo intentamos. Liberaremos
				emailMessage.setServerLock(null);
				emailMessage.setLockExpirationTime(null);
				emailMessage.onUpdate();
				// y guardamos
				log.debug("Guardando "+emailMessage.getId()+": "+emailMessage.getState().name()+" "+emailMessage.getServerLock()+" "+emailMessage.getLockExpirationTime());
				internalHsm.commit();
			}
			log.debug("Enviados: "+messages.size());
		} catch (Exception e) {
			log.error("Fallo el procesamiento: ",e);
		}
		
	}
	
	/* (non-Javadoc)
	 * @see org.apache.tapestry5.ioc.services.RegistryShutdownListener#registryDidShutdown()
	 */
	@Override
	public void registryDidShutdown() {
		try {
			//indicamos que no corra mas el thread
			running = false;
			//y por si volvio a dormir, despertamos una ultima vez
			wakeup();
		} catch (Exception e) {
			log.error("Fallo el termino del envio de mail.", e);
		}
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.core.services.TemplatedEmailService#sendMailWithTemplate(cl.k12.commons.mail.SimpleMessage, cl.k12.commons.mail.MailAccount, org.apache.tapestry5.ioc.Resource, java.util.Map)
	 */
	@Override
	public boolean sendMailWithTemplate(SimpleMessage message, MailAccount account, Resource template, Map<String, Object> templateParams)
			throws MessagingException {
		ByteArrayOutputStream out = new ByteArrayOutputStream(ESTIMATED_OUTPUT_BYTES);
		try {
			templateService.mergeDataWithStream(template.openStream(), out, templateParams);
		} catch (IOException e1) {
			throw new RuntimeException(e1);
		}
		String htmlMessage;
		try {
			htmlMessage = out.toString("iso-8859-1"); //al parecer los templates se leen en iso-8859-1
			message.setHTMLContent(htmlMessage);
		} catch (UnsupportedEncodingException e) {
			throw new RuntimeException(e);
		} 
		
		
		return sendMail(message, account);
	}
	
	void notReally() {
		instantEmailService = new EmailService() {
			
			@Override
			public boolean sendMail(SimpleMessage simpleMessage, MailAccount account)
					throws MessagingException {
				if (Math.random() < 0.2) {
					return false;
				}
				log.info("Envio de email a \""+simpleMessage.getToAsString()+"\" via \""+account.name()+"\": \""+simpleMessage.getSubject()+"\"");
				
				return true;
			}
		};
	}
}
