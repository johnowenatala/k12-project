package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;

import com.eroi.migrate.schema.CascadeRule;

/**
 * Crea la tabla de DocRequest y la de DocRequestType
 */
public class Migration_9 extends AbstractK12Migration {
	
	
	static final String COLUMN_NAME = "name";
	
	static final String TABLE_USER = "User";
	static final String TABLE_DOCREQUEST = "DocRequest";
	
	static final String FK_USER_DOCREQUEST_LASTCHANGE = "FK:User-DocRequest#LastChange";
	static final String FK_USER_DOCREQUEST_OWNER = "FK:User-DocRequest#Owner";
	
	static final String TABLE_DOCUMENTTYPE = "DocRequestType";
	static final String TABLE_SITE = "Site";
	
	static final String FK_SITE_DOCUMENTTYPE_SITE = "FK:Site-DocumentType#Site";
	static final String FK_SITE_DOCREQUEST_SITE = "FK:Site-DocRequest#Site";
	
	static final String COLUMN_REJECTION_MOTIVE = "rejectionMotive";
	
	@Override
	public void up() {
		createTable(table(TABLE_DOCREQUEST,
				column("id", BIGINT, autoincrement(), primarykey()),
				column("owner_id", INTEGER, length(11), notnull()),
				column("site_id", INTEGER, length(11), notnull()),
				column("documentName", VARCHAR, length(255)),
				column("documentComment", VARCHAR, length(1024)),
				column("requestDate", TIMESTAMP, notnull(false)),
				column("requestState", VARCHAR, length(255), notnull()),
				column(COLUMN_REJECTION_MOTIVE, VARCHAR, length(1024)),
				column("lastChangedBy_id", INTEGER, length(11)),
				column("lastChangeDate", TIMESTAMP, notnull(false))
				),DEFAULT_TABLE_OPTIONS);
		
		addForeignKey(foreignKey(FK_USER_DOCREQUEST_OWNER,
				TABLE_USER, "id",
				TABLE_DOCREQUEST, "owner_id",
				CascadeRule.CASCADE, CascadeRule.CASCADE
				));
		addForeignKey(foreignKey(FK_USER_DOCREQUEST_LASTCHANGE,
				TABLE_USER, "id",
				TABLE_DOCREQUEST, "lastChangedBy_id",
				CascadeRule.SET_NULL, CascadeRule.CASCADE
				));
		addForeignKey(foreignKey(FK_SITE_DOCREQUEST_SITE,
				TABLE_SITE, "id",
				TABLE_DOCREQUEST, "site_id",
				CascadeRule.CASCADE, CascadeRule.CASCADE
				));
		
		createTable(table(TABLE_DOCUMENTTYPE,
				column("id", BIGINT, autoincrement(), primarykey()),
				column("site_id", INTEGER, length(11), notnull()),
				column(COLUMN_NAME, VARCHAR, length(255))
				),DEFAULT_TABLE_OPTIONS);
		
		addForeignKey(foreignKey(FK_SITE_DOCUMENTTYPE_SITE,
				TABLE_SITE,"id",
				TABLE_DOCUMENTTYPE,"site_id",
				CascadeRule.CASCADE, CascadeRule.CASCADE
				));
	}

	@Override
	public void down() {
		dropForeignKey(FK_USER_DOCREQUEST_OWNER, TABLE_DOCREQUEST);
		dropForeignKey(FK_USER_DOCREQUEST_LASTCHANGE, TABLE_DOCREQUEST);
		dropForeignKey(FK_SITE_DOCREQUEST_SITE, TABLE_DOCREQUEST);
		dropTable(TABLE_DOCREQUEST);
		dropForeignKey(FK_SITE_DOCUMENTTYPE_SITE, TABLE_DOCUMENTTYPE);
		dropTable(TABLE_DOCUMENTTYPE);

	}
}
