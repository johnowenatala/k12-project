package cl.k12.migrations_dev;

import com.eroi.migrate.AbstractMigration;
import com.eroi.migrate.schema.CascadeRule;

/**
 * Añade las tablas necesarias para manejar las pruebas, con sus secciones, preguntas y alternativas
 * @author raul
 *
 */
public class Migration_8 extends AbstractMigration {

	/**
	 * 
	 */
	public static final String COLUMN_QUESTION_ID = "question_id";
	/**
	 * 
	 */
	public static final String TABLE_ANSWER_CHOICE = "AnswerChoice";
	static final String COLUMN_CORRECT_ANSWER_ID = "correctAnswer_id";
	static final String COLUMN_ALLOW_ANONYMOUS_ANSWERS = "allowAnonymousAnswers";
	static final String COLUMN_SORT_ORDER = "sortOrder";
	static final String TABLE_QUESTIONS_SECTION_TO_QUESTION = "QuestionsSection_Question";
	static final String COLUMN_INSTRUCTIONS = "instructions";
	static final String COLUMN_OPEN = "open";
	static final String TABLE_MULTIPLE_CHOICE_QUESTION = "MultipleChoiceQuestion";
	static final String TABLE_QUESTION = "Question";
	static final String TABLE_QUESTIONS_SECTION = "QuestionsSection";
	static final String TABLE_QUIZ = "Quiz";
	static final String COLUMN_RANDOM_SORT = "randomSort";
	static final String COLUMN_DEFAULT_QUESTIONS_QUANTITY = "defaultQuestionsQuantity";
	static final String COLUMN_DEFAULT_ALTERNATIVES_QUANTITY = "defaultAlternativesQuantity";
	private static final String DEFAULT_TABLE_OPTIONS = "ENGINE=InnoDB DEFAULT CHARSET=utf8";
	
