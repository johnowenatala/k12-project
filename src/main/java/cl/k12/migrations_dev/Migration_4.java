package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_3.COLUMN_USER_ROLE;
import static cl.k12.migrations_dev.Migration_3.TABLE_USER;
import cl.k12.migrations.AbstractK12Migration;

/**
 * @author john
 * Esta migration mueve la información de userRole a las tablas de profile
 */
public class Migration_4 extends AbstractK12Migration {

	private static final String TABLE_PROFILE = "Profile";

	@Override
	public void up() {
		
		//movemos la columna userRole a Profile
		addColumn(column(COLUMN_USER_ROLE,VARCHAR,length(255)), TABLE_PROFILE);
		
		String insertIntoProfileSQL = "INSERT INTO Profile(userSiteRelationship_id,userRole) " +
				"SELECT usr.id, u.userRole " +
				"FROM UserSiteRelationship usr " +
				"LEFT JOIN `User` u ON (u.id = usr.user_id) " +
				"WHERE u.userRole IS NOT NULL " +
				"AND u.userRole != 'OTRO' ";
		executeStatement(insertIntoProfileSQL);
		//ahora nos deshacemos de la columna userRole de usuario
		dropColumn(COLUMN_USER_ROLE,TABLE_USER);
		
		addColumn(column("master",BIT), "Teacher");
		
		//profesores
		String insertSQL = "INSERT INTO Teacher(id) " +
				"SELECT p.id " +
				"FROM Profile p " +
				"WHERE p.userRole = '"+UserRole.PROFESOR_DE_ASIGNATURA.name()+"'";
		executeStatement(insertSQL);
		insertSQL = "INSERT INTO Teacher(id,master) " +
				"SELECT p.id, 0b1 " +
				"FROM Profile p " +
				"WHERE p.userRole = '"+UserRole.PROFESOR_JEFE.name()+"'";
		executeStatement(insertSQL);
		//apoderados
		insertSQL = "INSERT INTO Parent(id) " +
		"SELECT p.id " +
		"FROM Profile p " +
		"WHERE p.userRole = '"+UserRole.APODERADO.name()+"'";
		executeStatement(insertSQL);
		//alumnos
		insertSQL = "INSERT INTO Student(id) " +
		"SELECT p.id " +
		"FROM Profile p " +
		"WHERE p.userRole = '"+UserRole.ALUMNO.name()+"'";
		executeStatement(insertSQL);
		//los demás
		for (UserRole role : UserRole.values()) {
			if (!role.hasType()) {
				continue;
			}
			insertSQL = "INSERT INTO GenericProfile(id,type) " +
			"SELECT p.id, "+role.toType().ordinal()+" " +
			"FROM Profile p " +
			"WHERE p.userRole = '"+role.name()+"'";
			executeStatement(insertSQL);
		}
		//ahora eliminamos la columna temporal
		dropColumn(COLUMN_USER_ROLE, TABLE_PROFILE);
	}
	
	@Override
	public void down() {
		downNotSupported();

	}

	/**
	 * Copia de cl.k12.core.model.UserRole, pero que entrega el
	 * GenericProfileType equivalente.
	 * @author john
	 *
	 */
	public enum UserRole {
		SOSTENEDOR(GenericProfileType.SUPPORTER),
		DIRECTOR(GenericProfileType.PRINCIPAL),
		SUB_DIRECTOR(GenericProfileType.ASSISTANT_PRINCIPAL),
		JEFE_DE_UTP(GenericProfileType.DIRECTOR_OF_STUDIES),
		INSPECTOR(GenericProfileType.INSPECTOR),
		PROFESOR_JEFE,
		PROFESOR_DE_ASIGNATURA,
		BIBLIOTECARIO(GenericProfileType.LIBRARIAN),
		ADMINISTRATIVO(GenericProfileType.CLERK),
		AUXILIAR_DE_ASEO(GenericProfileType.CLEANING_PERSONNEL),
		ALUMNO,
		APODERADO,
		OTRO;
		
		private GenericProfileType type;
		private UserRole() {
			this(null);
		}
		private UserRole(GenericProfileType type) {
			this.type = type;
		}
		
		/**
		 * @return the type
		 */
		public GenericProfileType toType() {
			return type;
		}
		public boolean hasType() {
			return type != null;
		}
	}
	
	/**
	 * copia de cl.k12.core.model.GenericProfileType
	 * @author john
	 *
	 */
	public enum GenericProfileType {

		SUPPORTER,// sostenedor
		PRINCIPAL, //director
		ASSISTANT_PRINCIPAL, //sub director
		DIRECTOR_OF_STUDIES, //jefe de utp
		INSPECTOR, //inspector
		LIBRARIAN, //bibliotecario
		CLERK, //administrativo
		CLEANING_PERSONNEL //auxiliar de aseo
		;
	}
}
