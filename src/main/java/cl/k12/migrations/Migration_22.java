/**
 * $Id: Migration_22.java 2696 2011-01-11 18:52:52Z john $
 * Based on Migration_22.java 2509 2010-11-25 20:40:11Z john
 */
package cl.k12.migrations;

import cl.k12.migrations.AbstractK12Migration;

/**
 * @author john
 * Crea tablas Grade y Subject
 */
public class Migration_22 extends AbstractK12Migration {

	private static final String TABLE_GRADE = "Grade";
	private static final String TABLE_SUBJECT = "Subject";
	private static final String TABLE_GRADE_SUBJECT = "Grade_Subject";
	
	private static final String ID = "id";
	private static final String NAME = "name";
	private static final String GRADES_ID = "grades_id";
	private static final String SUBJECTS_ID = "subjects_id";

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		createTable(table(TABLE_GRADE,
				column(ID, INTEGER, length(11), notnull(), primarykey(), autoincrement()),
				column(NAME, VARCHAR, length(255), notnull())
				), DEFAULT_TABLE_OPTIONS);
		createTable(table(TABLE_SUBJECT,
				column(ID, INTEGER, length(11), notnull(), primarykey(), autoincrement()),
				column(NAME, VARCHAR, length(255), notnull())
		), DEFAULT_TABLE_OPTIONS);
		createTable(table(TABLE_GRADE_SUBJECT,
				column(GRADES_ID, INTEGER, length(11), notnull(),primarykey()),
				column(SUBJECTS_ID, INTEGER, length(11), notnull(),primarykey())
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PREFIX+TABLE_GRADE_SUBJECT+"-"+TABLE_GRADE, TABLE_GRADE, ID, TABLE_GRADE_SUBJECT, GRADES_ID));
		addForeignKey(foreignKey(FK_PREFIX+TABLE_GRADE_SUBJECT+"-"+TABLE_SUBJECT, TABLE_SUBJECT, ID, TABLE_GRADE_SUBJECT, SUBJECTS_ID ));
	}
	
	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		dropForeignKey(FK_PREFIX+TABLE_GRADE_SUBJECT+"-"+TABLE_GRADE, TABLE_GRADE_SUBJECT);
		dropForeignKey(FK_PREFIX+TABLE_GRADE_SUBJECT+"-"+TABLE_SUBJECT, TABLE_GRADE_SUBJECT);
		dropTable(TABLE_GRADE_SUBJECT);
		dropTable(TABLE_GRADE);
		dropTable(TABLE_SUBJECT);
	}

}
