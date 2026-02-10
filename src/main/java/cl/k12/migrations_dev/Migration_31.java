/**
 * $Id: Migration_31.java 2812 2011-03-02 20:51:52Z john $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.TransactionalK12Migration;

/**
 * @author john
 * Creacion de la tabla para MultiUserCreationRegistry
 */
public class Migration_31 extends TransactionalK12Migration {

	static final String TABLE_MULTI_USER_CREATION_REGISTRY = "MultiUserCreationRegistry";
	static final String TABLE_SITE = "Site";
	static final String TABLE_USER = "User";
	
	static final String ID = "id";
	static final String SITE_ID = "site_id";
	static final String USER_ID = "user_id";
	
	/*
	 * (non-Javadoc)
	 * 
	 * @see cl.k12.migrations.TransactionalK12Migration#realUp()
	 */
	@Override
	public void realUp() throws Exception {
		createTable(table(TABLE_MULTI_USER_CREATION_REGISTRY,
					column(ID, BIGINT, notnull(), primarykey(), autoincrement()),
					column("fileId", BIGINT, notnull()),
					column(SITE_ID, INTEGER, notnull()),
					column(USER_ID, INTEGER, notnull()),
					column("createdAt", TIMESTAMP, notnull()),
					column("successfullyCreatedCount", INTEGER, notnull()),
					column("alreadyExistsCount", INTEGER, notnull()),
					column("failedCount", INTEGER, notnull())
				), 
				DEFAULT_TABLE_OPTIONS);
		fk(TABLE_MULTI_USER_CREATION_REGISTRY,SITE_ID,TABLE_SITE,ID);
		fk(TABLE_MULTI_USER_CREATION_REGISTRY,USER_ID,TABLE_USER,ID);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		dropTable(TABLE_MULTI_USER_CREATION_REGISTRY);
	}
}
