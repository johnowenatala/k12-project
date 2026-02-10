/**
 * $Id: Migration_38.java 3226 2011-10-25 20:54:33Z john $
 */
package cl.k12.migrations_dev;

import static cl.k12.migrations_dev.Migration_7.COLUMN_ANONYMOUS_USER_ID;
import static cl.k12.migrations_dev.Migration_7.TABLE_ANONYMOUS_USER;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import cl.k12.migrations.TransactionalK12Migration;

import com.mysql.jdbc.Statement;

/**
 * @author john
 * Migracion de una via que unifica usuarios y anonimos en una unica entidad: persona.
 */
public class Migration_38 extends TransactionalK12Migration {

	static final String COLUMN_SPAM = "spam";
	static final String COLUMN_AUTHOR_ID = "author_id";
	static final String COLUMN_BODY = "body";
	static final String COLUMN_CLEAN_BODY = "cleanBody";
	static final String COLUMN_CONTAINER_ID = "container_id";
	static final String COLUMN_ALLOW_ANONYMOUS = "allowAnonymous";
	static final String COLUMN_SHOW_COMMENTS = "showComments";
	static final String COLUMN_ACTIVE = "active";
	static final String COLUMN_TARGET_TYPE = "targetType";
	static final String COLUMN_TARGET_ID = "targetId";
	static final String COLUMN_USER_ID = "user_id";
	
