package cl.k12.core.services.impl;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;

import org.apache.tapestry5.ioc.internal.util.LocalizedNameGenerator;
import org.apache.tapestry5.ioc.services.ThreadLocale;
import org.slf4j.Logger;

import cl.k12.core.services.LocalizedMessages;

public class LocalizedMessagesImpl implements LocalizedMessages {

	private ThreadLocale threadLocale;

	private Map<Class<?>, Map<Locale, Messages>> messagesCache;

	private Logger logger;

	public LocalizedMessagesImpl(ThreadLocale threadLocale, Logger logger) {
		this.threadLocale = threadLocale;
		this.logger = logger;
		messagesCache = new HashMap<Class<?>, Map<Locale, Messages>>();
	}

	public Messages forClass(Class<?> clazz) {
		Locale locale = threadLocale.getLocale();
		if (!messagesCache.containsKey(clazz)) {
			messagesCache.put(clazz, new HashMap<Locale, Messages>());
		}
		Map<Locale, Messages> localizedMessages = messagesCache.get(clazz);
		Messages messages = localizedMessages.get(locale);
		if (messages == null) {
			String baseFileName = clazz.getSimpleName() + ".properties";
			// ResourceBundle bundle = ResourceBundle.getBundle(className,
			// locale, clazz.getClassLoader());
			// new LocalizedNameGenerator(propertiesResource.getFile(), locale)
			List<String> candidatesFileNamesList = new ArrayList<String>();
			for (String fileName : new LocalizedNameGenerator(baseFileName, locale)) {
				candidatesFileNamesList.add(fileName);
			}
			Collections.reverse(candidatesFileNamesList);

			Properties props = new Properties();
			for (String propertyFileName : candidatesFileNamesList) {
				InputStream is = clazz.getResourceAsStream(propertyFileName);
				if (is != null) {
					try {
						props.load(new InputStreamReader(is, "UTF-8"));
					} catch (Exception e) {
						logger.debug("No se pudo leer el properties "
								+ propertyFileName
								+ ": "
								+ e.getLocalizedMessage());
					}
				}
			}

			messages = new Messages(props);
			localizedMessages.put(locale, messages);
		}
		return messages;
	}
}
