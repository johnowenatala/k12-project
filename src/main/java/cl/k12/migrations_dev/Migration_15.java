/**
 * $Id: Migration_15.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;



/**
 * @author raul
 * Hace no obligatorio el campo owner (FK a Resource) de un RealFile
 */
public class Migration_15 extends AbstractK12Migration {

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		alterColumn(column("owner_id", BIGINT), "RealFile");
	}

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		executeStatement("DELETE FROM RealFile WHERE owner_id IS NULL;");
		alterColumn(column("owner_id", BIGINT, notnull()), "RealFile");
	}
	
}
