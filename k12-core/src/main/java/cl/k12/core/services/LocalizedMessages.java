package cl.k12.core.services;

import cl.k12.core.services.impl.Messages;

public interface LocalizedMessages {
	Messages forClass(Class<?> clazz);
}
