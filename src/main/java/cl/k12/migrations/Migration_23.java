/**
 * $Id: Migration_23.java 2696 2011-01-11 18:52:52Z john $
 * Based on Migration_23.java 2516 2010-11-26 18:01:33Z john
 */
package cl.k12.migrations;

import cl.k12.migrations.AbstractK12Migration;

/**
 * @author john
 * Elimina todas las tablas de Quiz
 * y las crea de nuevo de acuerdo al modelo actual
 */
public class Migration_23 extends AbstractK12Migration {


	static final String TABLE_GRADE = "Grade";
	static final String TABLE_SUBJECT = "Subject";
	
	static final String TABLE_UNIT = "Unit";
	static final String TABLE_CONTENT = "Content";
	static final String TABLE_QUIZ = "Quiz";
	static final String TABLE_QUIZ_CONTENT = "Quiz_Content";
	static final String TABLE_QUIZ_SECTION = "QuizSection";
	static final String TABLE_MULTIPLE_CHOICE_QUIZ_SECTION = "MultipleChoiceQuizSection";
	static final String TABLE_QUESTION = "Question";
	static final String TABLE_MULTIPLE_CHOICE_QUESTION = "MultipleChoiceQuestion";
	static final String TABLE_ANSWER_CHOICE = "AnswerChoice";
	static final String TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_MULTIPLE_CHOICE_QUESTION = "MultipleChoiceQuizSection_MultipleChoiceQuestion";
	
	static final String TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_QUESTION = "MultipleChoiceQuizSection_MultipleChoiceQuestion";
	
	static final String ID = "id";
	static final String NAME = "name";
	static final String GRADE_ID = "grade_id";
	static final String SUBJECT_ID = "subject_id";
	static final String UNIT_ID = "unit_id";
	static final String QUIZ_ID = "quiz_id";
	
