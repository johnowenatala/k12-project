package cl.k12.core.model;

public enum GenericProfileType {
	/* @see cl.k12.core.services.UserManager#isDependantWorker(cl.k12.core.model.entities.User, cl.k12.core.model.entities.Site)
	 * XXX: En caso de modificar esto, actualizar también la lista de tipos de trabajadores que son dependientes.
	 */

	SUPPORTER,// sostenedor
	PRINCIPAL, //director
	ASSISTANT_PRINCIPAL, //sub director
	DIRECTOR_OF_STUDIES, //jefe de utp
	INSPECTOR, //inspector
	LIBRARIAN, //bibliotecario
	CLERK, //administrativo
	CLEANING_PERSONNEL //auxiliar de aseo
	;
/*
 * properties_es_cl
SUPPORTER=sostenedor
PRINCIPAL=director
ASSISTANT_PRINCIPAL=sub director
DIRECTOR_OF_STUDIES=jefe de utp
INSPECTOR=inspector
LIBRARIAN=bibliotecario
CLERK=administrativo
CLEANING_PERSONNEL=auxiliar de aseo
 */
}
