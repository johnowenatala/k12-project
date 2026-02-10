/**
 * $Id: Migration_14.java 2089 2010-05-07 20:42:18Z raul $
 */
package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_8.COLUMN_ALLOW_ANONYMOUS_ANSWERS;
import static cl.k12.migrations_dev.Migration_8.COLUMN_DEFAULT_ALTERNATIVES_QUANTITY;
import static cl.k12.migrations_dev.Migration_8.COLUMN_DEFAULT_QUESTIONS_QUANTITY;
import static cl.k12.migrations_dev.Migration_8.COLUMN_INSTRUCTIONS;
import static cl.k12.migrations_dev.Migration_8.COLUMN_OPEN;
import static cl.k12.migrations_dev.Migration_8.COLUMN_RANDOM_SORT;
import static cl.k12.migrations_dev.Migration_8.COLUMN_SORT_ORDER;
import static cl.k12.migrations_dev.Migration_8.TABLE_MULTIPLE_CHOICE_QUESTION;
import static cl.k12.migrations_dev.Migration_8.TABLE_QUESTION;
import static cl.k12.migrations_dev.Migration_8.TABLE_QUESTIONS_SECTION;
import static cl.k12.migrations_dev.Migration_8.TABLE_QUESTIONS_SECTION_TO_QUESTION;
import static cl.k12.migrations_dev.Migration_8.TABLE_QUIZ;
import cl.k12.migrations.AbstractK12Migration;

import com.eroi.migrate.schema.CascadeRule;

/**
 * Crea la jerarquía de clases en la base de datos para las entidades de Quiz
 * que tienen que ver con la manera de guardar la información de las preguntas.
 * 
 */
public class Migration_14 extends AbstractK12Migration {

	/**
	 * 
	 */
	static final String FK_MULTIPLE_CHOICE_QUESTION_MULTIPLE_CHOICE_QUESTIONS_SECTION = "FK:MultipleChoiceQuestion-MultipleChoiceQuestionsSection";
	static final String COLUMN_MULTIPLE_CHOICE_QUESTIONS_SECTION_ID = "multipleChoiceQuestionsSection_id";
	static final String TABLE_MULTIPLE_CHOICE_QUESTIONS_SECTION = "MultipleChoiceQuestionsSection";
	static final String COLUMN_INITIALIZED = "initialized";
	static final String FK_QUESTION_QUESTIONS_SECTION = "FK:Question-QuestionsSection";
	static final String FK_MULTIPLE_CHOICE_QUESTIONS_SECTION_QUESTIONS_SECTION = "FK:MultipleChoiceQuestionsSection-QuestionsSection";

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		dropColumn(COLUMN_DEFAULT_ALTERNATIVES_QUANTITY, TABLE_QUIZ);
		dropColumn(COLUMN_DEFAULT_QUESTIONS_QUANTITY, TABLE_QUIZ);
		dropColumn(COLUMN_RANDOM_SORT, TABLE_QUIZ);
		
		addColumn(column(COLUMN_INITIALIZED, BIT, notnull(), defaultValue(false)), TABLE_QUIZ, COLUMN_OPEN);
		
		addColumn(column(COLUMN_DEFAULT_QUESTIONS_QUANTITY, SMALLINT, notnull(), defaultValue(10)), TABLE_QUESTIONS_SECTION, COLUMN_INSTRUCTIONS);
		addColumn(column(COLUMN_RANDOM_SORT, BIT, notnull(), defaultValue(false)), TABLE_QUESTIONS_SECTION, COLUMN_DEFAULT_QUESTIONS_QUANTITY);
		
