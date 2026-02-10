/**
 * $Id: TransactionalK12Migration.java 2613 2010-12-24 16:19:10Z john $
 */
package cl.k12.migrations;



import java.sql.Connection;
import java.sql.SQLException;

/**
 * @author john
 *
 */
public abstract class TransactionalK12Migration extends AbstractK12Migration {

	public abstract void realUp() throws Exception;
	
	public abstract void realDown() throws Exception;
	
	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public final void up() {
		try {
			conn().setAutoCommit(false);
			try {
				realUp();
				conn().commit();
			} catch (Exception e) {
				conn().rollback();
				throw e;
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			try {
				conn().setAutoCommit(true);
			} catch (SQLException e) {
			}
		}
	}
	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public final void down() {
		try {
			conn().setAutoCommit(false);
			try {
				realDown();
				conn().commit();
			} catch (Exception e) {
				conn().rollback();
				throw e;
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} catch (Exception e) {
			throw new RuntimeException(e);
		} finally {
			try {
				conn().setAutoCommit(true);
			} catch (SQLException e) {
			}
		}
	}
	
	protected final Connection conn() {
		return getConfiguration().getConnection();
	}
}
