/**
 * $Id: Migration_40.java 3238 2011-10-28 18:52:47Z john $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.TransactionalK12Migration;

/**
 * @author john
 * Cambia columna published por nueva columna de estado "status"
 */
public class Migration_40 extends TransactionalK12Migration {

	private static final String COLUMN_PUBLISHED = "published";
	private static final String COLUMN_STATUS = "status";
	private static final String TABLE_NEWS_POST = "NewsPost";
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realUp()
	 */
	@Override
	public void realUp() throws Exception {
		addColumn(column(COLUMN_STATUS, INTEGER, notnull(), defaultValue(0)), TABLE_NEWS_POST, "publishedDate");
		executeStatement("UPDATE " + TABLE_NEWS_POST + " SET " + COLUMN_STATUS + " = IF("+COLUMN_PUBLISHED+",1,0)");
		dropColumn(COLUMN_PUBLISHED, TABLE_NEWS_POST);
	}

	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		addColumn(column(COLUMN_PUBLISHED, BIT, notnull()), TABLE_NEWS_POST, "modifiedDate");

		executeStatement("UPDATE " + TABLE_NEWS_POST + " SET " + COLUMN_PUBLISHED + " = IF("+COLUMN_STATUS+">0,b'1',b'0')");
		
		dropColumn(COLUMN_STATUS, TABLE_NEWS_POST);
	}

}
