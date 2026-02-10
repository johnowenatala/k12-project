/**
 * $Id: Migration_17.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_2.TABLE_SUPPORTER;

import cl.k12.migrations.AbstractK12Migration;

import com.eroi.migrate.schema.CascadeRule;

/**
 * Crea la tabla de activación de la capacidad de DocRequest para cada Supporter. 
 */
public class Migration_17 extends AbstractK12Migration {

	static final String FK_DOC_REQUEST_ACTIVATION_SUPPORTER = "FK:DocRequestActivation-Supporter";
	static final String TABLE_DOC_REQUEST_ACTIVATION = "DocRequestActivation";
	static final String COLUMN_SUPPORTER_ID = "supporter_id";

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		createTable(table(TABLE_DOC_REQUEST_ACTIVATION,
				column("id", INTEGER, length(11), notnull(), primarykey(), autoincrement()),
				column(COLUMN_SUPPORTER_ID, INTEGER, length(11), notnull())
				), DEFAULT_TABLE_OPTIONS);
		
		addForeignKey(foreignKey(FK_DOC_REQUEST_ACTIVATION_SUPPORTER,
				TABLE_SUPPORTER, "id",
				TABLE_DOC_REQUEST_ACTIVATION, COLUMN_SUPPORTER_ID,
				CascadeRule.CASCADE, CascadeRule.CASCADE));
		
	}

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		dropTable(TABLE_DOC_REQUEST_ACTIVATION);
	}

}
