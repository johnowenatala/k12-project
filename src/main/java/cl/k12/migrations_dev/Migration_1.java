package cl.k12.migrations_dev;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cl.k12.migrations.AbstractK12Migration;

public class Migration_1 extends AbstractK12Migration {
	

	private static final Logger log = LoggerFactory.getLogger(Migration_1.class);
	
	private static final String TABLE_USER = "User";
	private static final String INDEX_USERNAME_UNIQUE_PER_SITE = "username";
	private static final String FK_USER_2_USER_DATA = "FK285FEB7E44585A";
	private static final String TABLE_USER_DATA = "UserData";
	private static final String EMAIL_COLUMN = "email";
	private static final String USER_DATA_ID = "userData_id";
	
	
	
	private static final String INDEX_USERNAME_UNIQUE = "username_unique";
	private static final String INDEX_RUT_UNIQUE = "rut_unique";
	private static final String INDEX_EMAIL_UNIQUE = "email_unique";
	
	@Override
	public void up() {
		/*
		 * El email debe ser unico antes de hacer esta migración 
		 */
		addIndex(uniqueIndex(INDEX_EMAIL_UNIQUE, TABLE_USER, EMAIL_COLUMN));
		
		addColumn(column("rut",VARCHAR,length(255)), TABLE_USER);
		addColumn(column("birthday",DATE), TABLE_USER);
		addColumn(column("firstName",VARCHAR,length(255)), TABLE_USER);
		addColumn(column("lastName",VARCHAR,length(255)), TABLE_USER);
		addColumn(column("secondLastName",VARCHAR,length(255)), TABLE_USER);
		addColumn(column("userRole",VARCHAR,length(255)), TABLE_USER);
		
		dropIndex(INDEX_USERNAME_UNIQUE_PER_SITE, TABLE_USER);
		
		executeStatement("UPDATE User u, UserData ud SET " +
				"u.rut = ud.rut, " +
				"u.birthday = ud.birthday, " + 
				"u.firstName = ud.firstName, " + 
				"u.lastName = ud.lastName,  " +
				"u.secondLastName = ud.secondLastName, " + 
				"u.userRole = ud.userRole " +
				"WHERE u.userData_id = ud.id");
		
		try {
			Statement st = this.getConfiguration().getConnection().createStatement();
			ResultSet rs = st.executeQuery("SELECT Site_id,hostname FROM "+
					"SiteHostname WHERE siteHostnameIndex = 0 ORDER BY Site_id ASC ");
			Map<Integer, String> sites = new HashMap<Integer, String>();
			while (rs.next()) {
				sites.put(rs.getInt(1), rs.getString(2));
			}
			rs.close();
			rs = st.executeQuery("SELECT id, site_id FROM User WHERE username IN "+
					"(SELECT username FROM "+
					"(SELECT username, COUNT(*) AS cantidad FROM User GROUP BY LOWER(username)) AS a "+
					"WHERE cantidad > 1)");
			PreparedStatement pst0 = this.getConfiguration().getConnection().prepareStatement(
			"UPDATE `User` SET displayName = username WHERE id = ? AND displayName IS NULL;");
			PreparedStatement pst = this.getConfiguration().getConnection().prepareStatement(
					"UPDATE User SET username = CONCAT(username,':',?) WHERE id = ?");
			int res;
			while (rs.next()) {
				String siteName =sites.get(rs.getInt(2)) ;
				pst.setString(1, siteName == null ? String.valueOf(rs.getInt(2)) : siteName);
				pst.setInt(2, rs.getInt(1));
				pst0.setInt(1, rs.getInt(1));
				pst0.executeUpdate();
				res = pst.executeUpdate();
				if (res != 1) {
					log.error("Se actualizo != 1 : "+res+" para id="+rs.getInt(1));
				}
			}
		} catch (SQLException e) {
			log.error("error con la conexion SQL",e);
		}
		addIndex(uniqueIndex(INDEX_USERNAME_UNIQUE, TABLE_USER, "username"));
		addIndex(uniqueIndex(INDEX_RUT_UNIQUE, TABLE_USER, "rut"));
		
		dropForeignKey(FK_USER_2_USER_DATA, TABLE_USER);
		dropColumn(USER_DATA_ID, TABLE_USER);
		dropTable(TABLE_USER_DATA);
		
		
		
	}
	
	@Override
	public void down() {
		downNotSupported();
	}

}
