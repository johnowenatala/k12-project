package cl.k12.migrations;


import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.mysql.jdbc.Statement;

public class AgregaCursos_As_Migration_XX extends TransactionalK12Migration {
	
private static final int NOT_FOUND = -1;

	private static final boolean NOT_REALLY = false;

	static final String SQL_SELECT_GRADE = "SELECT id FROM `Grade` WHERE `name` = ?";
	static final String SQL_INSERT_GRADE = "INSERT INTO `Grade` (`name`) VALUES (?)";
	
	static final String SQL_SELECT_SUBJECT = "SELECT id FROM `Subject` WHERE `name` = ?";
	static final String SQL_INSERT_SUBJECT = "INSERT INTO `Subject` (`name`) VALUES (?)";
	static final String SQL_INSERT_GRADE_SUBJECT = "INSERT INTO `Grade_Subject`(`grades_id`,`subjects_id`) " +
			"										VALUES (?, ?)";
	
	private PreparedStatement selectGradeStatement = null;
	private PreparedStatement insertGradeStatement = null;
	private PreparedStatement selectSubjectStatement = null;
	private PreparedStatement insertSubjectStatement = null;
	private PreparedStatement asocGradeAndSubjectStatement = null;
	
	@Override
	public void realUp() throws SQLException {

		insertGrade("1° Medio","Lenguaje y Comunicación");
		insertGrade("1° Medio","Inglés");
		insertGrade("1° Medio","Francés");
		insertGrade("1° Medio","Matemática");
		insertGrade("1° Medio","Biología");
		insertGrade("1° Medio","Física");
		insertGrade("1° Medio","Química");
		insertGrade("1° Medio","Historia, Geografía y Ciencias Sociales");
		insertGrade("1° Medio","Educación Tecnológica");
		insertGrade("1° Medio","Artes Visuales");
		insertGrade("1° Medio","Artes Musicales");
		insertGrade("1° Medio","Educación Física");
		insertGrade("1° Medio","Orientación");
		insertGrade("1° Medio","Religión");
		insertGrade("2° Medio","Lenguaje y Comunicación");
		insertGrade("2° Medio","Inglés");
		insertGrade("2° Medio","Francés");
		insertGrade("2° Medio","Matemática");
		insertGrade("2° Medio","Biología");
		insertGrade("2° Medio","Física");
		insertGrade("2° Medio","Química");
		insertGrade("2° Medio","Historia, Geografía y Ciencias Sociales");
		insertGrade("2° Medio","Educación Tecnológica");
		insertGrade("2° Medio","Artes Visuales");
		insertGrade("2° Medio","Artes Musicales");
		insertGrade("2° Medio","Educación Física");
		insertGrade("2° Medio","Orientación");
		insertGrade("2° Medio","Religión");
		insertGrade("3° Medio","Lenguaje y Comunicación");
		insertGrade("3° Medio","Inglés");
		insertGrade("3° Medio","Francés");
		insertGrade("3° Medio","Matemática");
		insertGrade("3° Medio","Biología");
		insertGrade("3° Medio","Física");
		insertGrade("3° Medio","Química");
		insertGrade("3° Medio","Historia, Geografía y Ciencias Sociales");
		insertGrade("3° Medio","Educación Tecnológica");
		insertGrade("3° Medio","Artes Visuales");
		insertGrade("3° Medio","Artes Musicales");
		insertGrade("3° Medio","Educación Física");
		insertGrade("3° Medio","Orientación");
		insertGrade("3° Medio","Religión");
		insertGrade("3° Medio","Biología: evolución ecología y ambiente");
		insertGrade("3° Medio","Física: mecánica");
		insertGrade("3° Medio","Matemática: álgebra y modelos analíticos");
		insertGrade("3° Medio","Química: orígenes e historia");
		insertGrade("3° Medio","Artes musicales: apreciación musical");
		insertGrade("3° Medio","Artes musicales: composición musical");
		insertGrade("3° Medio","Artes musicales: interpretación musical");
		insertGrade("3° Medio","Artes visuales: artes escénicas, teatro y danza");
		insertGrade("3° Medio","Artes visuales: dibujo, grabado, pintura, escultura e instalación");
		insertGrade("3° Medio","Educación física: deportes y actividades de expresión motriz");
		insertGrade("3° Medio","Educación tecnológica");
		insertGrade("3° Medio","Filosofía: argumentación");
		insertGrade("3° Medio","Filosofía: problemas del conocimiento");
		insertGrade("3° Medio","Historia y Ciencias Sociales: la ciudad contemporánea");
		insertGrade("3° Medio","Historia y Ciencias Sociales: ciencias sociales y realidad nacional");
		insertGrade("3° Medio","Inglés: cultural literario");
		insertGrade("3° Medio","Inglés: social comunicativo");
		insertGrade("3° Medio","Inglés: vocacional");
		insertGrade("3° Medio","Lengua castellana y comunicación: lenguaje y sociedad");
		insertGrade("3° Medio","Lengua castellana y comunicación: literatura e identidad");
		insertGrade("4° Medio","Lenguaje y Comunicación");
		insertGrade("4° Medio","Inglés");
		insertGrade("4° Medio","Francés");
		insertGrade("4° Medio","Matemática");
		insertGrade("4° Medio","Biología");
		insertGrade("4° Medio","Física");
		insertGrade("4° Medio","Química");
		insertGrade("4° Medio","Historia, Geografía y Ciencias Sociales");
		insertGrade("4° Medio","Educación Tecnológica");
		insertGrade("4° Medio","Artes Visuales");
		insertGrade("4° Medio","Artes Musicales");
		insertGrade("4° Medio","Educación Física");
		insertGrade("4° Medio","Orientación");
		insertGrade("4° Medio","Religión");
		insertGrade("4° Medio","Biología: célula genoma y organismo");
		insertGrade("4° Medio","Física: termodinámica");
		insertGrade("4° Medio","Matemática: funciones y procesos infinitos");
		insertGrade("4° Medio","Química: formación diferenciada");
		insertGrade("4° Medio","Artes musicales: apreciación musical");
		insertGrade("4° Medio","Artes musicales: composición musical");
		insertGrade("4° Medio","Artes musicales: interpretación musical");
		insertGrade("4° Medio","Artes visuales: artes escénicas, teatro y danza");
		insertGrade("4° Medio","Artes visuales: dibujo, grabado, pintura, escultura e instalación");
		insertGrade("4° Medio","Educación física: deportes y actividades de expresión motriz");
		insertGrade("4° Medio","Educación tecnológica");
		insertGrade("4° Medio","Filosofía: argumentación");
		insertGrade("4° Medio","Filosofía: problemas del conocimiento");
		insertGrade("4° Medio","Historia y Ciencias Sociales: la ciudad contemporánea");
		insertGrade("4° Medio","Historia y Ciencias Sociales: ciencias sociales y realidad nacional");
		insertGrade("4° Medio","Inglés: cultural literario");
		insertGrade("4° Medio","Inglés: social comunicativo");
		insertGrade("4° Medio","Inglés: vocacional");
		insertGrade("4° Medio","Lengua castellana y comunicación: lenguaje y sociedad");
		insertGrade("4° Medio","Lengua castellana y comunicación: literatura e identidad");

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
		int gradeId = getOrCreateGrade(grade);
		for (String subject : subjects) {
			int subjectId = getOrCreateSubject(subject);
			asocGradeAndSubject(gradeId, subjectId);
		}
	}
	
