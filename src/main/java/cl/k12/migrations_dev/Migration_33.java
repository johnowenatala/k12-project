/**
 * $Id: Migration_33.java 2875 2011-03-31 21:09:24Z john $
 */
package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_23.TABLE_CONTENT;
import static cl.k12.migrations_dev.Migration_23.UNIT_ID;
import static cl.k12.migrations_dev.Migration_24.TABLE_RESULT;
import cl.k12.migrations.TransactionalK12Migration;

/**
 * @author john
 * Quita la unidad como requisito de un contenido.
 * Además, se agrega la columna para marcar un resultado como "malo (tarde, prueba cerrada, etc)"
 */
public class Migration_33 extends TransactionalK12Migration {

	static final String COLUMN_QUIZ_CLOSED = "quizClosedAtSubmit"; 
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realUp()
	 */
	@Override
	public void realUp() throws Exception {
		alterColumn(column(UNIT_ID, INTEGER), TABLE_CONTENT);
		addColumn(column(COLUMN_QUIZ_CLOSED,BIT), TABLE_RESULT);
	}

	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		try {
			alterColumn(column(UNIT_ID, INTEGER,notnull()), TABLE_CONTENT);
		} catch (Exception e) {
			downNotSupported(e);
		}
		dropColumn(COLUMN_QUIZ_CLOSED, TABLE_RESULT);
	}

}
