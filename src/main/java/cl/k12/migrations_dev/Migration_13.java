/**
 * $Id: Migration_13.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;

import com.eroi.migrate.schema.CascadeRule;

/**
 * Crea la tabla de permisos para DocRequest, es decir, una manera de guardar quien puede atender solicitudes.
 * 
 */
public class Migration_13 extends AbstractK12Migration {

	private static final String COLUMN_SITE_ID = "site_id";
	private static final String COLUMN_USER_ID = "user_id";
	
	private static final String INDEX_UNIQUE_USER_PER_SITE = "OneForUserPerSiteIndex";

	private static final String FK_USER_DOC_REQUEST_PERMISSION = "FK:User-DocRequestPermission";
	private static final String FK_SITE_DOC_REQUEST_PERMISSION = "FK:Site-DocRequestPermission";

	private static final String TABLE_USER = "User";
	private static final String TABLE_SITE = "Site";
	private static final String TABLE_DOC_REQUEST_PERMISSION = "DocRequestPermission";

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		createTable(table(TABLE_DOC_REQUEST_PERMISSION,
				column("id", BIGINT, autoincrement(), primarykey()),
				column(COLUMN_USER_ID, INTEGER, length(11)),
				column(COLUMN_SITE_ID, INTEGER, length(11))
				),
				DEFAULT_TABLE_OPTIONS);
		
		addForeignKey(foreignKey(FK_USER_DOC_REQUEST_PERMISSION,
				TABLE_USER, "id",
				TABLE_DOC_REQUEST_PERMISSION, COLUMN_USER_ID,
				CascadeRule.CASCADE, CascadeRule.CASCADE));
		
		addForeignKey(foreignKey(FK_SITE_DOC_REQUEST_PERMISSION,
				TABLE_SITE, "id",
				TABLE_DOC_REQUEST_PERMISSION, COLUMN_SITE_ID,
				CascadeRule.CASCADE, CascadeRule.CASCADE));
		
		addIndex(uniqueIndex(INDEX_UNIQUE_USER_PER_SITE, TABLE_DOC_REQUEST_PERMISSION, COLUMN_USER_ID, COLUMN_SITE_ID));

	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		dropForeignKey(FK_SITE_DOC_REQUEST_PERMISSION, TABLE_DOC_REQUEST_PERMISSION);
		dropForeignKey(FK_USER_DOC_REQUEST_PERMISSION, TABLE_DOC_REQUEST_PERMISSION);
		dropIndex(INDEX_UNIQUE_USER_PER_SITE, TABLE_DOC_REQUEST_PERMISSION);
		dropTable(TABLE_DOC_REQUEST_PERMISSION);

	}

}
