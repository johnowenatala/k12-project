/**
 * $Id: Migration_37.java 2988 2011-04-27 18:26:16Z john $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.TransactionalK12Migration;

/**
 * @author john
 *
 */
public class Migration_37 extends TransactionalK12Migration {

	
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
