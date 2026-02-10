/**
 * $Id: Migration_25.java 2696 2011-01-11 18:52:52Z john $
 * Based on Migration_25.java 2695 2011-01-11 18:44:48Z john
 */
package cl.k12.migrations;

import static cl.k12.migrations.Migration_24.TABLE_RESULT;
import cl.k12.migrations.TransactionalK12Migration;


/**
 * @author john
 * Modifica la tabla de resultados agregando las columnas de seed y completedAt
 */
public class Migration_25 extends TransactionalK12Migration {
	
	@Override
	public void realUp() throws Exception {
		addColumn(column("seed", BIGINT, notnull()), TABLE_RESULT, "createdAt");
		addColumn(column("completedAt", TIMESTAMP), TABLE_RESULT, "createdAt");
	}
	
	@Override
	public void realDown() throws Exception {
		dropColumn("seed", TABLE_RESULT);
		dropColumn("completedAt", TABLE_RESULT);
	}
	
}
