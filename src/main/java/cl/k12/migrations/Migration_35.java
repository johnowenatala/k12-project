/**
 * $Id: Migration_35.java 3037 2011-05-11 12:53:48Z john $
 */
package cl.k12.migrations;

//import static cl.k12.migrations_dev.Migration_23.NAME;
import static cl.k12.migrations.Migration_23.TABLE_CONTENT;
//import static cl.k12.migrations_dev.Migration_29.COLUMN_NAME_LENGTH;
import cl.k12.migrations.TransactionalK12Migration;
/**
 * @author john
 * agrega la columna de conteo de uso a la tabla content
 */
public class Migration_35 extends TransactionalK12Migration {

	public static final String COLUMN_USE_COUNTER = "useCounter";
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realUp()
	 */
	@Override
	public void realUp() throws Exception {
//		dropColumn(NAME, TABLE_CONTENT);
		addColumn(column(COLUMN_USE_COUNTER,INTEGER,notnull()), TABLE_CONTENT);
		addIndex(index(COLUMN_USE_COUNTER+"Index",TABLE_CONTENT,COLUMN_USE_COUNTER));
	}

	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		dropColumn(COLUMN_USE_COUNTER, TABLE_CONTENT);
//		addColumn(column(NAME,VARCHAR,length(COLUMN_NAME_LENGTH)), TABLE_CONTENT);

	}

}