	private int getOrCreateSubject(String name) throws SQLException {
		int subject = getSubject(name);
		if (subject == NOT_FOUND) {
			subject = insertSubject(name);
		} else if (NOT_REALLY) {
			System.out.println("Found subject "+name);
		}
		return subject;
	}
	
	private void asocGradeAndSubject(int idGrade, int idSubject) throws SQLException {
		if (NOT_REALLY) {
			return;
		}
		if (asocGradeAndSubjectStatement == null) {
			asocGradeAndSubjectStatement = conn().prepareStatement(SQL_INSERT_GRADE_SUBJECT);
		}
		asocGradeAndSubjectStatement.setInt(1, idGrade);
		asocGradeAndSubjectStatement.setInt(2, idSubject);
		try {
			asocGradeAndSubjectStatement.executeUpdate();
			System.out.println("Success (grade,subject) = ("+idGrade+","+idSubject+")");
		} catch (SQLException e) {
			System.err.println("Failed (grade,subject) = ("+idGrade+","+idSubject+")");
		}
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
		if (NOT_REALLY) {
			System.out.println("Creating subject: "+name);
			return 0;
		}
		if (insertSubjectStatement == null) {
			insertSubjectStatement = conn().prepareStatement(SQL_INSERT_SUBJECT, Statement.RETURN_GENERATED_KEYS);
		}
		insertSubjectStatement.setString(1, name);
		return insertAndGetId(insertSubjectStatement);
	}
	
	private int getOrCreateGrade(String name) throws SQLException {
		int grade = getGrade(name);
		if (grade == NOT_FOUND) {
			grade = insertGrade(name);
		} else if (NOT_REALLY) {
//			System.out.println("Found grade "+name);
		}
		return grade;
	}
	
	private int getGrade(String name) throws SQLException {
		if (selectGradeStatement == null) {
			selectGradeStatement = conn().prepareStatement(SQL_SELECT_GRADE);
		}
		selectGradeStatement.setString(1, name);
		ResultSet resultSet = selectGradeStatement.executeQuery();
		if (resultSet.next()) {
			return resultSet.getInt(1);
		}
		return NOT_FOUND;
	}
	
	private int insertGrade(String name) throws SQLException {
		if (NOT_REALLY) {
			System.out.println("Creating grade: "+name);
			return 0;
		}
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
