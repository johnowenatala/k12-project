INSERT INTO Menu (id) VALUES
	(1)
;
INSERT INTO MenuItem (id,externalURL,name,resourceId,sortOrder,container) VALUES 
	(1,NULL,'Programa Educativo',17,2,false),
	(2,NULL,'Institucional',NULL,1,true),
	(3,NULL,'Nuestra Institución',15,1,false),
	(4,NULL,'Ubicación',23,2,false),
	(5,NULL,'Reglamento Interno',16,3,false),
	(19,NULL,'Admisión 2009',NULL,4,true),
	(20,NULL,'Matrículas',27,1,false),
	(21,NULL,'Examen de admisión',26,2,false),
	(22,NULL,'Listas de materiales',28,3,false)
;
INSERT INTO Menu_MenuItem (Menu_id,menuItems_id) VALUES
	(1,1),
	(1,2),
	(1,5),
	(1,19)
;
INSERT INTO MenuItem_MenuItem (MenuItem_id,menuItems_id) VALUES
	(2,3),
	(2,4),
	(19,20),
	(19,21),
	(19,22)
;

INSERT INTO Skin (id) VALUES 
	(1)
;
INSERT INTO SiteConfiguration (id,skin_id,mainMenu_id) VALUES 
	(1,1,1)
;

INSERT INTO SkinParams (skin_id, paramKey, paramValue)  VALUES
	(1,"backgroundColor","red")
;
/*INSERT INTO ResourceTemplate (id, content, name, generatedAsset_id)  VALUES 
	(1,null,"name",1)
;*/
INSERT INTO GeneratedAsset (id, path, defaultAsset, defaultAssetSource)  VALUES 
	(1,"css/skin.css","css/skin.css", "CONTEXT")
;

/*INSERT INTO Skin_GeneratedAsset (skin_id, lastModified, resourceTemplate_id, generatedAsset_id)  VALUES

;*/

INSERT INTO Site (id, name, currentConfiguration_id, googleAnalyticsTrackingCode)  VALUES
	(1,'Desa-1',1,'UA-XXXXXXX-X')
;
UPDATE SiteConfiguration SET site_id = 1 WHERE id = 1;

INSERT INTO SiteHostname (Site_id, hostname, siteHostnameIndex) VALUES
	(1,'colegio1.k12.cl',0),
	(1,'localhost',1),
	(1,'ruby.ing.puc.cl',2),
	(1,'ajax.ing.puc.cl',3),
	(1,'john83305.homedns.org',4),
	(1,'colegiodemo.k12.cl',5),
	(1,'192.168.10.217',6),
	(1,'neruda.k12.cl',7),
	(1,'neruda.ing.puc.cl',8),
	(1,'raullocal',9),
	(1,'nicanor',10)
;


INSERT INTO ResourceType (id, name, version) VALUES
	(1, 'Folder', 1),
	(2, 'Document', 1),
	(3, 'File', 1),
	(6, 'PhotoAlbum', 1),
	(7, 'News', 1)
;
/*
INSERT INTO EmbeddedResourceType (id, name, version) VALUES
	(1, 'Image', 1)
;
*/

INSERT INTO SiteResourceType (site, active, resourceType) VALUES
	(1, true, 1),
	(1, true, 2),
	(1, true, 3),
	(1, true, 6),
	(1, true, 7)
;


INSERT INTO ExtensionHeader (id, extension, name, version) VALUES
	(1,'ResourceExtension' , 'FolderExtension', 1),
	(2,'ResourceExtension' , 'DocumentExtension', 1),
	(3,'ResourceExtension' , 'FileExtension', 1),
	(4,'EmbeddedResourceExtension' , 'EmbeddedFileExtension', 1),
	(5,'ResourceExtension' , 'PhotoAlbumExtension', 1),
	(6,'ResourceExtension' , 'NewsExtension', 1)
;

