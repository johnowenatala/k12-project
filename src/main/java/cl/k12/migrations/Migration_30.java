/**
 * $Id: Migration_30.java 3037 2011-05-11 12:53:48Z john $
 */
package cl.k12.migrations;

/**
 * @author john
 * Migracion_37 en dev.
 * Agrega un campo nuevo a formbox
 */
public class Migration_30 extends TransactionalK12Migration {

	
	static final String TABLE_DELIVERY_DATA = "DeliveryData";
	static final String COLUMN_FEEDBACK_SENT = "feedbackSent";


	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realUp()
	 */
	@Override
	public void realUp() throws Exception {
		addColumn(column(COLUMN_FEEDBACK_SENT,BIT,notnull()), TABLE_DELIVERY_DATA);
		
	}
	
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		dropColumn(COLUMN_FEEDBACK_SENT, TABLE_DELIVERY_DATA);
	}

}
