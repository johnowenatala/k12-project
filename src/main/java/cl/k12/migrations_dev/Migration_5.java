package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;

public class Migration_5 extends AbstractK12Migration {

	@Override
	public void up() {
		dropForeignKey("FK285FEB7282DAFA", "User");
		dropColumn("site_id", "User");
	}
	
	@Override
	public void down() {
		downNotSupported();
	}

}
