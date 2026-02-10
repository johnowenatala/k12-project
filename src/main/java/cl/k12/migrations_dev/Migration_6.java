package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;

public class Migration_6 extends AbstractK12Migration {

	@Override
	public void up() {
		//Eliminare los grupos Administradores, Moderadores y Moderados... bueno, los que no se ocupen para permisos
		//Los sitios ya no contaran con estos grupos especiales.
		dropForeignKey("FK27536784E9E729", "Site");
		dropColumn("adminGroup_id", "Site");
		dropForeignKey("FK275367BE5C72DF", "Site");
		dropColumn("moderatorGroup_id", "Site");
		dropForeignKey("FK27536717BFF59B", "Site");
		dropColumn("moderatedGroup_id", "Site");
		
		
		//Primero, elimino permisos para administradores, sin piedad.
		executeStatement("DELETE " +
				"FROM GroupAccessLevel WHERE `group` IN ( " +
				"	SELECT id " +
				"	FROM `Group` " +
				"	WHERE system = TRUE " +
				"	AND `name` = 'Administradores' " +
				") ");
		//Ahora sacamos los usuarios de los grupos que eliminaremos
		executeStatement("DELETE " +
				"FROM Group_User WHERE groups_id IN ( " +
				"	SELECT id " +
				"	FROM `Group` " +
				"	WHERE system = TRUE " +
				"	AND `name` IN ('Administradores','Moderadores','Moderados') " +
				"	AND id NOT IN (SELECT DISTINCT `group` FROM GroupAccessLevel) " +
				") ");
		//Ahora si, borramos los grupos
		executeStatement("DELETE " +
				"FROM `Group` " +
				"WHERE system = TRUE " +
				"AND `name` IN ('Administradores','Moderadores','Moderados') " +
				"AND id NOT IN (SELECT DISTINCT `group` FROM GroupAccessLevel)");
		//finalmente, los grupos que quedaron, los hacemos grupos normales
		executeStatement("UPDATE `Group` " +
				"SET system = FALSE " +
				"WHERE system = TRUE " +
				"AND `name` IN ('Administradores','Moderadores','Moderados')");
		//finalmente, de nuevo, parchemos algunos grupos que se crearon mal
		executeStatement("UPDATE `Group` " +
				"SET joinPolicy = 2 " +
				"WHERE joinPolicy != 2 ");
	}
	
	@Override
	public void down() {
		downNotSupported();
	}

}
