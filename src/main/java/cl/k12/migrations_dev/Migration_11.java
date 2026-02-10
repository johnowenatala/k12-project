/**
 * $Id: Migration_11.java 1968 2010-04-14 15:24:37Z raul $
 */
package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;


/**
 * @author john
 */
public class Migration_11 extends AbstractK12Migration {

	/*
	 * (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		dropTable("Role_Resource");
		dropTable("Role");
	}

	/*
	 * (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		executeStatement("CREATE TABLE `Role` ( "+
				"  `id` INT(11) NOT NULL AUTO_INCREMENT, "+
				"  `profile` INT(11) NOT NULL, "+
				"  PRIMARY KEY (`id`) "+
				") "+DEFAULT_TABLE_OPTIONS);
		executeStatement("CREATE TABLE `Role_Resource` ( "+
				"  `Role_id` INT(11) NOT NULL, "+
				"  `resources_id` BIGINT(20) NOT NULL, "+
				"  PRIMARY KEY (`Role_id`,`resources_id`), "+
				"  KEY `FKE25F2DB74768989A` (`Role_id`), "+
				"  KEY `FKE25F2DB7822FBC23` (`resources_id`), "+
				"  CONSTRAINT `FKE25F2DB74768989A` FOREIGN KEY (`Role_id`) REFERENCES `Role` (`id`), "+
				"  CONSTRAINT `FKE25F2DB7822FBC23` FOREIGN KEY (`resources_id`) REFERENCES `Resource` (`id`) "+
				") ");
	}

}