INSERT INTO Site_ExtensionHeader (Site_id, availableExtensions_id) VALUES
	(1, 1),
	(1, 2),
	(1, 3),
	(1, 4),
	(1, 5),
	(1, 6)
;
/*
INSERT INTO SiteFriend(site, trustedSite, friendSite) VALUES 
;
*/

INSERT INTO `Group` (id, name, site_id, joinPolicy, system) VALUES 
	(1, 'Administradores',1,2,true),
	(2, 'Moderadores',1,2,true),
	(3, 'Moderados',1,2,true),
	(4, 'k12',1, 0, false)
;

UPDATE Site SET adminGroup_id = 1, moderatorGroup_id = 2, moderatedGroup_id = 3 WHERE id = 1;

INSERT INTO UserData(id, rut, birthday, firstName, lastName, secondLastName) VALUES
	(1,'15.427.850-8','1983-05-30','John','Owen','Atala'),
	(2,'15.367.791-3','1983-01-26','Raúl','Montes','Troncoso'),
	(3,'14.128.141-0','1981-08-13','Rodrigo','Álvarez','Suárez'),
	(4,'7.086.221-2','1956-01-28','Jaime','Navón','Cohen'),
	(5,NULL,NULL,'Pablo','Quiroz',''),
	(6,NULL,NULL,'Alejandro','Guillén','')
;

INSERT INTO k12bd.User (id, active, displayName, email, username, site_id, userData_id, password) VALUES
	(1,1,'Ion','john@k12.cl','john',1,1,'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'),
	(2,1,'Raúl','raul@k12.cl','raul',1,2,'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'),
	(3,1,'Rodrigo','rodrigo@k12.cl','rodrigo',1,3,'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'),
	(4,1,'Jaime','jnavon@gmail.com','jnavon',1,4,'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'),
	(5,1,'Pablo','pablo.quiroz@k12.cl','pablo',1,5,'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92'),
	(6,1,'Alejandro','aguillen7@gmail.com','alejandro',1,6,'8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92')
;

INSERT INTO Group_User (users_id, groups_id) VALUES
	(1,1),
	(2,1),
	(3,3),
	(4,2),
	(5,1)
;

/*
 * 0, 1 o 4 (NONE, VIEW, VIEW_AND_EDIT)
 */
INSERT INTO ResourcePermission (id,  everyoneAccess, usersAccess, owner_id) VALUES
	(1,1,1,2),
	(2,1,1,2),
	(3,1,1,2)
;

INSERT INTO Resource (id,createdAt,name,publishedDate,lastModified,type_id,site_id,permission_id,dirty) VALUES
	(1 ,NOW(),'__root__'  ,NOW(),NOW(),1,1,1,false),
	(2 ,NOW(),'.Trash',NOW(),NOW(),1,1,2,false)
;
INSERT INTO Folder (id)
	SELECT id FROM Resource WHERE type_id = 1 AND id NOT IN (SELECT id FROM Folder)
;
UPDATE Resource SET parent_id = id WHERE id = 1;
UPDATE Resource SET parent_id = id WHERE id = 2;

UPDATE Site SET rootFolder_id = 1, trashFolder_id = 2  WHERE id = 1;

INSERT INTO Resource (id, createdAt, lastModified, name, publishedDate, parent_id, site_id, type_id,permission_id,dirty) VALUES
	(3,NOW(),NOW(),'bienvenida',NOW(),1,1,2,3,false)
;
INSERT INTO Document(id) VALUES
	(3)
;
INSERT INTO ResourceIndex (ancestor_id, resource_id) VALUES
	(1 ,3)
;

INSERT INTO VersionedResourceData (id,size) VALUES
	(1,19),
	(2,19)
;
INSERT INTO EmbeddedResourceContainer (id) VALUES
	(1),
	(2)
;
INSERT INTO SimpleTextEmbeddedResourceContainer (id, text) VALUES
	(1,'<h1>Bienvenido</h1>'),
	(2,'<h1>Bienvenido</h1>')
