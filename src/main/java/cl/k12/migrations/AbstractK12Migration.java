package cl.k12.migrations;


import com.eroi.migrate.AbstractMigration;
import com.eroi.migrate.schema.CascadeRule;
import com.eroi.migrate.schema.Column;

public abstract class AbstractK12Migration extends AbstractMigration {

	/**
	 * 
	 */
	protected static final String COLUMN_UPDATED_AT = "updatedAt";

	/**
	 * 
	 */
	protected static final String COLUMN_CREATED_AT = "createdAt";

	public static final String ID = "id";

	protected static final String FK_PREFIX = "FK:";
	protected static final String FK_SEP = "-";
	protected static final String DEFAULT_TABLE_OPTIONS = "ENGINE=InnoDB DEFAULT CHARSET=utf8";
	
	protected void downNotSupported(Exception cause) {
		throw new UnsupportedOperationException("Sorry, no down for this migration. Backups are SO useful, don't they?",cause);
	}
	protected void downNotSupported() {
		throw new UnsupportedOperationException("Sorry, no down for this migration. Backups are SO useful, don't they?");
	}
	
	/**
	 * Crea una foreign key en la tabla fromTable que hace que su columna fromColumn
	 * referencie a la tabla toTable en su columna toColumn.
	 * Permite especificar las reglas de ON DELETE y ON UPDATE
	 * @param fromTable
	 * @param fromColumn
	 * @param toTable
	 * @param toColumn
	 * @param deleteRule
	 * @param updateRule
	 */
	protected void fk(String fromTable, String fromColumn, String toTable, String toColumn, CascadeRule deleteRule, CascadeRule updateRule) {
		fk(fkName(fromTable,toTable), fromTable, fromColumn,toTable, toColumn,deleteRule,updateRule);
	}
	/**
	 * Crea una foreign key en la tabla fromTable que hace que su columna fromColumn
	 * referencie a la tabla toTable en su columna toColumn
	 * @param fromTable
	 * @param fromColumn
	 * @param toTable
	 * @param toColumn
	 */
	protected void fk(String fromTable, String fromColumn, String toTable, String toColumn) {
		fk(fromTable, fromColumn,toTable, toColumn,null,null);
	}
	/**
	 * Crea una foreign key llamada fkName en la tabla fromTable que hace que su 
	 * columna fromColumn referencie a la tabla toTable en su columna toColumn
	 * @param fkName
	 * @param fromTable
	 * @param fromColumn
	 * @param toTable
	 * @param toColumn
	 */
	protected void fk(String fkName, String fromTable, String fromColumn, String toTable, String toColumn, CascadeRule deleteRule, CascadeRule updateRule) {
		if (deleteRule == null) {
			deleteRule = CascadeRule.NONE;
		}
		if (updateRule == null) {
			updateRule = CascadeRule.NONE;
		}
		addForeignKey(foreignKey(fkName, toTable, toColumn, fromTable, fromColumn,deleteRule,updateRule));
	}
	
	/**
	 * entrega un nombre para la foreign key de la tabla fromTable que referencia a la tabla toTable
	 * @param fromTable
	 * @param toTable
	 * @return
	 */
	protected String fkName(String fromTable, String toTable) {
		String fromTableFKName = fromTable;
		String toTableFKName = toTable;
		if (FK_PREFIX.length() + fromTable.length() + FK_SEP.length() + toTable.length() > 64) {
			int maxLength = (64 - FK_PREFIX.length() - FK_SEP.length()) / 2;
			if (fromTable.length() > maxLength) {
				fromTable = fromTable.substring(0, maxLength);
			}
			if (toTable.length() > maxLength) {
				toTable = toTable.substring(0, maxLength);
			}
		}
		return FK_PREFIX+fromTableFKName+FK_SEP+toTableFKName;
	}
	
	protected Column timestampEntityCreatedAt() {
		return column(COLUMN_CREATED_AT,TIMESTAMP,notnull());
	}
	protected Column timestampEntityUpdatedAt() {
		return column(COLUMN_UPDATED_AT,TIMESTAMP);
	}
}
