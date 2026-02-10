/**
 * $Id: Migration_29.java 2736 2011-01-20 13:42:02Z john $
 */
package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_23.NAME;
import static cl.k12.migrations_dev.Migration_23.TABLE_CONTENT;
import cl.k12.migrations.TransactionalK12Migration;


/**
 * @author john
 * Modifica la tabla de Question para agregar plainText y Answer para agregar qualification
 */
public class Migration_29 extends TransactionalK12Migration {

	public static final String DESCRIPTION = "description";
	public static final int COLUMN_NAME_LENGTH = 50;
	
	public void realUp() throws Exception {
		executeStatement("UPDATE Content SET `name` = SUBSTRING(`name`,0,"+COLUMN_NAME_LENGTH+")");
		alterColumn(column(NAME,VARCHAR,length(COLUMN_NAME_LENGTH)),TABLE_CONTENT);
		executeStatement("UPDATE Content SET `name` = null WHERE LENGTH( TRIM(`name`) ) = 0");
		executeStatement("UPDATE Content SET `description` = 'empty' WHERE description IS NULL");
		alterColumn(column(DESCRIPTION,VARCHAR,length(5000),notnull()),TABLE_CONTENT);
	}
	
	public void realDown() throws Exception {
		alterColumn(column(NAME, VARCHAR, length(255), notnull()), TABLE_CONTENT);
		alterColumn(column("description", VARCHAR,length(5000)), TABLE_CONTENT);
	}
	
}
