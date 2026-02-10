/**
 * $Id: Migration_12.java 1936 2010-04-09 17:24:26Z reacuna $
 */
package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_9.TABLE_DOCREQUEST;
import static cl.k12.migrations_dev.Migration_9.COLUMN_REJECTION_MOTIVE;
import cl.k12.migrations.AbstractK12Migration;

/**
 * Cambia el nombre de una columan de DocRequest
 * 
 */
public class Migration_12 extends AbstractK12Migration {

	static final String COMMENT_TO_REQUESTER_COLUMN_NAME = "commentToUser";

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		renameColumn(COMMENT_TO_REQUESTER_COLUMN_NAME, COLUMN_REJECTION_MOTIVE, TABLE_DOCREQUEST);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		renameColumn(COLUMN_REJECTION_MOTIVE, COMMENT_TO_REQUESTER_COLUMN_NAME, TABLE_DOCREQUEST);

	}

}
