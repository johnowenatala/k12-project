package cl.k12.migrations_dev;

import cl.k12.migrations.TransactionalK12Migration;


public class Migration_42 extends TransactionalK12Migration {

	static final String TABLE_PASSWORD_REQUEST = "PasswordRequest";
	static final String COLUMN_USER = "user_id";
	static final String COLUMN_SITE = "site_id";
	static final String COLUMN_KEY = "keyData";
	static final String COLUMN_EXPIRATION_TIME = "expirationTime";

	@Override
	public void realUp() throws Exception {
		createTable(table(TABLE_PASSWORD_REQUEST,
				column(ID,INTEGER,notnull(), primarykey(), autoincrement()),
				column(COLUMN_USER,INTEGER,notnull()),
				column(COLUMN_SITE,INTEGER,notnull()),
				column(COLUMN_KEY,VARCHAR,length(64),notnull()),
				column(COLUMN_EXPIRATION_TIME,TIMESTAMP,notnull())
				), 
				DEFAULT_TABLE_OPTIONS);
		addIndex(uniqueIndex("unique_user", TABLE_PASSWORD_REQUEST, COLUMN_USER));
		addIndex(uniqueIndex("unique_key", TABLE_PASSWORD_REQUEST, COLUMN_KEY));
		fk(TABLE_PASSWORD_REQUEST,COLUMN_USER,"User",ID);
		fk(TABLE_PASSWORD_REQUEST,COLUMN_SITE,"Site",ID);
	}

	@Override
	public void realDown() throws Exception {
		dropTable(TABLE_PASSWORD_REQUEST);
	}
}