;
INSERT INTO VersionedDocumentData (id,title,container_id) VALUES
	(1,'Bienvenido al Sitio de Prueba',1),
	(2,'Bienvenido al Sitio de Prueba',2)
;
INSERT INTO VersionedResourceDataIndex (version, resource_id, versionedResourceData_id) VALUES
	(2,3,1),
	(0,3,2)
;

UPDATE SiteConfiguration SET indexResource_id = 3 WHERE site_id = 1; 

-- break;

INSERT INTO Resource (id,createdAt,publishedDate,lastModified,type_id,site_id,parent_id, name) VALUES
	(13,NOW(),NOW(),NOW(),1,1,1 ,'etc'),
	(14,NOW(),NOW(),NOW(),1,1,1 ,'var'),
	(15,NOW(),NOW(),NOW(),1,1,1 ,'home'),
	(16,NOW(),NOW(),NOW(),2,1,1 ,'helloWorld.txt')
;
INSERT INTO Folder (id)
	SELECT id FROM Resource WHERE type_id = 1 AND id NOT IN (SELECT id FROM Folder)
;
INSERT INTO Resource (id,createdAt,publishedDate,lastModified,type_id,site_id,parent_id, name) VALUES
	(17,NOW(),NOW(),NOW(),1,1,15,'k12'),
	(18,NOW(),NOW(),NOW(),1,1,15,'cvsroot'),
	(19,NOW(),NOW(),NOW(),1,1,14,'www')
;
INSERT INTO Folder (id)
	SELECT id FROM Resource WHERE type_id = 1 AND id NOT IN (SELECT id FROM Folder)
;
INSERT INTO Resource (id,createdAt,publishedDate,lastModified,type_id,site_id,parent_id, name) VALUES
	(20,NOW(),NOW(),NOW(),2,1,17,'whyk12rulz.html'),
	(21,NOW(),NOW(),NOW(),3,1,17,'bla.txt'),
	(22,NOW(),NOW(),NOW(),5,1,17,'bla.png')
;
INSERT INTO Folder (id)
	SELECT id FROM Resource WHERE type_id = 1 AND id NOT IN (SELECT id FROM Folder)
;
INSERT INTO Document (id) VALUES
	(16),
	(20)
;

INSERT INTO File (id) VALUES
	(21),
	(22)
;

INSERT INTO VersionedResourceData (id,size) VALUES
	(1,100),
	(2,100),
	(3,100),
	(4,100),
	(5,100),
	(6,100)
;
INSERT INTO VersionedDocumentData (id,title,body) VALUES
	(1,'Hello World1!',"<h1>Hello World</h1>"),
	(2,'Hello World2!',"Under construction..."),
	(3,'Hello World3!',"<h1>Hello World 2.0</h1><p><strong>Lorem ipsum dolor sit amet</strong>, consectetuer adipiscing elit. </p>"),
	(4,'Why K12 Rulz so much?1',"<p><strong>Lorem ipsum dolor sit amet</strong>, consectetuer adipiscing elit. Vestibulum id libero. Nullam congue ante sit amet risus. Ut tincidunt varius. </p>"),
	(5,'Why K12 Rulz so much?2',"<p><strong>Lorem ipsum dolor sit amet</strong>, consectetuer adipiscing elit. Vestibulum id libero. Nullam congue ante sit amet risus. Ut tincidunt varius. </p><p> Duis quis nibh. Etiam lectus. Quisque pellentesque. Mauris vestibulum nisl id turpis. Curabitur et dolor eu lacus mollis feugiat. Vivamus laoreet nibh vitae velit. Phasellus fringilla nunc at arcu. Quisque eget nisi a libero aliquam auctor. Sed eget est ac urna mollis semper. Sed mauris dui, tincidunt dictum, aliquam a, sodales at, dui. Sed interdum dolor vitae dolor. Donec id mi. Sed euismod, quam in luctus aliquet, lorem urna vestibulum sapien, at facilisis ipsum felis ultricies dui. Donec aliquam lorem ut odio. Maecenas venenatis, ligula in ultricies fermentum, purus dolor fringilla pede, sit amet placerat magna arcu sed ante.</p>"),
	(6,'Why K12 Rulz so much?3',"borre todo :(")
