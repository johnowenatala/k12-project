/**
 * $Id: Migration_30.java 2736 2011-01-20 13:42:02Z john $
 */
package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_23.GRADE_ID;
import static cl.k12.migrations_dev.Migration_23.ID;
import static cl.k12.migrations_dev.Migration_23.SUBJECT_ID;
import static cl.k12.migrations_dev.Migration_23.TABLE_CONTENT;
import static cl.k12.migrations_dev.Migration_23.TABLE_GRADE;
import static cl.k12.migrations_dev.Migration_23.TABLE_SUBJECT;
import static cl.k12.migrations_dev.Migration_23.TABLE_UNIT;
import static cl.k12.migrations_dev.Migration_23.UNIT_ID;
import static cl.k12.migrations_dev.Migration_29.DESCRIPTION;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cl.k12.migrations.TransactionalK12Migration;

import com.mysql.jdbc.Statement;

/**
 * @author john
 * Populacion que inserta tuplas en las tablas vacias de Quiz
 * (al hacer down de esta migracion, las tablas quedaran vacias nuevamente)
 */
public class Migration_30 extends TransactionalK12Migration {
	
	public static final int NAME_LENGTH = Migration_29.COLUMN_NAME_LENGTH;

	private static final String TABLE_GRADE_SUBJECT = "Grade_Subject";
	
	private static final String NAME = "name";
	private static final String GRADES_ID = "grades_id";
	private static final String SUBJECTS_ID = "subjects_id";
	
	private static final int LANGUAGE = 1;
	private static final int MATH = 2;
	private static final int XLENGUAGE = 4;
	private static final int NATURE = 5;
	
	static String[] unitCols = new String[]{ID,NAME,GRADE_ID,SUBJECT_ID};
	

	private int contentId = 0;
	
	@Override
	public void realUp() throws SQLException {
		for(int i = 1; i<=8; i++) {
			insert(TABLE_GRADE, new String[]{ID,NAME}, i,i+"° año de Enseñanza Básica");
		}
		insert(TABLE_SUBJECT, new String[]{ID,NAME}, LANGUAGE,"Lenguaje y Comunicación");
		insert(TABLE_SUBJECT, new String[]{ID,NAME}, MATH,"Educación Matemática");
		insert(TABLE_SUBJECT, new String[]{ID,NAME}, 3,"Comprensión del Medio Natural, Sociedad y Cultural");
		insert(TABLE_SUBJECT, new String[]{ID,NAME}, XLENGUAGE,"Idioma Extranjero");
		insert(TABLE_SUBJECT, new String[]{ID,NAME}, NATURE,"Estudio y Comprensión de la Naturaleza");
		insert(TABLE_SUBJECT, new String[]{ID,NAME}, 6,"Estudio y Comprensión de la Sociedad");
		
		relateGradeWithSubject();
		units();
	}
	
