/**
 * $Id: MemoryPooledLocalEmailServiceImpl.java 3009 2011-05-02 21:10:32Z john $
 */
package cl.k12.core.services.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.LinkedBlockingDeque;

import javax.mail.MessagingException;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.ioc.Resource;
import org.apache.tapestry5.ioc.services.RegistryShutdownHub;
import org.apache.tapestry5.ioc.services.RegistryShutdownListener;
import org.chenillekit.template.services.FreeMarker;
import org.chenillekit.template.services.TemplateService;
import org.slf4j.Logger;

import cl.k12.commons.mail.InstantLocalMailServiceImpl;
import cl.k12.commons.mail.MailAccount;
import cl.k12.commons.mail.SimpleMessage;
import cl.k12.commons.mail.services.EmailService;
import cl.k12.core.services.TemplatedEmailService;

/**
 * @author john
 *
 */
public class MemoryPooledLocalEmailServiceImpl implements TemplatedEmailService, RegistryShutdownListener {

	/**
	 * Cada cuanto tiempo se despierta
	 */
	private static final int POLLING_MILLIES = 300000; //15 min = 900 seg; 10 min = 600seg; 5 min = 300seg
	/**
	 * Tamanio maximo de la cola de mails
	 */
	private static final int QUEUE_MAX_SIZE = 100;
	
	/**
	 * Al leer un template, el tamanio inicial estimado del resultado
	 */
	private static final int ESTIMATED_OUTPUT_BYTES = 3000;
	
	private boolean running;
	
	private Logger log;
	
	private EmailService instantEmailService;

	private TemplateService templateService;
	
	private class MessageAndAccount {
		SimpleMessage message;
		MailAccount account;
		int tries;
		public MessageAndAccount(SimpleMessage message, MailAccount account) {
			this.message = message;
			this.account = account;
			tries = 0;
		}
	}
	
	private Queue<MessageAndAccount> queue;
	
	/**
	 * Cada pollingMillies o cuando se llama wakeup
	 * llama al metodo trySend.
	 */
	private Runnable worker;
	
	/**
	 * 
	 */
	public MemoryPooledLocalEmailServiceImpl(RegistryShutdownHub registryShutdownHub,
			@FreeMarker TemplateService templateService,
			Logger log) {
		queue = new LinkedBlockingDeque<MessageAndAccount>();
		instantEmailService = new InstantLocalMailServiceImpl();
		this.templateService = templateService;
		this.log = log;
		running = true;
		worker = new Runnable() {
			@Override
			public void run() {
				while(running) {
					trySend();
					try {
						synchronized (this) {
							wait(POLLING_MILLIES);
						}
					} catch (InterruptedException e) {
					}
				}
			}
		};
		Thread workerThread = new Thread(worker,"Memory-Pooled Local EmailService");
		workerThread.start();
		registryShutdownHub.addRegistryShutdownListener(this);
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.commons.mail.services.EmailService#sendMail(cl.k12.commons.mail.SimpleMessage, cl.k12.commons.mail.MailAccount)
	 */
	@Override
	public boolean sendMail(SimpleMessage message, MailAccount account) throws MessagingException {
//		//Test & debug only!
//		if (message == null && account == null) {
//			System.out.println("regular send mail by "+toString());
//			System.setProperty("EmailServiceStatus", getStatus());
//			return true;
//		}
		if (queue.size() >= QUEUE_MAX_SIZE) {
			return false;
		}
		queue.add(new MessageAndAccount(message,account));
		wakeup();
		return true;
	}
	
	
	private void wakeup() {
		synchronized (worker) {
			worker.notify();
		}
	}
	
	private synchronized void trySend() {
		MessageAndAccount head = null;
		MessageAndAccount messageAndAccount;
		
		messageAndAccount = queue.poll();
		while (messageAndAccount != null && messageAndAccount != head) {
			//intentamos enviar.
			messageAndAccount.tries++;
			try {
				instantEmailService.sendMail(messageAndAccount.message, messageAndAccount.account);
			} catch (Exception e) {
				/*
				 * si algo fallo, lo dejaremos en la cola nuevamente
				 * Pero si es el primero que falla
				 * lo dejaremos como criterio de termino
				 */
				if (head == null) {
					head = messageAndAccount;
				}
				queue.add(messageAndAccount);
			}
			//finalmente, sacamos un nuevo mensaje
			messageAndAccount = queue.poll();
		}
		
	}
	
	/* (non-Javadoc)
	 * @see org.apache.tapestry5.ioc.services.RegistryShutdownListener#registryDidShutdown()
	 */
	@Override
	public void registryDidShutdown() {
		try {
			//lo despertamos para que pueda intentar una ultima vez
			wakeup();
			//indicamos que no corra mas el thread
			running = false;
			//y por si volvio a dormir, despertamos una ultima vez
			wakeup();
			//registramos los pendientes, para sufrir viendo lo que no se envio
			MessageAndAccount messageAndAccount;
			while (!queue.isEmpty()) {
				messageAndAccount = queue.poll();
				if (messageAndAccount == null) {
					//por que podriamos obtener un null? misterioso...
					break;
				}
				log.error("No se envio el e-mail via "+messageAndAccount.account+" tras "+messageAndAccount.tries+" intentos:"+messageAndAccount.message);
			}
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
	
	public String getStatus() {
		StringBuilder sb = new StringBuilder();
		for (MessageAndAccount ma : queue) {
			sb.append("(");
			sb.append(ma.tries);
			sb.append(") ");
			sb.append(ma.account);
			sb.append(": ");
			sb.append(ma.message);
			sb.append("\n");
		}
		return sb.toString();
	}
}
