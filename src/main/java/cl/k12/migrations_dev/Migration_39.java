/**
 * $Id: Migration_39.java 3226 2011-10-25 20:54:33Z john $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.TransactionalK12Migration;

/**
 * @author john
 * Creacion de entidad que almacena emails enviados en la plataforma
 */
public class Migration_39 extends TransactionalK12Migration {

	/**
	 * @see EmailMessage#ADDRESS_LIST_MAX_LENGTH
	 */
	private static final int ADDRESS_LIST_MAX_LENGTH=1000;
	/**
	 * @see EmailMessage#SUBJECT_MAX_LENGTH
	 */
	private static final int SUBJECT_MAX_LENGTH=255;
	/**
	 * @see EmailMessage#CONTENT_MAX_LENGTH
	 */
	private static final int CONTENT_MAX_LENGTH=15000;
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realUp()
	 */
	@Override
	public void realUp() throws Exception {
		createTable(table(
					"EmailMessage",
					column("id",INTEGER,notnull(),autoincrement(),primarykey()),
					column("state",INTEGER),
					column("priority",SMALLINT,notnull()),
					column("serverLock",VARCHAR,length(255)),
					column("lockExpirationTime",TIMESTAMP),
					column("to",VARCHAR,length(ADDRESS_LIST_MAX_LENGTH),notnull()),
					column("cc",VARCHAR,length(ADDRESS_LIST_MAX_LENGTH),notnull()),
					column("bcc",VARCHAR,length(ADDRESS_LIST_MAX_LENGTH),notnull()),
					column("replyTo",VARCHAR,length(255)),
					column("subject",VARCHAR,length(SUBJECT_MAX_LENGTH)),
					column("content",VARCHAR,length(CONTENT_MAX_LENGTH),notnull()),
					column("html",BIT,length(1),notnull()),
					column("mailAccount",VARCHAR,length(255),notnull()),
					timestampEntityCreatedAt(),
					timestampEntityUpdatedAt()
				), 
				DEFAULT_TABLE_OPTIONS);
	}

	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		dropTable("EmailMessage");
	}

}
