/**
 * $Id: Migration_16.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;

import com.eroi.migrate.schema.CascadeRule;

/**
 * Agrega una lista de mensajes adjuntos a los mensajes.
 *
 */
public class Migration_16 extends AbstractK12Migration {

	static final String TABLE_MESSAGE = "Message";

	static final String COLUMN_FILE_ID = "file_id";
	static final String COLUMN_MESSAGE_ID = "message_id";
	static final String TABLE_MESSAGE_FILES = "MessageFiles";

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		createTable(table(TABLE_MESSAGE_FILES,
			column(COLUMN_MESSAGE_ID, BIGINT, length(20), notnull()),
			column(COLUMN_FILE_ID, BIGINT, length(20), notnull())
			), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey("FK:Message_MessageFiles",
			TABLE_MESSAGE, "id",
			TABLE_MESSAGE_FILES, COLUMN_MESSAGE_ID,
			CascadeRule.CASCADE, CascadeRule.CASCADE));
	}

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		dropTable(TABLE_MESSAGE_FILES);
	}
}
