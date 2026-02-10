/**
 * $Id: Migration_31.java 3037 2011-05-11 12:53:48Z john $
 */
package cl.k12.migrations;

import static cl.k12.migrations.Migration_23.GRADE_ID;
import static cl.k12.migrations.Migration_23.SUBJECT_ID;
import static cl.k12.migrations.Migration_23.TABLE_CONTENT;
import static cl.k12.migrations.Migration_23.TABLE_GRADE;
import static cl.k12.migrations.Migration_23.TABLE_SUBJECT;
import static cl.k12.migrations.Migration_23.TABLE_UNIT;
import static cl.k12.migrations.Migration_23.UNIT_ID;
import static cl.k12.migrations.Migration_29.DESCRIPTION;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.mysql.jdbc.Statement;

/**
 * @author john
 * Populacion que inserta cursos y subsectores (asignaturas
 */
public class Migration_31 extends TransactionalK12Migration {
	
	private static final int NOT_FOUND = -1;
	
	static final String SQL_INSERT_GRADE = "INSERT INTO `Grade` (`name`) VALUES (?)";
	static final String SQL_SELECT_SUBJECT = "SELECT id FROM `Subject` WHERE `name` = ?";
	static final String SQL_INSERT_SUBJECT = "INSERT INTO `Subject` (`name`) VALUES (?)";
	static final String SQL_INSERT_GRADE_SUBJECT = "INSERT INTO `Grade_Subject`(`grades_id`,`subjects_id`) " +
			"										VALUES (?, ?)";
	
	private PreparedStatement insertGradeStatement = null;
	private PreparedStatement selectSubjectStatement = null;
	private PreparedStatement insertSubjectStatement = null;
	private PreparedStatement asocGradeAndSubjectStatement = null;
	
	@Override
	public void realUp() throws SQLException {

		insertGrade("1° Básico", "Comprensión del Medio Natural Social y Cultural", "Educación Artística", "Educación Física",
				"Educación Matemática", "Educación Tecnológica", "Lenguaje y Comunicación");
		insertGrade("2° Básico", "Comprensión del Medio Natural Social y Cultural", "Educación Artística", "Educación Física",
				"Educación Matemática", "Educación Tecnológica", "Lenguaje y Comunicación");
		insertGrade("3° Básico", "Comprensión del Medio Natural Social y Cultural", "Educación Artística", "Educación Física",
				"Educación Matemática", "Educación Tecnológica", "Lenguaje y Comunicación");
		insertGrade("4° Básico", "Comprensión del Medio Natural Social y Cultural", "Educación Artística", "Educación Física",
				"Educación Matemática", "Educación Tecnológica", "Lenguaje y Comunicación");
		insertGrade("5° Básico", "Ciencias Naturales", "Educación Artística", "Educación Física", "Educación Tecnológica", "Francés",
				"Historia, Geografía y Ciencias Sociales", "Inglés", "Lenguaje y Comunicación", "Matemática", "Orientación");
		insertGrade("6° Básico", "Ciencias Naturales", "Educación Artística", "Educación Física", "Educación Tecnológica", "Francés",
				"Historia, Geografía y Ciencias Sociales", "Inglés", "Lenguaje y Comunicación", "Matemática", "Orientación");
		insertGrade("7° Básico", "Artes Musicales", "Artes Visuales", "Ciencias Naturales", "Educación Física", "Educación Tecnológica",
				"Francés", "Historia, Geografía y Ciencias Sociales", "Inglés", "Lenguaje y Comunicación", "Matemática", "Orientación");
		insertGrade("8° Básico", "Artes Musicales", "Artes Visuales", "Ciencias Naturales", "Educación Física", "Educación Tecnológica",
				"Francés", "Historia, Geografía y Ciencias Sociales", "Inglés", "Lenguaje y Comunicación", "Matemática", "Orientación");
		/* media, solo historia */
		insertGrade("1° Medio", "Historia, Geografía y Ciencias Sociales");
		insertGrade("2° Medio", "Historia y Ciencias Sociales");
		insertGrade("3° Medio", "Historia y Ciencias Sociales", "Historia y Ciencias Sociales: Ciencias Sociales y Realidad Nacional",
				"Historia y Ciencias Sociales: La ciudad contemporánea");
		insertGrade("4° Medio", "Historia y Ciencias Sociales", "Historia y Ciencias Sociales: Ciencias Sociales y Realidad Nacional",
				"Historia y Ciencias Sociales: La ciudad contemporánea");
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		executeStatement("TRUNCATE `Grade`");
		executeStatement("TRUNCATE `Subject`");
		executeStatement("TRUNCATE `Grade_Subject`");
	}
	
	void insertGrade(String grade, String... subjects) throws SQLException {
		int gradeId = insertGrade(grade);
		for (String subject : subjects) {
			int subjectId = getOrCreateSubject(subject);
			asocGradeAndSubject(gradeId, subjectId);
		}
	}
	
	private int getOrCreateSubject(String name) throws SQLException {
		int subject = getSubject(name);
		if (subject == NOT_FOUND) {
			subject = insertSubject(name);
		}
		return subject;
	}
	
	private void asocGradeAndSubject(int idGrade, int idSubject) throws SQLException {
		if (asocGradeAndSubjectStatement == null) {
			asocGradeAndSubjectStatement = conn().prepareStatement(SQL_INSERT_GRADE_SUBJECT);
		}
		asocGradeAndSubjectStatement.setInt(1, idGrade);
		asocGradeAndSubjectStatement.setInt(2, idSubject);
		asocGradeAndSubjectStatement.executeUpdate();
	}
	
	private int getSubject(String name) throws SQLException {
		if (selectSubjectStatement == null) {
			selectSubjectStatement = conn().prepareStatement(SQL_SELECT_SUBJECT);
		}
		selectSubjectStatement.setString(1, name);
		ResultSet resultSet = selectSubjectStatement.executeQuery();
		if (resultSet.next()) {
			return resultSet.getInt(1);
		}
		return NOT_FOUND;
	}
	
	private int insertSubject(String name) throws SQLException {
		if (insertSubjectStatement == null) {
			insertSubjectStatement = conn().prepareStatement(SQL_INSERT_SUBJECT, Statement.RETURN_GENERATED_KEYS);
		}
		insertSubjectStatement.setString(1, name);
		return insertAndGetId(insertSubjectStatement);
	}
	
	private int insertGrade(String name) throws SQLException {
		if (insertGradeStatement == null) {
			insertGradeStatement = conn().prepareStatement(SQL_INSERT_GRADE, Statement.RETURN_GENERATED_KEYS);
		}
		insertGradeStatement.setString(1, name);
		return insertAndGetId(insertGradeStatement);
	}
	
	private int insertAndGetId(PreparedStatement st) throws SQLException {
		st.execute();
		ResultSet resultSet = st.getGeneratedKeys();

		if (resultSet != null && resultSet.next()) {
			return resultSet.getInt(1);
		}

		return NOT_FOUND;
	}
	
	
	
}