	void units() throws SQLException {
		int unitId = 0;
		
		insert(TABLE_UNIT,unitCols,++unitId,"Tiempo y programación",5,MATH);
		insertContent(unitId,"Numeros en la vida diaria. Utilizar el calendario para determinar fechas y calcular duraciones");
		
		insert(TABLE_UNIT,unitCols,++unitId,"Grandes números",5,MATH);
		insertContent(unitId,"Extensión de los números naturales a la clase de los millones");
		insertContent(unitId,"En la vida diaria: Leer y escribir números utilizando como referente unitario los miles, los millones o los miles de millones");
		insertContent(unitId,"Tratamiento de información. Recopilar información y presentarla en tablas");
		insertContent(unitId,"Cálculo escrito. Cálculo por escrito de adiciones y sustracciones con números de hasta cinco cifras.");
		insertContent(unitId,"Cálculo oral. Reordenar números para aproximar sumas y restas");
		insertContent(unitId,"Cálculo con apoyo de calculadora");
		
		insert(TABLE_UNIT,unitCols,++unitId,"Multiplicación y múltiplos",5,MATH);
		insertContent(unitId,"Descomponer números en forma multiplicativa. Con números naturales hasta 1000");
		insertContent(unitId,"Identificar múltiplos de un número");
		insertContent(unitId,"Determinar el MCM en situaciones problema");
		insertContent(unitId,"Redondear números como estrategia para el cálculo aproximado de productos");
		
		insert(TABLE_UNIT,unitCols,++unitId,"Materiales",6,NATURE);
		insertContent(unitId,"Propiedades de los materiales sólidos");
		insertContent(unitId,"Propiedades que diferencian sólidos, líquidos y gases. Interpretación de estas propiedades en términos de un modelo corpuscular básico.");
		insertContent(unitId,"Sustancias puras y mezclas. Procedimientos de separación de mezclas heterogéneas: decantar, filtrar, tamizar.");
		
		insert(TABLE_UNIT,unitCols,++unitId,"Masa y energía",6,NATURE);
		insertContent(unitId,"Volumen, peso y masa, como propiedades diferentes de un cuerpo. Sus unidades de medida en el Sistema Internacional.");
		insertContent(unitId,"Tipos de energía. Transformación y transferencia de energía en situaciones experimentales y cotidianas.");
		insertContent(unitId,"Balance de energía");
		insertContent(unitId,"Observación de procesos de combustión. El papel del oxígeno. Representación mediante un esquema cualitativo del tipo: combustible + oxígeno —> productos de la combustión + energía.");
		insertContent(unitId,"Construcción de circuitos eléctricos simples que incluyan una fuente de energía eléctrica, dispositivos de consumo e interruptores.");
		insertContent(unitId,"Conducción, convección y radiación. Observación y análisis de situaciones cotidianas y experimentales en que tienen lugar procesos de transferencia de energía por conducción, convección y radiación.");
		
		insert(TABLE_UNIT,unitCols,++unitId,"Flujos e intercambio de materia y energía",6,NATURE);
		insertContent(unitId,"etc, bla bla bla bla bla");
		
		insert(TABLE_UNIT,unitCols,++unitId,"Movimiento, fuerzas y máquinas simples",5,NATURE);
		insertContent(unitId,"Trayectoria. Fuerza y movimiento: reconocer los tipos de trayectoria de un móvil y la forma de describir el movimiento");
		insertContent(unitId,"Efectos de una fuerza. Apreciar los efectos de una fuerza sobre los cuerpos");
		insertContent(unitId,"Aplicación de las ideas de fuerza y peso a máquinas simples (palancas y balanzas).");
		
		insert(TABLE_UNIT,unitCols,++unitId,"El cuerpo humano como un todo organizado: sistema nervioso, sentidos y movimiento",5,NATURE);
		insertContent(unitId,"El cuerpo humano como organización biológica: reconocer, en forma elemental, los aspectos óseos, anatómicos, nerviosos y sensoriales del ser humano y apreciar la función que estos componentes desempeñan en la vida del hombre y en las interacciones de éste con su ambiente.");
		
		insert(TABLE_UNIT,unitCols,++unitId,"Características y diversidad de nuestro entorno",5,NATURE);
		insertContent(unitId,"Niveles de organización de los seres vivos");
		insertContent(unitId,"Recursos naturales y conservación: conocimiento de especies animales y vegetales nativas y reconocimiento de la importancia comercial de algunas de ellas; señalar estrategias básicas de cuidado y conservación de especies animales y vegetales; consecuencias positivas y negativas del uso y explotación de las especies sobre la calidad de vida de los habitantes en su región.");
	}
	
