package cl.k12.migrations;

import cl.k12.migrations.AbstractK12Migration;

/**
 * Crea la tabla de Usuarios Anónimos, y mueve los datos de usuarios anónimos
 * que actualmente están asociados a un Delivery Data a la nueva tabla.
 */
public class Migration_7 extends AbstractK12Migration {


	private static final String TABLE_DELIVERY_DATA = "DeliveryData";
	private static final String TABLE_ANONYMOUS_USER = "AnonymousUser";
	private static final String COLUMN_ID = "id";
	private static final String COLUMN_ANONYMOUS_EMAIL = "anonymousEmail";
	private static final String COLUMN_ANONYMOUS_NAME = "anonymousName";
	public static final String COLUMN_ANONYMOUS_USER_ID = "anonymousUser_id";
	private static final String COLUMN_DELIVERY_DATA_ID = "deliveryData_id";
	private static final String COLUMN_NAME = "name";
	private static final String COLUMN_EMAIL_ADDRESS = "emailAddress";
	private static final String FK_ANONYMOUS_USER_DELIVERY_DATA = "FK:AnonymousUser-DeliveryData";

	@Override
	public void up() {
		createTable(table(TABLE_ANONYMOUS_USER,
				column(COLUMN_ID, BIGINT, length(20), primarykey(), notnull(), autoincrement()),
				column(COLUMN_EMAIL_ADDRESS, VARCHAR, length(256)),
				column(COLUMN_NAME, VARCHAR, length(256)),
				column(COLUMN_DELIVERY_DATA_ID, INTEGER, length(11))
				), DEFAULT_TABLE_OPTIONS);
		
		addColumn(column(COLUMN_ANONYMOUS_USER_ID, BIGINT, length(20)), TABLE_DELIVERY_DATA, "user_id");
		
		StringBuilder statementBuilder = new StringBuilder();
		statementBuilder.append("INSERT INTO ");
		statementBuilder.append(TABLE_ANONYMOUS_USER);
		statementBuilder.append("(");
		statementBuilder.append(COLUMN_DELIVERY_DATA_ID);
		statementBuilder.append(", `");
		statementBuilder.append(COLUMN_NAME);
		statementBuilder.append("`, `");
		statementBuilder.append(COLUMN_EMAIL_ADDRESS);
		statementBuilder.append("`) ");
		statementBuilder.append("( SELECT ");
		statementBuilder.append(COLUMN_ID);
		statementBuilder.append(", ");
		statementBuilder.append(COLUMN_ANONYMOUS_NAME);
		statementBuilder.append(", ");
		statementBuilder.append(COLUMN_ANONYMOUS_EMAIL);
		statementBuilder.append(" FROM ");
		statementBuilder.append(TABLE_DELIVERY_DATA);
		statementBuilder.append(" WHERE ");
		statementBuilder.append(COLUMN_ANONYMOUS_NAME);
		statementBuilder.append(" IS NOT NULL AND ");
		statementBuilder.append(COLUMN_ANONYMOUS_EMAIL);
		statementBuilder.append(" IS NOT NULL); ");
		
		executeStatement(statementBuilder.toString());
		
		statementBuilder = new StringBuilder();
		statementBuilder.append("UPDATE `");
		statementBuilder.append(TABLE_DELIVERY_DATA);
		statementBuilder.append("` dd, `");
		statementBuilder.append(TABLE_ANONYMOUS_USER);
		statementBuilder.append("` au SET dd.");
		statementBuilder.append(COLUMN_ANONYMOUS_USER_ID);
		statementBuilder.append(" = au.");
		statementBuilder.append(COLUMN_ID);
		statementBuilder.append(" WHERE dd.");
		statementBuilder.append(COLUMN_ID);
		statementBuilder.append(" = au.");
		statementBuilder.append(COLUMN_DELIVERY_DATA_ID);
		statementBuilder.append(";");
		
		executeStatement(statementBuilder.toString());
		
		addForeignKey(foreignKey(FK_ANONYMOUS_USER_DELIVERY_DATA,
				TABLE_ANONYMOUS_USER, COLUMN_ID,
				TABLE_DELIVERY_DATA, COLUMN_ANONYMOUS_USER_ID));
		dropColumn(COLUMN_ANONYMOUS_NAME, TABLE_DELIVERY_DATA);
		dropColumn(COLUMN_ANONYMOUS_EMAIL, TABLE_DELIVERY_DATA);
		dropColumn(COLUMN_DELIVERY_DATA_ID, TABLE_ANONYMOUS_USER);

	}
	
	@Override
	public void down() {
		downNotSupported();
	}

}
