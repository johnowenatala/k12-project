/**
 * $Id: Migration_36.java 3037 2011-05-11 12:53:48Z john $
 */
package cl.k12.migrations;

import cl.k12.migrations.TransactionalK12Migration;

/**
 * @author john
 * Agrega el campo advanced en User 
 */
public class Migration_36 extends TransactionalK12Migration {
	
	static final String COLUMN_ADVANCED_USER = "advanced"; 
	static final String TABLE_USER = "User";

	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realUp()
	 */
	@Override
	public void realUp() throws Exception {
		addColumn(column(COLUMN_ADVANCED_USER,BIT), TABLE_USER,"modifiable");
	}

	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		dropColumn(COLUMN_ADVANCED_USER, TABLE_USER);
	}

}