		createTable(table(TABLE_MULTIPLE_CHOICE_QUESTIONS_SECTION, 
				column("id", BIGINT, notnull(), primarykey()),
				column(COLUMN_DEFAULT_ALTERNATIVES_QUANTITY, TINYINT, notnull(), defaultValue(5))
				), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_MULTIPLE_CHOICE_QUESTIONS_SECTION_QUESTIONS_SECTION,
				TABLE_QUESTIONS_SECTION, "id",
				TABLE_MULTIPLE_CHOICE_QUESTIONS_SECTION, "id",
				CascadeRule.CASCADE, CascadeRule.CASCADE));
		
		dropTable(TABLE_QUESTIONS_SECTION_TO_QUESTION);
		
		addColumn(column(COLUMN_SORT_ORDER, SMALLINT, notnull()), TABLE_MULTIPLE_CHOICE_QUESTION);
		addColumn(column(COLUMN_MULTIPLE_CHOICE_QUESTIONS_SECTION_ID, BIGINT, notnull()), TABLE_MULTIPLE_CHOICE_QUESTION);
		addForeignKey(foreignKey(FK_MULTIPLE_CHOICE_QUESTION_MULTIPLE_CHOICE_QUESTIONS_SECTION,
				TABLE_MULTIPLE_CHOICE_QUESTIONS_SECTION, "id",
				TABLE_MULTIPLE_CHOICE_QUESTION, COLUMN_MULTIPLE_CHOICE_QUESTIONS_SECTION_ID,
				CascadeRule.CASCADE, CascadeRule.CASCADE));

	}

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		dropForeignKey(FK_MULTIPLE_CHOICE_QUESTION_MULTIPLE_CHOICE_QUESTIONS_SECTION, TABLE_MULTIPLE_CHOICE_QUESTION);
		dropColumn(COLUMN_MULTIPLE_CHOICE_QUESTIONS_SECTION_ID, TABLE_MULTIPLE_CHOICE_QUESTION);
		dropColumn(COLUMN_SORT_ORDER, TABLE_MULTIPLE_CHOICE_QUESTION);
		
		/*
		 * relaciona las secciones con las preguntas en many to many
		 */
		createTable(
			table(TABLE_QUESTIONS_SECTION_TO_QUESTION,
				column("questionsSection_id", BIGINT, notnull(), primarykey()),
				column("question_id", BIGINT, notnull(), primarykey()),
				column(COLUMN_SORT_ORDER, SMALLINT, notnull())
			),DEFAULT_TABLE_OPTIONS
		);
		addForeignKey(foreignKey("FK:QuestionsSection-QuestionsSection_Question", TABLE_QUESTIONS_SECTION, "id", TABLE_QUESTIONS_SECTION_TO_QUESTION, "questionsSection_id", CascadeRule.CASCADE, CascadeRule.CASCADE));
		addForeignKey(foreignKey("FK:Question-QuestionsSection_Question", TABLE_QUESTION, "id", TABLE_QUESTIONS_SECTION_TO_QUESTION, "question_id", CascadeRule.CASCADE, CascadeRule.CASCADE));
		
		dropTable(TABLE_MULTIPLE_CHOICE_QUESTIONS_SECTION);
		
		dropColumn(COLUMN_RANDOM_SORT, TABLE_QUESTIONS_SECTION);
		dropColumn(COLUMN_DEFAULT_QUESTIONS_QUANTITY, TABLE_QUESTIONS_SECTION);
		
		dropColumn(COLUMN_INITIALIZED, TABLE_QUIZ);
		
		addColumn(column(COLUMN_RANDOM_SORT, BIT, notnull(), defaultValue(false)), TABLE_QUIZ, COLUMN_OPEN);
		addColumn(column(COLUMN_DEFAULT_QUESTIONS_QUANTITY, SMALLINT, notnull(), defaultValue(10)), TABLE_QUIZ, COLUMN_ALLOW_ANONYMOUS_ANSWERS);
		addColumn(column(COLUMN_DEFAULT_ALTERNATIVES_QUANTITY, TINYINT, notnull(), defaultValue(5)), TABLE_QUIZ, COLUMN_DEFAULT_QUESTIONS_QUANTITY);

	}
	
}
