package cl.k12.core.services.impl;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;

import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.hibernate.cfg.Configuration;


public class DBPopulator {
	
//	private static DBPopulator instance;
	
	public DBPopulator(HibernateSessionManager hsm) throws Exception {

		//new Configuration().configure().buildSessionFactory().openSession();
		hsm.getSession();
		Configuration c = new Configuration();
		c.configure();
		String p = c.getProperty("hbm2ddl.auto");
		if(!"create".equals(p)) {
			return;
		}
		Class.forName(c.getProperty("connection.driver_class"));
		Connection con = DriverManager.getConnection(
				c.getProperty("connection.url"),
				c.getProperty("connection.username"), 
				c.getProperty("connection.password"));
		Class<?> clazz = DBPopulator.class;
		InputStream is = clazz.getResourceAsStream("/populate.sql");
		InputStreamReader isr = new InputStreamReader(is);
		BufferedReader fr = new BufferedReader(isr);
		String query = "";
		String line;
		int lineNumber = 0;
		boolean comment = false;
		while ((line = fr.readLine())!= null) {
			lineNumber++;
			try {
				line = line.trim();
				if ("/*".equals(line)) {
					comment = true;
				} else if ("*/".equals(line)) {
					comment = false;
					line = "";
				} else if ("-- break;".equals(line)) {
					query = "";
					break;
				}
				if (comment) {
					continue;
				}
//				System.out.println(line);
				query += line+" ";
				if (line.endsWith(";")) {
					con.createStatement().executeUpdate(query);
					query = "";
				}
			} catch (Exception e) {
				throw new Exception("Error at line "+lineNumber,e);
			}
		}
		if (!comment && !"".equals(query.trim())) {
			try {
					con.createStatement().executeUpdate(query);
			} catch (Exception e) {
				throw new Exception("Error at line "+lineNumber,e);
			}
		}
	}
	
	public void nullMethod() {
		
	}
}
