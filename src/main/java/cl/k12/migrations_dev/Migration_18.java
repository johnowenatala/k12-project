/**
 * $Id: Migration_18.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_8.COLUMN_CORRECT_ANSWER_ID;
import static cl.k12.migrations_dev.Migration_8.COLUMN_QUESTION_ID;
import static cl.k12.migrations_dev.Migration_8.COLUMN_SORT_ORDER;
import static cl.k12.migrations_dev.Migration_8.TABLE_ANSWER_CHOICE;
import static cl.k12.migrations_dev.Migration_8.TABLE_MULTIPLE_CHOICE_QUESTION;
import cl.k12.migrations.AbstractK12Migration;

/**
 * Algunos cambios en la relación entre la pregunta de alternativas y sus alternativas
 */
public class Migration_18 extends AbstractK12Migration {

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		alterColumn(column(COLUMN_CORRECT_ANSWER_ID, BIGINT, notnull()), TABLE_MULTIPLE_CHOICE_QUESTION);
		dropColumn(COLUMN_SORT_ORDER, TABLE_ANSWER_CHOICE);
		alterColumn(column(COLUMN_QUESTION_ID, BIGINT), TABLE_ANSWER_CHOICE);
	}

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		alterColumn(column(COLUMN_CORRECT_ANSWER_ID, BIGINT), TABLE_MULTIPLE_CHOICE_QUESTION);
		addColumn(column(COLUMN_SORT_ORDER, SMALLINT, notnull()), TABLE_ANSWER_CHOICE);
		alterColumn(column(COLUMN_QUESTION_ID, BIGINT), TABLE_ANSWER_CHOICE);
	}

}
