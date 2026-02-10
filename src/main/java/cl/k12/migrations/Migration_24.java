/**
 * $Id: Migration_24.java 2696 2011-01-11 18:52:52Z john $
 * Based on Migration_24.java 2533 2010-12-02 19:27:43Z john
 */
package cl.k12.migrations;

import static cl.k12.migrations.Migration_23.ID;
import static cl.k12.migrations.Migration_23.TABLE_ANSWER_CHOICE;
import static cl.k12.migrations.Migration_23.TABLE_QUESTION;
import static cl.k12.migrations.Migration_23.TABLE_QUIZ;
import static cl.k12.migrations.Migration_23.TABLE_QUIZ_SECTION;
import cl.k12.migrations.AbstractK12Migration;

/**
 * @author john
 * Crea el modelo de respuestas de Quiz
 */
public class Migration_24 extends AbstractK12Migration {

	static final String TABLE_ANSWER = "Answer";
	static final String TABLE_MULTIPLE_CHOICE_ANSWER = "MultipleChoiceAnswer";
	static final String TABLE_QUIZ_SECTION_RESULT = "QuizSectionResult";
	static final String TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_RESULT = "MultipleChoiceQuizSectionResult";
	static final String TABLE_RESULT = "Result";
	static final String TABLE_RESULT_QUIZ_SECTION_RESULT = "Result_QuizSectionResult";
	static final String TABLE_RESULT_ANSWER = "Result_Answer";
	
	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		
		createTable(table(TABLE_ANSWER,
				column(ID, BIGINT, notnull(), primarykey(), autoincrement()),
				column("question_id", BIGINT, notnull())
		), DEFAULT_TABLE_OPTIONS);
		fk(TABLE_ANSWER,"question_id",TABLE_QUESTION,ID);
		
		createTable(table(TABLE_MULTIPLE_CHOICE_ANSWER,
				column(ID, BIGINT, notnull(), primarykey()),
				column("answerChoice_id", BIGINT)
		), DEFAULT_TABLE_OPTIONS);
		fk(TABLE_MULTIPLE_CHOICE_ANSWER,ID,TABLE_ANSWER,ID);
		fk(TABLE_MULTIPLE_CHOICE_ANSWER,"answerChoice_id",TABLE_ANSWER_CHOICE,ID);
		
		createTable(table(TABLE_QUIZ_SECTION_RESULT,
				column(ID, BIGINT, notnull(), primarykey(), autoincrement()),
				column("quizSection_id", BIGINT, notnull())
		), DEFAULT_TABLE_OPTIONS);
		fk(TABLE_QUIZ_SECTION_RESULT,"quizSection_id",TABLE_QUIZ_SECTION,ID);
		
		createTable(table(TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_RESULT,
				column(ID, BIGINT, notnull(), primarykey()),
				column("correctAnswers", INTEGER, notnull()),
				column("wrongAnswers", INTEGER, notnull()),
				column("omittedAnswers", INTEGER, notnull())
		), DEFAULT_TABLE_OPTIONS);
		fk(TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_RESULT,ID,TABLE_QUIZ_SECTION_RESULT,ID);
		
		createTable(table(TABLE_RESULT,
				column(ID, BIGINT, notnull(), primarykey(), autoincrement()),
				column("quiz_id", BIGINT, notnull()),
				column("user_id", INTEGER),
				column("anonymousUser_id", BIGINT),
				column("createdAt", TIMESTAMP,notnull()),
				column("score", FLOAT)
		), DEFAULT_TABLE_OPTIONS);
		fk(TABLE_RESULT,"quiz_id",TABLE_QUIZ,ID);
		fk(TABLE_RESULT,"user_id","User",ID);
		fk(TABLE_RESULT,"anonymousUser_id","AnonymousUser",ID);
		
		createTable(table(TABLE_RESULT_QUIZ_SECTION_RESULT,
				column("result_id", BIGINT, notnull(), primarykey()),
				column("quizSectionResult_id", BIGINT, notnull(), primarykey())
		), DEFAULT_TABLE_OPTIONS);
		fk(TABLE_RESULT_QUIZ_SECTION_RESULT,"result_id",TABLE_RESULT,ID);
		fk(TABLE_RESULT_QUIZ_SECTION_RESULT,"quizSectionResult_id",TABLE_QUIZ_SECTION_RESULT,ID);
		
		createTable(table(TABLE_RESULT_ANSWER,
				column("result_id", BIGINT, notnull(), primarykey()),
				column("answer_id", BIGINT, notnull(), primarykey())
		), DEFAULT_TABLE_OPTIONS);
		fk(TABLE_RESULT_ANSWER,"result_id",TABLE_RESULT,ID);
		fk(TABLE_RESULT_ANSWER,"answer_id",TABLE_ANSWER,ID);
	}
	
	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		
		dropTable(TABLE_RESULT_ANSWER);
		dropTable(TABLE_RESULT_QUIZ_SECTION_RESULT);
		
		dropTable(TABLE_RESULT);
		
		dropTable(TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_RESULT);
		dropTable(TABLE_QUIZ_SECTION_RESULT);
		
		dropTable(TABLE_MULTIPLE_CHOICE_ANSWER);
		dropTable(TABLE_ANSWER);
	}

}
