package cl.k12.migrations_dev;

import cl.k12.migrations.TransactionalK12Migration;

import static cl.k12.migrations_dev.Migration_38.*;

/**
 * 
 * @author john
 *
 */
public class Migration_41 extends TransactionalK12Migration {

	private static final String COLUMN_STATE = "state";
	
	@Override
	public void realUp() throws Exception {
		addColumn(column(COLUMN_STATE, INTEGER, notnull()), TABLE_COMMENTS_CONTAINER);
		
		executeStatement("UPDATE " + TABLE_COMMENTS_CONTAINER + " SET " + COLUMN_STATE + " = IF("+COLUMN_SHOW_COMMENTS+",IF("+COLUMN_ACTIVE+",IF("+COLUMN_ALLOW_ANONYMOUS+",3,2),1),0)");
		dropColumn(COLUMN_ACTIVE, TABLE_COMMENTS_CONTAINER);
		dropColumn(COLUMN_SHOW_COMMENTS, TABLE_COMMENTS_CONTAINER);
		dropColumn(COLUMN_ALLOW_ANONYMOUS, TABLE_COMMENTS_CONTAINER);
	}

	@Override
	public void realDown() throws Exception {
		addColumn(column(COLUMN_ACTIVE,BIT,notnull()), TABLE_COMMENTS_CONTAINER);
		addColumn(column(COLUMN_SHOW_COMMENTS,BIT,notnull()), TABLE_COMMENTS_CONTAINER);
		addColumn(column(COLUMN_ALLOW_ANONYMOUS,BIT,notnull()), TABLE_COMMENTS_CONTAINER);
		
		executeStatement("UPDATE " + TABLE_COMMENTS_CONTAINER + " SET " + 
				COLUMN_ACTIVE + " = IF("+COLUMN_STATE+">=2,b'1',b'0'), " +
				COLUMN_SHOW_COMMENTS + " = IF("+COLUMN_STATE+">=1,b'1',b'0'), " +
				COLUMN_ALLOW_ANONYMOUS + " = IF("+COLUMN_STATE+">=3,b'1',b'0') " +
						"");
		
		dropColumn(COLUMN_STATE,TABLE_COMMENTS_CONTAINER);
		
	}

}