	static final String TABLE_PERSON = "Person";
	static final String TABLE_COMMENT = "Comment";
	static final String TABLE_COMMENTS = "Comments";
	static final String TABLE_COMMENTS_CONTAINER = "CommentsContainer";
	static final String TABLE_OLD_COMMENT = "Comment_old";
	static final String TABLE_OLD_COMMENTS = "Comments_old";
	static final String TABLE_COMMENTS_COMMENT = "Comments_Comment";
	
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realUp()
	 */
	@Override
	public void realUp() throws Exception {
//		if (1 != 2) {
//			return;
//		}
		// agrega tabla person
		createTable(table(
					TABLE_PERSON,
					column(ID, BIGINT, notnull(),autoincrement(),primarykey()),
					column(COLUMN_ANONYMOUS_USER_ID, BIGINT),
					column(COLUMN_USER_ID, INTEGER)
				), 
				DEFAULT_TABLE_OPTIONS);
		fk(TABLE_PERSON, COLUMN_ANONYMOUS_USER_ID, TABLE_ANONYMOUS_USER, ID);
		fk(TABLE_PERSON, COLUMN_USER_ID, "User", ID);
		
		//agregar una persona por usuario
		executeStatement("INSERT INTO `"+TABLE_PERSON+"`(`"+COLUMN_ANONYMOUS_USER_ID+"`,`"+COLUMN_USER_ID+"`) SELECT NULL,id FROM `User`");
		
		//algunos parches previos
		//creamos comments para newsposts con comentarios desabilitados
		executeStatement("INSERT INTO `"+TABLE_COMMENTS+"`(`forType`,`forId`,`active`,`showComments`) " +
				"SELECT 'cl.k12.news.entities.NewsPost', np.id, b'1', n.`supportComments` " +
				"FROM NewsPost np, News n WHERE np.`newsParent_id` = n.`id` AND n.`supportComments` = b'0' AND np.id NOT IN ( " +
				"SELECT cs.`forId` FROM `"+TABLE_COMMENTS+"` cs WHERE cs.`forType` = 'cl.k12.news.entities.NewsPost')");
		//lo mismo para photoalbum image data
		executeStatement("INSERT INTO `"+TABLE_COMMENTS+"`(`forType`,`forId`,`active`,`showComments`) " +
				"SELECT 'cl.k12.photoalbum.entities.PhotoAlbumImageData', paid.`imagesData_id`, b'1', pa.`supportComments` " +
				"FROM PhotoAlbum_PhotoAlbumImageData paid, PhotoAlbum pa WHERE paid.`PhotoAlbum_id` = pa.`id` AND pa.`supportComments` = b'0' AND paid.`imagesData_id` NOT IN ( " +
				"SELECT cs.`forId` FROM `"+TABLE_COMMENTS+"` cs WHERE cs.`forType` = 'cl.k12.photoalbum.entities.PhotoAlbumImageData')");
		
		
		// cambia tabla Comments y Comment
		
		renameTable(TABLE_COMMENTS, TABLE_OLD_COMMENTS);
		renameTable(TABLE_COMMENT,TABLE_OLD_COMMENT);
		
		//creamos tabla ex-Comments
		createTable(table(
					TABLE_COMMENTS_CONTAINER,
					column(ID, BIGINT, notnull(),autoincrement(),primarykey()),
					column(COLUMN_TARGET_TYPE,VARCHAR,length(255),notnull()),
					column(COLUMN_TARGET_ID,BIGINT,notnull()),
					column(COLUMN_ACTIVE,BIT,notnull()),
					column(COLUMN_SHOW_COMMENTS,BIT,notnull()),
					column(COLUMN_ALLOW_ANONYMOUS,BIT,notnull())
				),
				DEFAULT_TABLE_OPTIONS);
		addIndex(uniqueIndex("unique_target", TABLE_COMMENTS_CONTAINER, COLUMN_TARGET_ID,COLUMN_TARGET_TYPE));
		
		//traemos los datos antiguos de Comments
		executeStatement("INSERT INTO `"+TABLE_COMMENTS_CONTAINER+"`(`"+COLUMN_TARGET_TYPE+"`,`"+COLUMN_TARGET_ID+"`,`"+COLUMN_ACTIVE+"`,`"+COLUMN_SHOW_COMMENTS+"`,`"+COLUMN_ALLOW_ANONYMOUS+"`) " +
				"SELECT `forType`, `forId`, `active`, `showComments`, b'0' FROM `"+TABLE_OLD_COMMENTS+"`");
		
		//Datos especificos!
		//primero, NewsPost
		//actualizamos showComments y allowAnonymous
		executeStatement("UPDATE `"+TABLE_COMMENTS_CONTAINER+"` cs, NewsPost np, News n " +
				"SET cs.`"+COLUMN_SHOW_COMMENTS+"` = n.`supportComments`, cs.`"+COLUMN_ALLOW_ANONYMOUS+"` = n.`supportAnonymousComments` " +
				"WHERE cs.`"+COLUMN_TARGET_TYPE+"` = 'cl.k12.news.entities.NewsPost' AND cs.`"+COLUMN_TARGET_ID+"` = np.`id` AND np.`newsParent_id` = n.`id`");
		
		//ahora equivalente para PhotoAlbum image data
		executeStatement("UPDATE `"+TABLE_COMMENTS_CONTAINER+"` cs, PhotoAlbum_PhotoAlbumImageData paid, PhotoAlbum pa " +
				"SET cs.`"+COLUMN_SHOW_COMMENTS+"` = pa.`supportComments`, cs.`"+COLUMN_ALLOW_ANONYMOUS+"` = pa.`supportAnonymousComments` " +
				"WHERE cs.`"+COLUMN_TARGET_TYPE+"` = 'cl.k12.photoalbum.entities.PhotoAlbumImageData' AND cs.`"+COLUMN_TARGET_ID+"` = paid.`imagesData_id` AND paid.`PhotoAlbum_id` = pa.`id`");
		
		//creamos Comment
		createTable(table(
					TABLE_COMMENT,
					column(ID, BIGINT, notnull(),autoincrement(),primarykey()),
					column(COLUMN_CONTAINER_ID,BIGINT,notnull()),
					column(COLUMN_BODY,VARCHAR,length(5000),notnull()),
					column(COLUMN_CLEAN_BODY,VARCHAR,length(5500)),
					column(COLUMN_AUTHOR_ID,BIGINT,notnull()),
					column(COLUMN_SPAM,BIT),
					column("userAgent",VARCHAR,length(255)),
					column("userIp",VARCHAR,length(40)),
					column("referer",VARCHAR,length(255)),
					timestampEntityCreatedAt(),
					timestampEntityUpdatedAt()
				), DEFAULT_TABLE_OPTIONS);
		fk(TABLE_COMMENT,COLUMN_CONTAINER_ID,TABLE_COMMENTS_CONTAINER,ID);
		fk(TABLE_COMMENT,COLUMN_AUTHOR_ID,TABLE_PERSON,ID);
		
		//ahora traeremos datos antiguos de Comment
		//primero, creamos un AnonymousUser que representa al usuario anónimo genérico
		long anonId = insertAndGetId("INSERT INTO AnonymousUser(`emailAddress`,`name`) VALUES ('no especificado','Anónimo')");
		//y su person
		long anonPersonId = insertAndGetId("INSERT INTO `"+TABLE_PERSON+"` (`"+COLUMN_ANONYMOUS_USER_ID+"`,`"+COLUMN_USER_ID+"`) VALUES ("+anonId+",NULL)");
		
		//y ahora traemos los datos
		/*
		INSERT INTO `Comment`(`container_id`,`body`,`author_id`,`spam`,`createdAt`,`updatedAt`) 
		SELECT cs.id AS `container_id`, c.text AS `body`, IF(p.id IS NOT NULL, p.`id`, -1) AS `author_id`, NULL AS `spam`, c.`postedDate` AS `createdAt`, c.`postedDate` AS `updatedAt`
		FROM CommentsContainer cs, Comments_Comment cc, Comment_old c LEFT JOIN `Person` AS p ON(c.`author_id` = p.`user_id`)
		WHERE cs.`targetId` = cc.`Comments_forId` AND cs.`targetType` = cc.`Comments_forType` AND cc.`comments_id` = c.`id`;
		 */
		executeStatement("INSERT INTO `"+TABLE_COMMENT+"`(`"+COLUMN_CONTAINER_ID+"`,`"+COLUMN_BODY+"`,`"+COLUMN_CLEAN_BODY+"`,`"+COLUMN_AUTHOR_ID+"`,`"+COLUMN_SPAM+"`,`"+COLUMN_CREATED_AT+"`,`"+COLUMN_UPDATED_AT+"`)  " +
				"SELECT cs.id AS `container_id`, REPLACE(REPLACE(REPLACE(c.text,'&lt;','<'),'&gt;','>'),'<br/>','\n') as `body`, c.text AS `clenbody`, IF(p.id IS NOT NULL, p.`id`, "+anonPersonId+") AS `author_id`, NULL AS `spam`, c.`postedDate` AS `createdAt`, NULL " +
				"FROM "+TABLE_COMMENTS_CONTAINER+" cs, "+TABLE_COMMENTS_COMMENT+" cc, "+TABLE_OLD_COMMENT+" c LEFT JOIN `"+TABLE_PERSON+"` AS p ON(c.`author_id` = p.`user_id`) " +
				"WHERE cs.`"+COLUMN_TARGET_ID+"` = cc.`Comments_forId` AND cs.`"+COLUMN_TARGET_TYPE+"` = cc.`Comments_forType` AND cc.`comments_id` = c.`id`");

		//finalmente eliminamos las tablas temporales y sobrantes
		dropTable(TABLE_COMMENTS_COMMENT);
		dropTable(TABLE_OLD_COMMENT);
		dropTable(TABLE_OLD_COMMENTS);
		
		/*
		 * Cosas que deben ser probadas
		 * A continuación está todo el SQL para las pruebas.
		 * Para usar, primero quitar comentario java //, luego
		 * des-identar, copiar y pegar en programa de interfaz
		 * de MySQL favorito.
		 */


//		/* plan de pruebas */
//		-- consultas que obtuvieron los datos para las pruebas
//		SELECT * FROM `Comments` c WHERE -- c.forType = 'cl.k12.news.entities.NewsPost' AND
//		c.active = b'1' AND (
//		SELECT COUNT(*) FROM `Comment` c0 WHERE c0.`container_forId` = c.`forId` AND c0.`container_forType` = c.`forType`
//		) = 0 ORDER BY RAND() LIMIT 0,10;
//
//		SELECT * FROM `Comments` WHERE (forId,forType) IN (
//		(1006,'cl.k12.photoalbum.entities.PhotoAlbumImageData'),
//		(11839,'cl.k12.photoalbum.entities.PhotoAlbumImageData'),
//		(2533,'cl.k12.photoalbum.entities.PhotoAlbumImageData'), 
//		(1858,'cl.k12.news.entities.NewsPost'),
//		(1217,'cl.k12.news.entities.NewsPost'), 
//		(16996,'cl.k12.photoalbum.entities.PhotoAlbumImageData')); 
//		SELECT `id`,`container_forId`, `container_forType`, `postedDate`, `publishedDate`, `author_id`, `text`  FROM k12bd.`Comment` WHERE (container_forId,container_forType) IN (
//		-- (1006,'cl.k12.photoalbum.entities.PhotoAlbumImageData'),
//		-- (11839,'cl.k12.photoalbum.entities.PhotoAlbumImageData'),
//		(2533,'cl.k12.photoalbum.entities.PhotoAlbumImageData'), 
//		-- (1858,'cl.k12.news.entities.NewsPost'),
//		-- (1217,'cl.k12.news.entities.NewsPost'),
//		(16996,'cl.k12.photoalbum.entities.PhotoAlbumImageData')
//		);
//		SELECT DISTINCT jt.`imagesData_id` FROM PhotoAlbum pa, PhotoAlbum_PhotoAlbumImageData jt
//		WHERE pa.`id` = jt.`PhotoAlbum_id`
//		AND pa.`supportAnonymousComments` = b'1'
//		ORDER BY RAND();
//
//		SELECT * FROM NewsPost np, News n 
//		WHERE np.`newsParent_id` = n.`id` 
//		AND n.`supportAnonymousComments` = b'1'
//		ORDER BY RAND();
//
//		SELECT * FROM PhotoAlbum pa, PhotoAlbum_PhotoAlbumImageData jt
//		WHERE pa.`id` = jt.`PhotoAlbum_id`
//		AND jt.`imagesData_id` IN (1006,11839,2533,16996);
//		SELECT * FROM News n, NewsPost np
//		WHERE n.id = np.`newsParent_id`
//		AND np.`id` IN (1858,1217);
//		-- los datos
//		/*
//		comments
//		`Comments`(`forId`,`forType`,`active`,`showComments`)
//		('1006','cl.k12.photoalbum.entities.PhotoAlbumImageData',b'0',b'1')
//		('11839','cl.k12.photoalbum.entities.PhotoAlbumImageData',b'1',b'1')
//		('2533','cl.k12.photoalbum.entities.PhotoAlbumImageData',b'1',b'1')
//		('1858','cl.k12.news.entities.NewsPost',b'0',b'1')
//		('1217','cl.k12.news.entities.NewsPost',b'1',b'1')
//		-- vacia
//		('16996','cl.k12.photoalbum.entities.PhotoAlbumImageData',b'1',b'1')
//
//		`Comment` (`id`,`container_forId`, `container_forType`, `postedDate`, `publishedDate`, `author_id`, `text`) 
//
//		'229','1006','cl.k12.photoalbum.entities.PhotoAlbumImageData','2009-10-02 16:44:57','2009-10-02 16:44:57',NULL,'hay xikillas que se ven hermosa las amoo? cabras laa duriita?  Las Perversas Lok4s Mas Ke Una Amistad Una hermandad?<br/> Atte:<br/>La Vanessa Antii Jilas*?'
//		'280','1006','cl.k12.photoalbum.entities.PhotoAlbumImageData','2009-11-12 16:16:42','2009-11-12 16:16:42',NULL,'xuxa que ordinaria la muralla de mi ex sala...que ha pasado en el cervantes?...<br/><br/>generación del 98\''
//		'283','1006','cl.k12.photoalbum.entities.PhotoAlbumImageData','2009-11-15 19:52:47','2009-11-15 19:52:47',NULL,'viejos tiempos wn la cago mis patita q flacas kjsi xd<br/>elitha dai las amo a las otras no kjaksksa puras trisioneras kjkjjn<br/><br/>atte marcela trujillo venegas <br/>1-c<br/>q linda era la amistad de antes ahora por los caguines se acabo <br/>atte marcelokaa !'
//		'315','1006','cl.k12.photoalbum.entities.PhotoAlbumImageData','2009-12-09 17:26:47','2009-12-09 17:26:47',NULL,'kajkajsk comentarios comentarias <br/>por la espalda no mas :D akjsaskjkasj<br/>cona eli las quero<br/>atte:<br/>la wawyta:D'
//		'337','1006','cl.k12.photoalbum.entities.PhotoAlbumImageData','2010-01-27 14:41:48','2010-01-27 14:41:48',NULL,'el cervantes ahora es una mierda<br/>lleno de  flaytes y pelas por do quien <br/>jajajaja puros jiles '
//		'393','1006','cl.k12.photoalbum.entities.PhotoAlbumImageData','2010-04-12 12:51:27','2010-04-12 12:51:27',NULL,'sali del cervantes en el año 90 y ya estaba charcha la cosa, pero ahora parece un colegio del bronx, flaite al maximo y las  minas puros water.-'
//		'436','1006','cl.k12.photoalbum.entities.PhotoAlbumImageData','2010-04-22 12:30:23','2010-04-22 12:30:23',NULL,':O pelas culias wenas pal kopii  las amoo amigasss<br/>sobree too a la nicol :D'
//
//		'646','11839','cl.k12.photoalbum.entities.PhotoAlbumImageData','2010-11-07 15:21:59','2010-11-07 15:21:59','2075','que lindo mi pingüinito'
//
//		'187','2533','cl.k12.photoalbum.entities.PhotoAlbumImageData','2009-08-26 22:27:57','2009-08-26 22:27:57',NULL,'Campeonato de BabyFutbol 2008'
//
//		'602','1858','cl.k12.news.entities.NewsPost','2010-10-07 20:43:48','2010-10-07 20:43:48','1987','Excelente...'
//
//		'503','1217','cl.k12.news.entities.NewsPost','2010-05-29 00:57:32','2010-05-29 00:57:32','539','Lo que yo hice fue hacer, primero, una lista de invitados, con las direcciones que ya tenía. De los que no tenía, busqué el dato de contacto más útil (por ejemplo, a mis tías el teléfono, a mis amigos el mail). Una vez que decidí cual era la mejor manera de comunicarme con cada persona, les escribí un mail masivo, o los llamé preguntando por las direcciones.<br/>Además, había algunas invitaciones que me interesaba entregar personalmente, pero esas eran la minoría.'
//
//		-- `supportAnonymousComments`, `supportComments`
//		(1006,'cl.k12.photoalbum.entities.PhotoAlbumImageData'), -- 0,0
//		(11839,'cl.k12.photoalbum.entities.PhotoAlbumImageData'), -- 0,1
//		(2533,'cl.k12.photoalbum.entities.PhotoAlbumImageData'), -- 1,1
//		(1858,'cl.k12.news.entities.NewsPost'), -- 0,0
//		(1217,'cl.k12.news.entities.NewsPost'), -- 0,1
//		(16996,'cl.k12.photoalbum.entities.PhotoAlbumImageData') -- 0,1
//		*/
//
//		-- y las pruebas
//
//		/* 1.- chequear que los grupos de comentarios tienen los mismos comentarios asociados */
//		-- busquemos los grupos en la nueva tabla
//		-- y ahora veamos sus comentarios:
//		SELECT SUBSTRING_INDEX(cc.`targetType`,'.',-1) AS targetType, cc.targetId, c.author_id, c.`createdAt`, SUBSTRING(c.`body`,1,40) AS body2 
//		FROM CommentsContainer cc LEFT JOIN k12bd.`Comment` c ON (c.container_id = cc.`id`)
//		WHERE  (targetId,targetType) IN (
//		(1006,'cl.k12.photoalbum.entities.PhotoAlbumImageData'),
//		(11839,'cl.k12.photoalbum.entities.PhotoAlbumImageData'),
//		(2533,'cl.k12.photoalbum.entities.PhotoAlbumImageData'), 
//		(1858,'cl.k12.news.entities.NewsPost'),
//		(1217,'cl.k12.news.entities.NewsPost'), 
//		(16996,'cl.k12.photoalbum.entities.PhotoAlbumImageData'));
//
//		/* 1.1.- chequear que los comments vacios sigan vacios */
//
//		/* 2.- chequear que los comentarios sigan asociados con los mismos usuarios */
//		-- 539 -> 2112
//		-- 1987 -> 196
//		-- 2075 -> 849
//		-- NULL -> 4096
//		SELECT * FROM Person WHERE id IN (196,849,2112,4096);
//		/* 2.1. chequear que los comentarios con usuarios null sigan sin estar asociados a un usuario */
//		SELECT * FROM AnonymousUser WHERE id = 368;
//		/* 2.2. chequear que los comentarios con usuarios null ahora esten asociados a una misma person 
//			(la que representa a los antiguos anonimos) */
//		/* 3.- chequear que los contenedores de comentarios digan lo mismo que sus respectivos photoalbum o news 
//			sobre si soportan comentarios y usuarios anonimos */
//		SELECT SUBSTRING_INDEX(cc.`targetType`,'.',-1) AS targetType, cc.targetId, cc.`active`, cc.`showComments`, cc.`allowAnonymous`
//		FROM CommentsContainer cc
//		WHERE  (targetId,targetType) IN (
//		(1006,'cl.k12.photoalbum.entities.PhotoAlbumImageData'),
//		(11839,'cl.k12.photoalbum.entities.PhotoAlbumImageData'),
//		(2533,'cl.k12.photoalbum.entities.PhotoAlbumImageData'), 
//		(1858,'cl.k12.news.entities.NewsPost'),
//		(1217,'cl.k12.news.entities.NewsPost'), 
//		(807,'cl.k12.news.entities.NewsPost'), -- este debiera tener allowAnonymous = b'1'
//		(16996,'cl.k12.photoalbum.entities.PhotoAlbumImageData'));
//
//		SELECT SUBSTRING_INDEX(cc.`targetType`,'.',-1) AS targetType, cc.targetId, cc.`active`, cc.`showComments`, cc.`allowAnonymous`
//		FROM CommentsContainer cc
//		WHERE cc.active != cc.showComments;

	}

	private long insertAndGetId(String sql) throws SQLException {
		PreparedStatement st = conn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
		st.execute();
		ResultSet resultSet = st.getGeneratedKeys();

		if (resultSet != null && resultSet.next()) {
			return resultSet.getLong(1);
		}

		return -1;
	}
	
	
	/* (non-Javadoc)
	 * @see cl.k12.migrations.TransactionalK12Migration#realDown()
	 */
	@Override
	public void realDown() throws Exception {
		downNotSupported();
	}

}