	void relateGradeWithSubject() throws SQLException {
		String[] cols = new String[]{GRADES_ID,SUBJECTS_ID};
		insert(TABLE_GRADE_SUBJECT,cols,1,LANGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,1,MATH);
		insert(TABLE_GRADE_SUBJECT,cols,1,3);
		insert(TABLE_GRADE_SUBJECT,cols,2,LANGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,2,MATH);
		insert(TABLE_GRADE_SUBJECT,cols,2,3);
		insert(TABLE_GRADE_SUBJECT,cols,3,LANGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,3,MATH);
		insert(TABLE_GRADE_SUBJECT,cols,3,3);
		insert(TABLE_GRADE_SUBJECT,cols,4,LANGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,4,2);
		insert(TABLE_GRADE_SUBJECT,cols,4,3);
		insert(TABLE_GRADE_SUBJECT,cols,5,LANGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,5,MATH);
		insert(TABLE_GRADE_SUBJECT,cols,5,XLENGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,5,NATURE);
		insert(TABLE_GRADE_SUBJECT,cols,5,6);
		insert(TABLE_GRADE_SUBJECT,cols,6,LANGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,6,MATH);
		insert(TABLE_GRADE_SUBJECT,cols,6,XLENGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,6,NATURE);
		insert(TABLE_GRADE_SUBJECT,cols,6,6);
		insert(TABLE_GRADE_SUBJECT,cols,7,LANGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,7,MATH);
		insert(TABLE_GRADE_SUBJECT,cols,7,XLENGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,7,NATURE);
		insert(TABLE_GRADE_SUBJECT,cols,7,6);
		insert(TABLE_GRADE_SUBJECT,cols,8,LANGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,8,MATH);
		insert(TABLE_GRADE_SUBJECT,cols,8,XLENGUAGE);
		insert(TABLE_GRADE_SUBJECT,cols,8,NATURE);
		insert(TABLE_GRADE_SUBJECT,cols,8,6);
	}

	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		rememberTables = true;
		realUp();
		Collections.reverse(tables);
		for (String table : tables) {
			executeStatement("TRUNCATE "+table);
		}
	}
	
	private boolean rememberTables = false;
	
	private List<String> tables = new ArrayList<String>();

	private boolean baseInsert(String table) {
		if (rememberTables) {
			if (!tables.contains(table)) {
				tables.add(table);
			}
			return true;
		}
		return false;
	}
	
	static String insertOrUpdateContentSQL = "INSERT INTO Content (" +
			ID + "," +
			UNIT_ID + "," +
			NAME + "," +
			DESCRIPTION + ") VALUES ( ?, ?, ?, ?) " +
			"ON DUPLICATE KEY UPDATE " +
			NAME + " = ? , " +
			DESCRIPTION + " = ? ";

	private void insertContent(int unitId, String description) throws SQLException {
		String name = description.length() <= NAME_LENGTH ? null : description.substring(0, NAME_LENGTH - 3) + "...";
		if (baseInsert(TABLE_CONTENT)) {
			return;
		}
		Connection connection = conn();
		PreparedStatement st = connection.prepareStatement(insertOrUpdateContentSQL);
		st.setInt(1, ++contentId);
		st.setInt(2, unitId);
		st.setString(3, name);
		st.setString(4, description);
		st.setString(5, name);
		st.setString(6, description);
		st.executeUpdate();
	}
	
	private int insert(String table,String[] fieldNames,Object... values) throws SQLException {
		if (baseInsert(table)) {
			return 0;
		}
		Connection connection = conn();
		StringBuilder query = new StringBuilder();
		query.append("INSERT INTO `"+table+"` (");
		for (int i = 0; i < fieldNames.length - 1; i++) {
			query.append("`"+fieldNames[i]+"`,");			
		}
		if (fieldNames.length > 0) {
			query.append("`"+fieldNames[fieldNames.length - 1]+"`");			
		}
		query.append(") VALUES (");
		for (int i = 0; i < fieldNames.length - 1; i++) {
			query.append("?,");			
		}
		if (fieldNames.length > 0) {
			query.append("?");			
		}
		query.append(") ON DUPLICATE KEY UPDATE "+fieldNames[fieldNames.length - 1]+" = "+fieldNames[fieldNames.length - 1]);			
		PreparedStatement st = connection.prepareStatement(query.toString(), Statement.RETURN_GENERATED_KEYS);
		int i = 0;
		for (; i < fieldNames.length && i < values.length; i++) {
			st.setObject(i+1, values[i]);			
		}
		for (; i < fieldNames.length; i++) {
			st.setObject(i+1, null);			
		}
		st.execute();
		
		ResultSet resultSet = st.getGeneratedKeys();

		if (resultSet != null && resultSet.next()) {
			return resultSet.getInt(1);
		}

		return -1;
	}
}