;

INSERT INTO VersionedResourceDataIndex (version, resource_id, versionedResourceData_id) VALUES
	(0,16,1),
	(1,16,2),
	(2,16,3),
	(0,20,4),
	(1,20,5),
	(2,20,6)
;

INSERT INTO VersionedResourceData (id,size) VALUES
	(7,100),
	(8,100),
	(9,100),
	(10,100),
	(11,100),
	(12,100)
;
INSERT INTO VersionedFileData (id,fileId) VALUES
	(7,1),
	(8,2),
	(9,3),
	(10,4),
	(11,5),
	(12,6)
;
INSERT INTO RealFile(id,contentType,owner_id) VALUES
	(1,'text/plain',21),
	(2,'text/plain',21),
	(3,'text/plain',21),
	(4,'image/png',22),
	(5,'image/png',22),
	(6,'image/png',22)
;
INSERT INTO RealFileData(id,data,name) VALUES
	(1,'mvn archetype:create -DarchetypeGroupId=org.apache.tapestry -DarchetypeArtifactId=quickstart -DarchetypeVersion=5.0.12-SNAPSHOT -DgroupId=cl.k12 -DartifactId=k12-file -DpackageName=cl.k12.file -Dversion=1.0.0-SNAPSHOT\n[','bla.txt'),
	(2,'mvn archetype:create -DarchetypeGroupId=org.apache.tapestry -DarchetypeArtifactId=quickstart -DarchetypeVersion=5.0.12-SNAPSHOT -DgroupId=cl.k12 -DartifactId=k12-file -DpackageName=cl.k12.file -Dversion=1.0.0-SNAPSHOT\n[','bla.txt'),
	(3,'mvn archetype:create -DarchetypeGroupId=org.apache.tapestry -DarchetypeArtifactId=quickstart -DarchetypeVersion=5.0.12-SNAPSHOT -DgroupId=cl.k12 -DartifactId=k12-file -DpackageName=cl.k12.file -Dversion=1.0.0-SNAPSHOT\n[','bla.txt'),
	(4,'','queso.gif'),
	(5,'','queso.gif'),
	(6,'','queso.gif')
;

INSERT INTO VersionedResourceDataIndex (version, resource_id, versionedResourceData_id) VALUES
	(0,21,7),
	(1,21,8),
	(2,21,9),
	(0,22,10),
	(1,22,11),
	(2,22,12)
;

-- INSERT INTO ResourceIndex (ancestor_id, resource_id)
-- 	SELECT id,id FROM Folder;
INSERT INTO ResourceIndex (ancestor_id, resource_id) VALUES
	(1 ,13),
	(1 ,14),
	(1 ,15),
	(1 ,16),

	(1 ,17),
	(15,17),
	(1 ,18),
	(15,18),
	(1 ,19),
	(14,19),

	(1 ,20),
	(15,20),
	(17,20),

	(1 ,21),
	(15,21),
	(17,21),

	(1 ,22),
	(15,22),
	(17,22)
;

UPDATE Configuration SET indexResource_id = 16 WHERE id = 1;
UPDATE Configuration SET indexResource_id = 2 WHERE id = 2;
UPDATE Configuration SET indexResource_id = 3 WHERE id = 3;
UPDATE Configuration SET indexResource_id = 4 WHERE id = 4;
UPDATE Configuration SET indexResource_id = 5 WHERE id = 5;
UPDATE Configuration SET indexResource_id = 6 WHERE id = 6;
