/**
 * $Id: Migration_32.java 2970 2011-04-19 20:52:04Z john $
 */
package cl.k12.migrations_dev;

import java.sql.SQLException;

import cl.k12.migrations.TransactionalK12Migration;

import com.eroi.migrate.schema.CascadeRule;

/**
 * @author john
 * Crea nueva tabla RegistryLog y mueve las tuplas anteriores a 6 meses de Registry a esta tabla
 */
public class Migration_32 extends TransactionalK12Migration {
	
	public static final String TABLE_REGISTRY_LOG = "RegistryLog";
	public static final String TABLE_REGISTRY = "Registry";
	public static final String TABLE_EXTENSION_HEADER = "ExtensionHeader";
	public static final String TABLE_SITE = "Site";
	public static final String TABLE_RESOURCE = "Resource";
	public static final String TABLE_USER = "User";
	public static final String COL_ACTION_EXTENSION_REFERENCE = "actionExtensionReference_id";
	public static final String COL_RESOURCE_REFERENCE = "resourceReference_id";
	public static final String COL_SITE_ID = "site_id";
	public static final String COL_USER_ID = "user_id";
	
	private static final int SQL_LIMIT_ID = 1005838;
	
	private static final String SQL_BIG_MOVE = "INSERT INTO `Registry` " + 
											"            (`id`, " + 
											"             `actionExtension`, " + 
											"             `actionName`, " + 
											"             `actionRequiredAccessLevel`, " + 
											"             `datetime`, " + 
											"             `relatedObjects`, " + 
											"             `resource`, " + 
											"             `actionExtensionReference_id`, " + 
											"             `resourceReference_id`, " + 
											"             `site_id`, " + 
											"             `user_id`) " + 
											"(SELECT " + 
											"  `id`, " + 
											"  `actionExtension`, " + 
											"  `actionName`, " + 
											"  `actionRequiredAccessLevel`, " + 
											"  `datetime`, " + 
											"  `relatedObjects`, " + 
											"  `resource`, " + 
											"  `actionExtensionReference_id`, " + 
											"  `resourceReference_id`, " + 
											"  `site_id`, " + 
											"  `user_id` " + 
											"FROM `"+TABLE_REGISTRY_LOG+"` " + 
											"WHERE id >= "+SQL_LIMIT_ID+") ";
	private static final String SQL_BIG_BACK = "INSERT INTO `"+TABLE_REGISTRY_LOG+"` " + 
	"            (`id`, " + 
	"             `actionExtension`, " + 
	"             `actionName`, " + 
	"             `actionRequiredAccessLevel`, " + 
	"             `datetime`, " + 
	"             `relatedObjects`, " + 
	"             `resource`, " + 
	"             `actionExtensionReference_id`, " + 
	"             `resourceReference_id`, " + 
	"             `site_id`, " + 
	"             `user_id`) " + 
	"(SELECT " + 
	"  `id`, " + 
	"  `actionExtension`, " + 
	"  `actionName`, " + 
	"  `actionRequiredAccessLevel`, " + 
	"  `datetime`, " + 
	"  `relatedObjects`, " + 
	"  `resource`, " + 
	"  `actionExtensionReference_id`, " + 
	"  `resourceReference_id`, " + 
	"  `site_id`, " + 
	"  `user_id` " + 
	"FROM `Registry` ) ";
	
	private static final String SQL_BIG_DELETE = "DELETE FROM `"+TABLE_REGISTRY_LOG+"` WHERE id >= "+SQL_LIMIT_ID;
	
	@Override
	public void realUp() throws SQLException {
		//mv de la tabla con todos los datos
		renameTable(TABLE_REGISTRY, TABLE_REGISTRY_LOG);
		//y creamos de nuevo la tabla
		createTable(table(TABLE_REGISTRY,
				column("id",BIGINT,notnull(),primarykey(),autoincrement()),
				column("actionExtension",VARCHAR,length(255),notnull()),
				column("actionName",VARCHAR,length(255),notnull()),
				column("actionRequiredAccessLevel",VARCHAR,length(255),notnull()),
				column("datetime",TIMESTAMP,notnull()),
				column("relatedObjects",VARCHAR,length(255),notnull()),
				column("resource",VARCHAR,length(255),notnull()),
				column(COL_ACTION_EXTENSION_REFERENCE,INTEGER),
				column(COL_RESOURCE_REFERENCE,BIGINT),
				column(COL_SITE_ID,INTEGER,notnull()),
				column(COL_USER_ID,INTEGER)
				), 
				DEFAULT_TABLE_OPTIONS);
		fk(TABLE_REGISTRY,COL_ACTION_EXTENSION_REFERENCE,TABLE_EXTENSION_HEADER,ID,CascadeRule.SET_NULL,CascadeRule.CASCADE);
		fk(TABLE_REGISTRY,COL_RESOURCE_REFERENCE,TABLE_RESOURCE,ID,CascadeRule.SET_NULL,CascadeRule.CASCADE);
		fk(TABLE_REGISTRY,COL_SITE_ID,TABLE_SITE,ID,CascadeRule.CASCADE,CascadeRule.CASCADE);
		fk(TABLE_REGISTRY,COL_USER_ID,TABLE_USER,ID,CascadeRule.SET_NULL,CascadeRule.CASCADE);
		
		//ahora, a mover los datos que nos interesa mantener
		//primero, encontremos el "registro de corte"
		//copiamos de regreso desde el 1005838 inclusive (primero de octubre 2010)
		System.out.println("Tablas creadas, sacando datos");
		int count = executeStatement(SQL_BIG_MOVE);
		System.out.println("Copiadas "+count+" filas");
		//y sacamos estas tuplas desde el registro log
		count = executeStatement(SQL_BIG_DELETE);
		System.out.println("Eliminadas "+count+" filas");
		
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		executeStatement(SQL_BIG_BACK);
		dropTable(TABLE_REGISTRY);
		renameTable(TABLE_REGISTRY_LOG, TABLE_REGISTRY);
	}
	
}
