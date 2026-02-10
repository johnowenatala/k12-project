/**
 * $Id: Migration_35.java 2902 2011-04-05 20:25:53Z john $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.TransactionalK12Migration;

/**
 * @author john
 * Agrega el campo advanced en User 
 */
public class Migration_35 extends TransactionalK12Migration {
	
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