	static final String FK_UNIT_GRADE = FK_PREFIX+TABLE_UNIT+"-"+TABLE_GRADE;
	static final String FK_UNIT_SUBJECT = FK_PREFIX+TABLE_UNIT+"-"+TABLE_SUBJECT;
	static final String FK_CONTENT_UNIT = FK_PREFIX+TABLE_CONTENT+"-"+TABLE_UNIT;

	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#up()
	 */
	@Override
	public void up() {
		dropTable("AnswerChoice");
		dropTable("MultipleChoiceQuestion");
		dropTable("Question");
		dropTable("MultipleChoiceQuestionsSection");
		dropTable("QuestionsSection");
		dropTable("Quiz");
		
		createTable(table(TABLE_UNIT,
				column(ID, INTEGER, length(11), notnull(), primarykey(), autoincrement()),
				column(NAME, VARCHAR, length(255), notnull()),
				column(GRADE_ID, INTEGER, length(11), notnull()),
				column(SUBJECT_ID, INTEGER, length(11), notnull())
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_UNIT_GRADE, TABLE_GRADE, ID, TABLE_UNIT, GRADE_ID));
		addForeignKey(foreignKey(FK_UNIT_SUBJECT, TABLE_SUBJECT, ID, TABLE_UNIT, SUBJECT_ID));
		
		createTable(table(TABLE_CONTENT,
				column(ID, INTEGER, length(11), notnull(), primarykey(), autoincrement()),
				column(NAME, VARCHAR, length(255), notnull()),
				column("description", VARCHAR,length(5000)),
				column(UNIT_ID, INTEGER, length(11), notnull())
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_CONTENT_UNIT, TABLE_UNIT, ID, TABLE_CONTENT, UNIT_ID ));
		
		createTable(table(TABLE_QUIZ,
				column(ID, BIGINT,  notnull(),primarykey()), 
				column("title", VARCHAR, length(150)),
				column("description", VARCHAR, length(1000)),
				column("instructions", LONGVARCHAR),
				column("allowAnonymousUsers", BIT, notnull(), defaultValue(false)),
				column("minutesToComplete", SMALLINT),
				column(GRADE_ID, INTEGER, length(11)),
				column(SUBJECT_ID, INTEGER, length(11)),
				column("status",VARCHAR,length(255),notnull()),
				column("approved", BIT, notnull(), defaultValue(false))				
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PREFIX+TABLE_QUIZ+"-"+TABLE_GRADE, TABLE_GRADE, ID, TABLE_QUIZ, GRADE_ID));
		addForeignKey(foreignKey(FK_PREFIX+TABLE_QUIZ+"-"+TABLE_SUBJECT, TABLE_SUBJECT, ID, TABLE_QUIZ, SUBJECT_ID));
		addForeignKey(foreignKey(FK_PREFIX+TABLE_QUIZ+"-"+"Resource", "Resource", ID, TABLE_QUIZ, ID));
		
		createTable(table(TABLE_QUIZ_CONTENT,
				column("Quiz_id", BIGINT,  notnull(),primarykey()), 
				column("contents_id", INTEGER, length(11),notnull(),primarykey())
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PREFIX+TABLE_QUIZ_CONTENT+"-"+TABLE_QUIZ, TABLE_QUIZ, ID, TABLE_QUIZ_CONTENT, "Quiz_id"));
		addForeignKey(foreignKey(FK_PREFIX+TABLE_QUIZ_CONTENT+"-"+TABLE_CONTENT, TABLE_CONTENT, ID, TABLE_QUIZ_CONTENT, "contents_id"));
		
		createTable(table(TABLE_QUIZ_SECTION,
				column(ID, BIGINT, primarykey(), notnull(),autoincrement()), 
				column("title", VARCHAR, length(150)),
				column("instructions", LONGVARCHAR),
				column("sortOrder", SMALLINT,notnull()),
				column(QUIZ_ID, BIGINT, notnull()) 
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PREFIX+TABLE_QUIZ_SECTION+"-"+TABLE_QUIZ, TABLE_QUIZ, ID, TABLE_QUIZ_SECTION, QUIZ_ID));
		
		createTable(table(TABLE_MULTIPLE_CHOICE_QUIZ_SECTION,
				column(ID, BIGINT, primarykey(), notnull()), 
				column("alternativesQuantity", TINYINT, notnull())
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PREFIX+TABLE_MULTIPLE_CHOICE_QUIZ_SECTION+"-"+TABLE_QUIZ_SECTION, TABLE_QUIZ_SECTION, ID, TABLE_MULTIPLE_CHOICE_QUIZ_SECTION, ID));
		
		createTable(table(TABLE_QUESTION,
				column(ID, BIGINT, primarykey(), notnull(),autoincrement()),
				column("container_id",BIGINT,notnull()),
				column("content_id",INTEGER,notnull()),
				column("complexity",VARCHAR,length(255)),
				column("closed", BIT, notnull(),defaultValue(false)),
				column("author_id",INTEGER,notnull()),
				column("createdAt",TIMESTAMP,notnull()),
				column("lastModified",TIMESTAMP,notnull())
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PREFIX+TABLE_QUESTION+"-"+"SimpleTextEmbeddedResourceContainer", "SimpleTextEmbeddedResourceContainer", ID, TABLE_QUESTION, "container_id"));
		addForeignKey(foreignKey(FK_PREFIX+TABLE_QUESTION+"-"+TABLE_CONTENT, TABLE_CONTENT, ID, TABLE_QUESTION, "content_id"));
		addForeignKey(foreignKey(FK_PREFIX+TABLE_QUESTION+"-"+"User", "User", ID, TABLE_QUESTION, "author_id"));
		
		createTable(table(TABLE_MULTIPLE_CHOICE_QUESTION,
				column(ID, BIGINT, primarykey(), notnull()),
				column("correctAnswer_id",BIGINT,notnull())
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PREFIX+TABLE_MULTIPLE_CHOICE_QUESTION+"-"+TABLE_QUESTION, TABLE_QUESTION, ID, TABLE_MULTIPLE_CHOICE_QUESTION, ID));
		
		createTable(table(TABLE_ANSWER_CHOICE,
				column(ID, BIGINT, primarykey(), notnull(),autoincrement()),
				column("question_id",BIGINT),
				column("text",VARCHAR,length(255),notnull())
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PREFIX+TABLE_ANSWER_CHOICE+"-"+TABLE_MULTIPLE_CHOICE_QUESTION, TABLE_MULTIPLE_CHOICE_QUESTION, ID, TABLE_ANSWER_CHOICE, "question_id"));
		
		addForeignKey(foreignKey(FK_PREFIX+TABLE_MULTIPLE_CHOICE_QUESTION+"-"+TABLE_ANSWER_CHOICE, TABLE_ANSWER_CHOICE, ID, TABLE_MULTIPLE_CHOICE_QUESTION, "correctAnswer_id"));
		
		createTable(table(TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_MULTIPLE_CHOICE_QUESTION,
				column("MultipleChoiceQuizSection_id", BIGINT, primarykey(), notnull()),
				column("questions_id",BIGINT, notnull()),
				column("sortOrder",INTEGER,primarykey(),notnull())
		), DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_PREFIX+TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_MULTIPLE_CHOICE_QUESTION.substring(0, 5)+"-"+TABLE_MULTIPLE_CHOICE_QUIZ_SECTION, TABLE_MULTIPLE_CHOICE_QUIZ_SECTION, ID, TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_MULTIPLE_CHOICE_QUESTION, "MultipleChoiceQuizSection_id"));
		addForeignKey(foreignKey(FK_PREFIX+TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_MULTIPLE_CHOICE_QUESTION.substring(0, 5)+"-"+TABLE_MULTIPLE_CHOICE_QUESTION, TABLE_MULTIPLE_CHOICE_QUESTION, ID, TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_MULTIPLE_CHOICE_QUESTION, "questions_id"));
	}
	
	/* (non-Javadoc)
	 * @see com.eroi.migrate.Migration#down()
	 */
	@Override
	public void down() {
		
		dropTable(TABLE_MULTIPLE_CHOICE_QUIZ_SECTION_MULTIPLE_CHOICE_QUESTION);
		
		dropForeignKey(FK_PREFIX+TABLE_MULTIPLE_CHOICE_QUESTION+"-"+TABLE_ANSWER_CHOICE, TABLE_MULTIPLE_CHOICE_QUESTION);
		dropTable(TABLE_ANSWER_CHOICE);
		dropTable(TABLE_MULTIPLE_CHOICE_QUESTION);
		
		dropTable(TABLE_QUESTION);
		
		dropTable(TABLE_MULTIPLE_CHOICE_QUIZ_SECTION);
		dropTable(TABLE_QUIZ_SECTION);
		
		dropTable(TABLE_QUIZ_CONTENT);
		dropTable(TABLE_QUIZ);
		
		dropTable(TABLE_CONTENT);
		dropTable(TABLE_UNIT);
		
		executeStatement("CREATE TABLE `Quiz` ( " + 
				"  `id` bigint(20) NOT NULL, " + 
				"  `title` varchar(150) NOT NULL, " + 
				"  `description` varchar(255) DEFAULT NULL, " + 
				"  `instructions` text NOT NULL, " + 
				"  `minutesToComplete` smallint(6) DEFAULT NULL, " + 
				"  `open` bit(1) NOT NULL DEFAULT b'0', " + 
				"  `initialized` bit(1) NOT NULL DEFAULT b'0', " + 
				"  `allowAnonymousAnswers` bit(1) NOT NULL DEFAULT b'0', " + 
				"  PRIMARY KEY (`id`), " + 
				"  CONSTRAINT `FK:Quiz-Resource` FOREIGN KEY (`id`) REFERENCES `Resource` (`id`) ON DELETE CASCADE ON UPDATE CASCADE " + 
				") ENGINE=InnoDB DEFAULT CHARSET=utf8; ");
		executeStatement("CREATE TABLE `QuestionsSection` ( " + 
				"  `id` bigint(20) NOT NULL AUTO_INCREMENT, " + 
				"  `title` varchar(150) NOT NULL, " + 
				"  `instructions` text NOT NULL, " + 
				"  `defaultQuestionsQuantity` smallint(6) NOT NULL DEFAULT '10', " + 
				"  `randomSort` bit(1) NOT NULL DEFAULT b'0', " + 
				"  `sortOrder` smallint(6) NOT NULL, " + 
				"  `quiz_id` bigint(20) NOT NULL, " + 
				"  PRIMARY KEY (`id`), " + 
				"  KEY `FK:Quiz-QuestionsSection` (`quiz_id`), " + 
				"  CONSTRAINT `FK:Quiz-QuestionsSection` FOREIGN KEY (`quiz_id`) REFERENCES `Quiz` (`id`) ON DELETE CASCADE ON UPDATE CASCADE " + 
				") ENGINE=InnoDB DEFAULT CHARSET=utf8; ");
		executeStatement("CREATE TABLE `MultipleChoiceQuestionsSection` ( " + 
				"  `id` bigint(20) NOT NULL, " + 
				"  `defaultAlternativesQuantity` tinyint(4) NOT NULL DEFAULT '5', " + 
				"  PRIMARY KEY (`id`), " + 
				"  CONSTRAINT `FK:MultipleChoiceQuestionsSection-QuestionsSection` FOREIGN KEY (`id`) REFERENCES `QuestionsSection` (`id`) ON DELETE CASCADE ON UPDATE CASCADE " + 
				") ENGINE=InnoDB DEFAULT CHARSET=utf8; ");
		executeStatement("CREATE TABLE `Question` ( " + 
				"  `id` bigint(20) NOT NULL AUTO_INCREMENT, " + 
				"  `container_id` bigint(20) NOT NULL, " + 
				"  PRIMARY KEY (`id`), " + 
				"  KEY `FK:Question-SimpleTextEmbeddedResourceContainer` (`container_id`), " + 
				"  CONSTRAINT `FK:Question-SimpleTextEmbeddedResourceContainer` FOREIGN KEY (`container_id`) REFERENCES `SimpleTextEmbeddedResourceContainer` (`id`) ON UPDATE CASCADE " + 
				") ENGINE=InnoDB DEFAULT CHARSET=utf8; ");
		executeStatement("CREATE TABLE `MultipleChoiceQuestion` ( " + 
				"  `id` bigint(20) NOT NULL, " + 
				"  `correctAnswer_id` bigint(20) NOT NULL, " + 
				"  `sortOrder` smallint(6) NOT NULL, " + 
				"  `multipleChoiceQuestionsSection_id` bigint(20) NOT NULL, " + 
				"  PRIMARY KEY (`id`), " + 
				"  KEY `FK:MultipleChoiceQuestion-MultipleChoiceQuestionsSection` (`multipleChoiceQuestionsSection_id`), " + 
				"  CONSTRAINT `FK:MultipleChoiceQuestion-MultipleChoiceQuestionsSection` FOREIGN KEY (`multipleChoiceQuestionsSection_id`) REFERENCES `MultipleChoiceQuestionsSection` (`id`) ON DELETE CASCADE ON UPDATE CASCADE, " + 
				"  CONSTRAINT `FK:Question-MultipleChoiceQuestion` FOREIGN KEY (`id`) REFERENCES `Question` (`id`) ON DELETE CASCADE ON UPDATE CASCADE " + 
				") ENGINE=InnoDB DEFAULT CHARSET=utf8; ");
		executeStatement("CREATE TABLE `AnswerChoice` ( " + 
				"  `id` bigint(20) NOT NULL AUTO_INCREMENT, " + 
				"  `text` text NOT NULL, " + 
				"  `question_id` bigint(20) DEFAULT NULL, " + 
				"  PRIMARY KEY (`id`), " + 
				"  KEY `FK:Question-AnswerChoice` (`question_id`), " + 
				"  CONSTRAINT `FK:Question-AnswerChoice` FOREIGN KEY (`question_id`) REFERENCES `MultipleChoiceQuestion` (`id`) ON DELETE CASCADE ON UPDATE CASCADE " + 
				") ENGINE=InnoDB DEFAULT CHARSET=utf8; ");
	}

}
