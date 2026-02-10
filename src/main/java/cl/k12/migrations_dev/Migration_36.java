/**
 * $Id: Migration_36.java 2929 2011-04-08 20:08:03Z john $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.TransactionalK12Migration;

/**
 * @author john
 * Agrega el campo status en Site
 *
 */
public class Migration_36 extends TransactionalK12Migration {

	static final String COLUMN_STATUS = "status"; 
	static final String TABLE_SITE = "Site";
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realUp()
	 */
	@Override
	public void realUp() throws Exception {
		addColumn(column(COLUMN_STATUS,VARCHAR,length(255)), TABLE_SITE,"name");
		executeStatement("UPDATE Site s, SiteHostname sh " +
				"SET s.`status` = 'CLOSED_BY_END_OF_CONTRACT', " +
				"sh.`hostname` = LEFT(sh.`hostname`,LENGTH(sh.`hostname`) -1) " +
				"WHERE s.`id` = sh.`Site_id` AND sh.`hostname` LIKE '%x'");
	}

	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		executeStatement("UPDATE Site s, SiteHostname sh " +
				"SET sh.`hostname` = CONCAT(sh.`hostname`,'x') " +
				"WHERE s.`id` = sh.`Site_id` AND s.`status` = 'CLOSED_BY_END_OF_CONTRACT'");
		dropColumn(COLUMN_STATUS, TABLE_SITE);
	}

}
