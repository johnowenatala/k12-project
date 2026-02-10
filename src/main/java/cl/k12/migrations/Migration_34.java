/**
 * $Id: Migration_34.java 3037 2011-05-11 12:53:48Z john $
 */
package cl.k12.migrations;

import static cl.k12.migrations.Migration_23.TABLE_CONTENT;
import static cl.k12.migrations.Migration_23.UNIT_ID;
import static cl.k12.migrations.Migration_24.TABLE_RESULT;

/**
 * @author john
 * Quita la unidad como requisito de un contenido.
 * Además, se agrega la columna para marcar un resultado como "malo (tarde, prueba cerrada, etc)"
 */
public class Migration_34 extends TransactionalK12Migration {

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
