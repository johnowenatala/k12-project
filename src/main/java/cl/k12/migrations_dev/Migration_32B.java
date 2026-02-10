/**
 * $Id: Migration_32B.java 2864 2011-03-29 19:04:16Z john $
 */
package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_23.ID;
import static cl.k12.migrations_dev.Migration_23.TABLE_QUESTION;

import java.sql.SQLException;

import cl.k12.migrations.TransactionalK12Migration;

/**
 * @author john
 * Populacion que inserta tuplas en las tablas vacias de Quiz
 * (al hacer down de esta migracion, las tablas quedaran vacias nuevamente)
 */
public class Migration_32B extends TransactionalK12Migration {
	
	public static final String TABLE_COMMENTS = "Comments";
	public static final String TABLE_COMMENT = "Comment";
	public static final String TABLE_COMMENTS_TEMP = "CommentsTemp";
	public static final String TABLE_COMMENT_TEMP = "CommentTemp";
	
	
	@Override
	public void realUp() throws SQLException {
		
		renameTable(TABLE_COMMENTS, TABLE_COMMENTS_TEMP);
		renameTable(TABLE_COMMENT, TABLE_COMMENT_TEMP);
		
		createTable(table(TABLE_COMMENTS,
				column(ID, BIGINT, notnull(), primarykey(), autoincrement()),
				column("commentableId", BIGINT, notnull()),
				column("commentableType", VARCHAR, notnull()),
				column("active", BIT, notnull(), defaultValue(true)),
				column("hide", BIT, notnull(), defaultValue(false))
		), DEFAULT_TABLE_OPTIONS);
		
		createTable(table(TABLE_COMMENT,
				column(ID, BIGINT, notnull(), primarykey(), autoincrement()),
				column("commentableId", BIGINT, notnull()),
				column("commentableType", VARCHAR, notnull()),
				column("active", BIT, notnull(), defaultValue(true)),
				column("hide", BIT, notnull(), defaultValue(false))
		), DEFAULT_TABLE_OPTIONS);
		
//		fk(TABLE_ANSWER,"question_id",TABLE_QUESTION,ID);
		
//		for(int i = 1; i<=8; i++) {
//			insert(TABLE_GRADE, new String[]{ID,NAME}, i,i+"° año de Enseñanza Básica");
//		}
//		insert(TABLE_SUBJECT, new String[]{ID,NAME}, LANGUAGE,"Lenguaje y Comunicación");
//		insert(TABLE_SUBJECT, new String[]{ID,NAME}, MATH,"Educación Matemática");
//		insert(TABLE_SUBJECT, new String[]{ID,NAME}, 3,"Comprensión del Medio Natural, Sociedad y Cultural");
//		insert(TABLE_SUBJECT, new String[]{ID,NAME}, XLENGUAGE,"Idioma Extranjero");
//		insert(TABLE_SUBJECT, new String[]{ID,NAME}, NATURE,"Estudio y Comprensión de la Naturaleza");
//		insert(TABLE_SUBJECT, new String[]{ID,NAME}, 6,"Estudio y Comprensión de la Sociedad");
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
//		rememberTables = true;
//		realUp();
//		Collections.reverse(tables);
//		for (String table : tables) {
//			executeStatement("TRUNCATE "+table);
//		}
	}
	
//	private boolean rememberTables = false;
	
//	private List<String> tables = new ArrayList<String>();

//	static String insertOrUpdateContentSQL = "INSERT INTO Content (" +
//			ID + "," +
//			UNIT_ID + "," +
//			NAME + "," +
//			DESCRIPTION + ") VALUES ( ?, ?, ?, ?) " +
//			"ON DUPLICATE KEY UPDATE " +
//			NAME + " = ? , " +
//			DESCRIPTION + " = ? ";

//	private void insertContent(int unitId, String description) throws SQLException {
//		String name = description.length() <= NAME_LENGTH ? null : description.substring(0, NAME_LENGTH - 3) + "...";
//		if (baseInsert(TABLE_CONTENT)) {
//			return;
//		}
//		Connection connection = conn();
//		PreparedStatement st = connection.prepareStatement(insertOrUpdateContentSQL);
//		st.setInt(1, ++contentId);
//		st.setInt(2, unitId);
//		st.setString(3, name);
//		st.setString(4, description);
//		st.setString(5, name);
//		st.setString(6, description);
//		st.executeUpdate();
//	}
	
//	private int insert(String table,String[] fieldNames,Object... values) throws SQLException {
//		if (baseInsert(table)) {
//			return 0;
//		}
//		Connection connection = conn();
//		StringBuilder query = new StringBuilder();
//		query.append("INSERT INTO `"+table+"` (");
//		for (int i = 0; i < fieldNames.length - 1; i++) {
//			query.append("`"+fieldNames[i]+"`,");			
//		}
//		if (fieldNames.length > 0) {
//			query.append("`"+fieldNames[fieldNames.length - 1]+"`");			
//		}
//		query.append(") VALUES (");
//		for (int i = 0; i < fieldNames.length - 1; i++) {
//			query.append("?,");			
//		}
//		if (fieldNames.length > 0) {
//			query.append("?");			
//		}
//		query.append(") ON DUPLICATE KEY UPDATE "+fieldNames[fieldNames.length - 1]+" = "+fieldNames[fieldNames.length - 1]);			
//		PreparedStatement st = connection.prepareStatement(query.toString(), Statement.RETURN_GENERATED_KEYS);
//		int i = 0;
//		for (; i < fieldNames.length && i < values.length; i++) {
//			st.setObject(i+1, values[i]);			
//		}
//		for (; i < fieldNames.length; i++) {
//			st.setObject(i+1, null);			
//		}
//		st.execute();
//		
//		ResultSet resultSet = st.getGeneratedKeys();
//
//		if (resultSet != null && resultSet.next()) {
//			return resultSet.getInt(1);
//		}
//
//		return -1;
//	}
}
