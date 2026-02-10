/**
 * $Id: Migration_10.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import com.eroi.migrate.AbstractMigration;
import com.eroi.migrate.schema.CascadeRule;

import static cl.k12.migrations_dev.Migration_9.COLUMN_NAME;

/**
 * Modifica la tabla de DocRequestType para agregar si un tipo de documento esta activo o no.
 * 
 * Asocia un DocRequestType a un Supporter.
 */
public class Migration_10 extends AbstractMigration {

	/**
	 * 
	 */
	private static final String COLUMN_SUPPORTER_ID = "supporter_id";

	private static final String INDEX_NO_REPEATED_DOC_REQUEST_TYPES_FOR_SITES = "NoRepeatedDocRequestTypesForSitesIndex";

	private static final String TABLE_DOCREQUEST = "DocRequest";
	private static final String TABLE_DOCREQUESTTYPE = "DocRequestType";
	private static final String TABLE_SUPPORTER = "Supporter";
	private static final String TABLE_SITE = "Site";
	
	private static final String FK_DOCREQUEST_DOCREQUESTTYPE_SITE = "FK:DocRequest-DocRequestType";
	private static final String FK_SITE_DOCUMENTTYPE_SITE = "FK:Site-DocumentType#Site";
	private static final String FK_SUPPORTER_DOCUMENTTYPE = "FK:Supporter-DocumentType";

	/*
	 * (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		addColumn(column("active", BIT, defaultValue(true), notnull()), TABLE_DOCREQUESTTYPE);
		dropForeignKey(FK_SITE_DOCUMENTTYPE_SITE, TABLE_DOCREQUESTTYPE);
		dropColumn("site_id", TABLE_DOCREQUESTTYPE);
		addColumn(column(COLUMN_SUPPORTER_ID, INTEGER, length(11), notnull()), TABLE_DOCREQUESTTYPE, "id");
		addForeignKey(foreignKey(FK_SUPPORTER_DOCUMENTTYPE,
				TABLE_SUPPORTER, "id",
				TABLE_DOCREQUESTTYPE, COLUMN_SUPPORTER_ID
				));
		
		addIndex(uniqueIndex(INDEX_NO_REPEATED_DOC_REQUEST_TYPES_FOR_SITES, TABLE_DOCREQUESTTYPE, COLUMN_NAME, COLUMN_SUPPORTER_ID));

		dropColumn("documentName", TABLE_DOCREQUEST);
		addColumn(column("docRequestType_id", BIGINT, notnull()), TABLE_DOCREQUEST, "site_id");
		addForeignKey(foreignKey(FK_DOCREQUEST_DOCREQUESTTYPE_SITE,
				TABLE_DOCREQUESTTYPE, "id",
				TABLE_DOCREQUEST, "docRequestType_id",
				CascadeRule.RESTRICT, CascadeRule.CASCADE
				));
	}

	/*
	 * (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		dropForeignKey(FK_DOCREQUEST_DOCREQUESTTYPE_SITE, TABLE_DOCREQUEST);
		dropColumn("docRequestType_id", TABLE_DOCREQUEST);
		addColumn(column("documentName", VARCHAR, length(255)), TABLE_DOCREQUEST, "site_id");
		
		dropIndex(INDEX_NO_REPEATED_DOC_REQUEST_TYPES_FOR_SITES, TABLE_DOCREQUESTTYPE);
		
		dropForeignKey(FK_SUPPORTER_DOCUMENTTYPE, TABLE_DOCREQUESTTYPE);
		dropColumn(COLUMN_SUPPORTER_ID, TABLE_DOCREQUESTTYPE);
		addColumn(column("site_id", INTEGER, length(11), notnull()), TABLE_DOCREQUESTTYPE);
		executeStatement("TRUNCATE TABLE `" + TABLE_DOCREQUESTTYPE + "`; ");
		addForeignKey(foreignKey(FK_SITE_DOCUMENTTYPE_SITE,
				TABLE_SITE, "id",
				TABLE_DOCREQUESTTYPE, "site_id"
				));
		dropColumn("active", TABLE_DOCREQUESTTYPE);
	}

}
