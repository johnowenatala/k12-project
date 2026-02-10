/**
 * $Id: Migration_3.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;

import com.eroi.migrate.schema.CascadeRule;

/**
 * @author john
 */
public class Migration_3 extends AbstractK12Migration {

	public static final String TABLE_USER = "User";
	private static final String TABLE_SITE = "Site";
	private static final String TABLE_USR = "UserSiteRelationship";
	private static final String TABLE_PROFILE = "Profile";
	private static final String TABLE_TEACHER = "Teacher";
	private static final String TABLE_PARENT = "Parent";
	private static final String TABLE_STUDENT = "Student";
	private static final String TABLE_GENERIC_PROFILE = "GenericProfile";
	
	private static final String COLUMN_ID = "id";
	private static final String COLUMN_FK_USER = "user_id";
	private static final String COLUMN_FK_SITE = "site_id";
	private static final String COLUMN_FK_USR = "userSiteRelationship_id";
	public static final String COLUMN_USER_ROLE = "userRole";
	
	private static final String FK_USR_USER = "FK:UserSiteRelationship-User";
	private static final String FK_USR_SITE = "FK:UserSiteRelationship-Site";
	private static final String FK_PROFILE_USR = "FK:Profile-UserSiteRelationship";
	private static final String FK_TEACHER_PROFILE = "FK:Teacher-Profile";
	private static final String FK_PARENT_PROFILE = "FK:Parent-Profile";
	private static final String FK_STUDENT_PROFILE = "FK:Student-Profile";
	private static final String FK_GENERIC_PROFILE = "FK:GenericProfile-Profile";

	/*
	 * (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		createTable(table(TABLE_USR,
				column(COLUMN_ID, INTEGER, length(11),notnull(), primarykey(),autoincrement()),
				column(COLUMN_FK_USER,INTEGER,length(11),notnull()),
				column(COLUMN_FK_SITE,INTEGER,length(11),notnull()),
				column("type",INTEGER,length(11))
				),DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_USR_USER, TABLE_USER, COLUMN_ID, TABLE_USR, COLUMN_FK_USER));
		addForeignKey(foreignKey(FK_USR_SITE, TABLE_SITE, COLUMN_ID, TABLE_USR, COLUMN_FK_SITE));
		
		createTable(table(TABLE_PROFILE,
				column(COLUMN_ID, INTEGER, length(11),notnull(), primarykey(),autoincrement()),
				column(COLUMN_FK_USR,INTEGER,length(11),notnull())
				),DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PROFILE_USR, TABLE_USR, COLUMN_ID, TABLE_PROFILE, COLUMN_FK_USR,CascadeRule.CASCADE,CascadeRule.CASCADE));
		
		createTable(table(TABLE_TEACHER,
				column(COLUMN_ID,INTEGER,length(11),notnull(),primarykey())
			)
			,DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_TEACHER_PROFILE, TABLE_PROFILE, COLUMN_ID, TABLE_TEACHER, COLUMN_ID,CascadeRule.CASCADE,CascadeRule.CASCADE));
		
		createTable(table(TABLE_PARENT,
				column(COLUMN_ID,INTEGER,length(11),notnull(),primarykey())
		)
		,DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PARENT_PROFILE, TABLE_PROFILE, COLUMN_ID, TABLE_PARENT, COLUMN_ID,CascadeRule.CASCADE,CascadeRule.CASCADE));
		
		createTable(table(TABLE_STUDENT,
				column(COLUMN_ID,INTEGER,length(11),notnull(),primarykey())
		)
		,DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_STUDENT_PROFILE, TABLE_PROFILE, COLUMN_ID, TABLE_STUDENT, COLUMN_ID,CascadeRule.CASCADE,CascadeRule.CASCADE));
		
		createTable(table(TABLE_GENERIC_PROFILE,
				column(COLUMN_ID,INTEGER,length(11),notnull(),primarykey()),
				column("type",INTEGER,length(11),notnull())
		)
		,DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_GENERIC_PROFILE, TABLE_PROFILE, COLUMN_ID, TABLE_GENERIC_PROFILE, COLUMN_ID,CascadeRule.CASCADE,CascadeRule.CASCADE));

		/*
		 * Selecciona id,site_id,type de User. Hasta ahi ok, pero ¿que es type?
		 * R: si el id esta en la lista de admins, entonces 4 (admin)
		 * si no, si esta en la lista de moderadores, entonces 3 (moderador)
		 * si no, si esta en la lista de moderados, entonces 2 (moderado)
		 * si no, entonces simplemente pertenece al sitio (aceptado)
		 * 
		 * Ahora, la forma de saber si esta en la lista de $x es:
		 * Un select cross User,Group_User,Group, con los matches correspondientes, ademas validamos
		 * que user y group sean del mismo sitio, y de esta lista, elegimos aquellos grupos que son
		 * de sistema con nombre $x (administrador, ...)
		 */
		executeStatement(
		"INSERT INTO UserSiteRelationship(user_id,site_id,`type`) " +
		"SELECT id,site_id, " +
		"IF (id IN " +
		"(SELECT u.id FROM `User` u, `Group` g, Group_User gu WHERE u.site_id = g.site_id AND u.id = gu.users_id AND gu.groups_id = g.id AND g.system = TRUE AND g.name = 'Administradores') " +
		",4, " +
		"	IF(id IN " +
		"	(SELECT u.id FROM `User` u, `Group` g, Group_User gu WHERE u.site_id = g.site_id AND u.id = gu.users_id AND gu.groups_id = g.id AND g.system = TRUE AND g.name = 'Moderadores') " +
		"	,3, " +
		"		IF(id IN " +
		"		(SELECT u.id FROM `User` u, `Group` g, Group_User gu WHERE u.site_id = g.site_id AND u.id = gu.users_id AND gu.groups_id = g.id AND g.system = TRUE AND g.name = 'Moderados') " +
		"		,2,1 " +
		"		) " +
		"	) " +
		")AS `type` FROM `User`"
		);
		
		/*
		 * guardar la informacion de profile antes de eliminar la columna de role
		 * queda para el siguiente migration
		 */
	}

	/*
	 * (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
//	@Override
//	public void down() {
////		addColumn(column(COLUMN_USER_ROLE,VARCHAR,length(255)), TABLE_USER);
//		dropTable(TABLE_GENERIC_PROFILE);
//		dropTable(TABLE_STUDENT);
//		dropTable(TABLE_PARENT);
//		dropTable(TABLE_TEACHER);
//		dropTable(TABLE_PROFILE);
//		dropTable(TABLE_USR);
//	}
	
	@Override
	public void down() {
		downNotSupported();

	}

}