	public void up() {
		/*
		 * - título
		 * - descripción
		 * - instrucciones
		 * - tpo. para responder
		 * - abierta/cerrada para contestar
		 * - respuestas anónimas
		 * - randomSort
		 * - cantidad default de alternativas
		 * - cantidad default de preguntas
		 */
		createTable(
			table(TABLE_QUIZ, 
				column("id", BIGINT, primarykey(), notnull()), 
				column("title", VARCHAR, notnull(), length(150)),
				column("description", VARCHAR, length(255)),
				column(COLUMN_INSTRUCTIONS, LONGVARCHAR, notnull()),
				column("minutesToComplete", SMALLINT),
				column(COLUMN_OPEN, BIT, notnull(), defaultValue(false)),
				column(COLUMN_RANDOM_SORT, BIT, notnull(), defaultValue(false)),
				column(COLUMN_ALLOW_ANONYMOUS_ANSWERS, BIT, notnull(), defaultValue(false)),
				column(COLUMN_DEFAULT_QUESTIONS_QUANTITY, SMALLINT, notnull(), defaultValue(10)),
				column(COLUMN_DEFAULT_ALTERNATIVES_QUANTITY, TINYINT, notnull(), defaultValue(4))
			),DEFAULT_TABLE_OPTIONS
		);
		addForeignKey(foreignKey("FK:Quiz-Resource", "Resource", "id", TABLE_QUIZ, "id", CascadeRule.CASCADE, CascadeRule.CASCADE));
		
		createTable(
			table(TABLE_QUESTIONS_SECTION, 
				column("id", BIGINT, primarykey(), autoincrement(), notnull()), 
				column("title", VARCHAR, notnull(), length(150)),
				column(COLUMN_INSTRUCTIONS, LONGVARCHAR, notnull()),
				column(COLUMN_SORT_ORDER, SMALLINT, notnull()),
				column("quiz_id", BIGINT, notnull())
			),DEFAULT_TABLE_OPTIONS
		);
		addForeignKey(foreignKey("FK:Quiz-QuestionsSection", TABLE_QUIZ, "id", TABLE_QUESTIONS_SECTION, "quiz_id", CascadeRule.CASCADE, CascadeRule.CASCADE));
		
		/*
		 * 
		 */
		createTable(
			table(TABLE_QUESTION, 
				column("id", BIGINT, primarykey(), autoincrement(), notnull()), 
				column("container_id", BIGINT, notnull())
			),DEFAULT_TABLE_OPTIONS
		);
		addForeignKey(foreignKey("FK:Question-SimpleTextEmbeddedResourceContainer", "SimpleTextEmbeddedResourceContainer", "id", TABLE_QUESTION, "container_id", CascadeRule.RESTRICT, CascadeRule.CASCADE));
		
		/*
		 */
		createTable(
			table(TABLE_MULTIPLE_CHOICE_QUESTION, 
				column("id", BIGINT, primarykey(), notnull()), 
				column(COLUMN_CORRECT_ANSWER_ID, BIGINT)
			),DEFAULT_TABLE_OPTIONS
		);
		addForeignKey(foreignKey("FK:Question-MultipleChoiceQuestion", TABLE_QUESTION, "id", TABLE_MULTIPLE_CHOICE_QUESTION, "id", CascadeRule.CASCADE, CascadeRule.CASCADE));
		addForeignKey(foreignKey("FK:Quiz-CorrectAnswer", TABLE_ANSWER_CHOICE, "id", TABLE_MULTIPLE_CHOICE_QUESTION, COLUMN_CORRECT_ANSWER_ID, CascadeRule.SET_NULL, CascadeRule.CASCADE));
		
		/*
		 * relaciona las secciones con las preguntas en many to many
		 */
		createTable(
			table(TABLE_QUESTIONS_SECTION_TO_QUESTION,
				column("questionsSection_id", BIGINT, notnull(), primarykey()),
				column(COLUMN_QUESTION_ID, BIGINT, notnull(), primarykey()),
				column(COLUMN_SORT_ORDER, SMALLINT, notnull())
			),DEFAULT_TABLE_OPTIONS
		);
		addForeignKey(foreignKey("FK:QuestionsSection-QuestionsSection_Question", TABLE_QUESTIONS_SECTION, "id", TABLE_QUESTIONS_SECTION_TO_QUESTION, "questionsSection_id", CascadeRule.CASCADE, CascadeRule.CASCADE));
		addForeignKey(foreignKey("FK:Question-QuestionsSection_Question", TABLE_QUESTION, "id", TABLE_QUESTIONS_SECTION_TO_QUESTION, COLUMN_QUESTION_ID, CascadeRule.CASCADE, CascadeRule.CASCADE));
		
		/*
		 * - text: texto de la alternativa
		 * - correctAnswerId: id de la alternativa correcta
		 */
		createTable(
			table(TABLE_ANSWER_CHOICE, 
				column("id", BIGINT, primarykey(), autoincrement(), notnull()), 
				column("text", LONGVARCHAR, notnull()),
				column(COLUMN_SORT_ORDER, SMALLINT, notnull()),
				column(COLUMN_QUESTION_ID, BIGINT, notnull())
			),DEFAULT_TABLE_OPTIONS
		);
		addForeignKey(foreignKey("FK:Question-AnswerChoice", TABLE_MULTIPLE_CHOICE_QUESTION, "id", TABLE_ANSWER_CHOICE, COLUMN_QUESTION_ID, CascadeRule.CASCADE, CascadeRule.CASCADE));
	}

	public void down() {
		dropTable(TABLE_QUESTIONS_SECTION_TO_QUESTION);
		dropTable(TABLE_QUESTIONS_SECTION);
		dropTable(TABLE_QUIZ);
		dropForeignKey("FK:Quiz-CorrectAnswer",TABLE_MULTIPLE_CHOICE_QUESTION);
		dropTable(TABLE_ANSWER_CHOICE);
		dropTable(TABLE_MULTIPLE_CHOICE_QUESTION);
		dropTable(TABLE_QUESTION);
	}
}
