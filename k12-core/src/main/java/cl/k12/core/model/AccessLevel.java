package cl.k12.core.model;

/**
 * Nivel de acceso de un usuario/grupo a un recurso.
 * Sólo es válido utilizar 3 valores: NONE, VIEW y VIEW_AND_EDIT
 * Adicionalmente hay 5 valores que pueden utilizar sólo las acciones.
 * NONE implica que no requiere o no se tiene ningun nivel de acceso
 * VIEW es un nivel de acceso explícito
 * VIEW_AND_EDIT es un nivel de acceso explícito
 * PUBLISH_ON_RESOURCE y PUBLISH requieren el nivel de acceso explícito anterior y que el usuario NO esté en el grupo de sistema Moderados
 * MODERATE_ON_RESOURCE y MODERATE requieren el nivel de acceso explícito anterior y que el usuario esté en el grupo de sistema Moderadores
 * PUBLISH_ON_RESOURCE y MODERATE_ON_RESOURCE requieren el nivel de acceso explícito VIEW
 * PUBLISH y MODERATE requieren el nivel de acceso explícito VIEW_AND_EDIT
 * FORBIDDEN siempre niega el nivel de acceso. (solo admins)
 * @author John Owen
 *
 */
public enum AccessLevel {
	NONE,  
	VIEW, 
	PUBLISH_ON_RESOURCE,  // este nivel de acceso es "privado" (solo válido para las acciones).
	MODERATE_ON_RESOURCE,  // este nivel de acceso es "privado" (solo válido para las acciones).
	VIEW_AND_EDIT, 
	PUBLISH,  // este nivel de acceso es "privado" (solo válido para las acciones).
	MODERATE,  // este nivel de acceso es "privado" (solo válido para las acciones).
	FORBIDDEN // este nivel de acceso es "privado" (solo válido para las acciones).
}
