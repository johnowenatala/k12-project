/**
 * $Id: Migration_20.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;

/**
 * @author john
 *
 */
public class Migration_20 extends AbstractK12Migration {
	
	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		addColumn(column("phoneNumber", VARCHAR, length(20)), "User", "secondLastName");
		addColumn(column("cellNumber", VARCHAR, length(20)), "User", "phoneNumber");
	}

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		dropColumn("phoneNumber", "User");
		dropColumn("cellNumber", "User");

	}

}
