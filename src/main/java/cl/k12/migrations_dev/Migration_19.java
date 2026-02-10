/**
 * $Id: Migration_19.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;

import com.eroi.migrate.schema.CascadeRule;


/**
 * Algunos cambios en la relación entre la pregunta de alternativas y sus alternativas
 */
public class Migration_19 extends AbstractK12Migration {

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		dropForeignKey("FK9C2397E73FAA2940", "Message");
		addForeignKey(foreignKey("FK:Message_replyOf-Message", "Message", "id", "Message", "replyOf_id", CascadeRule.SET_NULL, CascadeRule.CASCADE));
	}

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		dropForeignKey("FK:Message_replyOf-Message", "Message");
		addForeignKey(foreignKey("FK9C2397E73FAA2940", "Message", "id", "Message", "replyOf_id"));
	}

}
