package cl.k12.migrations_dev;

import cl.k12.migrations.AbstractK12Migration;

import com.eroi.migrate.schema.CascadeRule;

public class Migration_2 extends AbstractK12Migration {
	

	private static final String DEFAULT_TABLE_OPTIONS = "ENGINE=InnoDB DEFAULT CHARSET=utf8";

	private static final String TABLE_SITE = "Site";
	static final String TABLE_SUPPORTER = "Supporter";
	private static final String TABLE_SCHOOL = "School";
	private static final String TABLE_MAIN_SITE = "MainSite";
	private static final String TABLE_SCHOOL_EDUCATION_TYPES = "SchoolEducationTypes";
//	private static final String TABLE_SITE_FRIEND = "SiteFriend";
	
	private static final String FK_SCHOOL_SITE = "FK:School-Site";
	private static final String FK_SUPPORTER_SITE = "FK:Supporter-Site";
	private static final String FK_MAIN_SITE_SITE = "FK:MainSite-Site";
	private static final String FK_SCHOOL_SUPPORTER = "FK:School-Supporter";
	private static final String FK_SCHOOL_EDUCATION_TYPES_SCHOOL = "FK:SchoolEducationTypes-School";

//	private static final Logger log = LoggerFactory.getLogger(Migration_4.class);
	
	
	@Override
	public void up() {
		
		createTable(table(TABLE_SUPPORTER,
				column("id",INTEGER,length(11),notnull(),primarykey()),
				column("rut",VARCHAR,length(13)),
				column("type",VARCHAR,length(255),notnull())
		)
		,DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_SUPPORTER_SITE, TABLE_SITE, "id", TABLE_SUPPORTER, "id",CascadeRule.CASCADE,CascadeRule.CASCADE));
		
		createTable(table(TABLE_SCHOOL,
					column("id",INTEGER,length(11),notnull(),primarykey()),
					column("supporter_id",INTEGER,length(11))
				)
				,DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_SCHOOL_SITE, TABLE_SITE, "id", TABLE_SCHOOL, "id",CascadeRule.CASCADE,CascadeRule.CASCADE));
		addForeignKey(foreignKey(FK_SCHOOL_SUPPORTER, TABLE_SUPPORTER, "id", TABLE_SCHOOL, "supporter_id"));
		
		createTable(table(TABLE_SCHOOL_EDUCATION_TYPES,
				column("School_id",INTEGER,length(11), notnull()),
				column("element",INTEGER,length(11))
				)
				,DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_SCHOOL_EDUCATION_TYPES_SCHOOL, TABLE_SCHOOL, "id", TABLE_SCHOOL_EDUCATION_TYPES, "School_id",CascadeRule.CASCADE,CascadeRule.CASCADE));
		

		createTable(table(TABLE_MAIN_SITE,
					column("id",INTEGER,length(11),notnull(),primarykey())
				)
				,DEFAULT_TABLE_OPTIONS);
		addForeignKey(foreignKey(FK_MAIN_SITE_SITE, TABLE_SITE, "id", TABLE_MAIN_SITE, "id",CascadeRule.CASCADE,CascadeRule.CASCADE));
		
		executeStatement("INSERT INTO MainSite(id) VALUES (1)");
		executeStatement("INSERT INTO Supporter(id,rut,type) VALUES (6,null,'CORPORATIVE'), (111,null,'CORPORATIVE') ");
		executeStatement("INSERT INTO Supporter(id,rut,type) VALUES (36,null,'MUNICIPAL'), (45,null,'MUNICIPAL') ");
		executeStatement("INSERT INTO School(id,supporter_id) SELECT s.id, sf.friendSite FROM Site s LEFT JOIN SiteFriend sf ON(s.id = sf.site AND sf.friendSite != 1) WHERE s.id NOT IN (1,6,36,45,111)  ORDER BY s.id ASC");
		
		dropTable("SiteFriend");
//		this.getConfiguration().getConnection().
		
	}
	
	@Override
	public void down() {
		downNotSupported();

	}
}
