/**
 * $Id: PseudoCoursePageCreator.java 2904 2011-04-06 17:46:04Z john $
 */
package cl.k12.sitecreator.pages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.InjectComponent;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.func.F;
import org.apache.tapestry5.func.Mapper;
import org.apache.tapestry5.func.Predicate;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.internal.util.CollectionFactory;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.upload.services.UploadedFile;
import org.slf4j.Logger;

import cl.k12.contactform.entities.ContactForm;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.UserSiteRelationshipType;
import cl.k12.core.model.entities.EmbeddedResourceContainer;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.SimpleTextEmbeddedResourceContainer;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.User;
import cl.k12.core.resultprocessors.RenderDecorator;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.LoginManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.document.entities.Document;
import cl.k12.document.entities.VersionedDocumentData;
import cl.k12.file.entities.File;
import cl.k12.file.entities.VersionedFileData;
import cl.k12.formbox.entities.FormBox;
import cl.k12.news.entities.News;
import cl.k12.news.entities.NewsPost;
import cl.k12.photoalbum.entities.PhotoAlbum;
import cl.k12.sitecreator.model.CourseGeneration;
import cl.k12.sitecreator.model.LinkHelper;
import cl.k12.sitecreator.model.LocalAssetUploadedFile;
import cl.k12.sitecreator.model.PasswordGenerator;
import cl.k12.sitecreator.model.PopulationException;
import cl.k12.sitecreator.services.PopulatorTemplateService;

/**
 * @author john
 *
 */
public class PseudoCoursePageCreator {


	private static final String TEMPLATE_ASSETS_PATH = "cl/k12/sitecreator/templates/courses/";
	
	private static final Map<Character,Character> usernameTranslateChars = asMap(
		'á', 'a',
		'é', 'e',
		'í', 'i',
		'ó', 'o',
		'ú', 'u',
		'ñ', 'n'
	);

	@Inject
	private SiteLoader siteLoader;
	@Inject
	private UserManager userManager;
	@Inject
	private LoginManager loginManager;
	@Inject
	private PopulatorTemplateService templateService;
	@Inject
	private AccessControlManager accessControlManager;
	

	/*
	 * Estos servicios son usados por la creacion de materiales
	 */
	@Inject
	private AssetSource assetSource;
	@Inject
	private ResourceManager resourceManager;
	@Inject
	private Configuration config;
	@Inject
	private EmbeddedResourceManager embeddedResourceManager;
	@Inject
	private HibernateSessionManager hsm;
	@Inject
	private Logger log;
	/*
	 * Hasta aqui
	 */

	@Inject
	private Block introInfoBlock;
	@Inject
	private Block confirmBlock;
	@Inject
	private Block finishBlock;
	
	@InjectComponent
	private Form introInfo;

	/*
	 * Variables locales
	 */
	@Property(write=false)
	@Persist
	private CourseGeneration courseGenerationData;
	
	@Property
	private Site site;

	@Property
	@Persist
	private User admin;
	
	private static String RAW_DATA_SEPARATOR = "|";
	
	@Property 
	private String rawdata;
	
	/*
	 * liceocervantes.k12.cl
ameneses| 2° Medio B  |Historia y geografía
  lpizarro|3° Medio A|Matemáticas
pparedes|1° Medio A| Historia y geografía  
mvaldes |4° Medio B|  Lenguaje 
solea|3° Medio B |Lenguaje
mzapata|1° Medio A |  Historia y geografía 
cabello|1° Medio A|Matemáticas
  ndiaz|  4° Medio B |Historia y geografía 
 solea  |  4° Medio B|  Lenguaje
fgutierrez|2° Medio B|Matemáticas 
asegovia| 2° Medio B  |Lenguaje
cabello|3° Medio B|Lenguaje 
mvaldes |2° Medio B|Historia y geografía
projas| 1° Medio A  |Historia y geografía
cmatus |1° Medio B|Biología
lpizarro |  1° Medio A |Lenguaje
  fgutierrez |1° Medio A|Biología 
 osantibañez  |3° Medio A |  Matemáticas
 pparedes  |  2° Medio B |  Historia y geografía 
cabello|2° Medio B|  Física

	 */
	private String uteacher;
	private String cteacher;
	
	@Property
	private String teacher;
	@Property
	private String level;
	@Property
	private String course;
	@Property
	private final Map<String,String> createdUserPasswords = new TreeMap<String, String>();

	public Object onActivate() {
		return Index.class;
	}
	
	public Object onActivate(String hostname) {
		site = siteLoader.getThisSite();
		return EventReturnConstants.BREAK;
	}
	
	public String onPassivate() {
		return getHostname();
	}

	public void onValidateFromIntroInfo() {
		try {
			if (!loginManager.privateLogin(admin.getUsername())) {
				introInfo.recordError("No pude loguearme con el usuario "+admin.getUsername());
				return;
			}
			if (!userManager.isAdmin()) {
				introInfo.recordError("No tengo un administrador (usuario: "+admin.getUsername()+")");
				return;
			}
			parseRawData();
		} catch (Exception e) {
			introInfo.recordError("Error inesperado: "+e.getMessage());
		}
	}
	
	public Object onSuccessFromIntroInfo() {
		return confirmBlock;
	}
	public Object onFailureFromIntroInfo() {
		return introInfoBlock;
	}
	
	public Object onConfirm() {
		RenderDecorator rd = new RenderDecorator(finishBlock);
		try {
			if (!loginManager.privateLogin(admin.getUsername())) {
				return rd.error("No pude loguearme con el usuario "+admin.getUsername());
			}
			if (!userManager.isAdmin()) {
				return rd.error("No tengo un administrador (usuario: "+admin.getUsername()+")");
			}
			generate();
		} catch (Exception e) {
			e.printStackTrace();
			return rd.error(e.getMessage());
		}
		return rd.success("Sitios cursos generados exitosamente!");
	}
	public Object onReset() {
		admin = null;
		courseGenerationData = new CourseGeneration();
		return introInfoBlock;
	}
	
	public List<User> getLocalUsers() {
		return F.flow(userManager.listUsers()).filter(new Predicate<User>() {
			@Override
			public boolean accept(User user) {
				return userManager.isAdmin(user);
			}
		}).toList();
	}
	
	public String getHostname() {
		return site.getHostnames()[0];
	}
	public List<String> getCourses() {
		try {
			return courseGenerationData.listCourses(teacher);
		} catch (Exception e) {
			return Arrays.asList("Error obteniendo la lista de cursos del profesor "+teacher+": "+e.getMessage());
		}
	}
	public Collection<String> getLCourses() {
		try {
			return courseGenerationData.getCourses(level);
		} catch (Exception e) {
			return Arrays.asList("Error obteniendo la lista de cursos del profesor "+teacher+": "+e.getMessage());
		}
	}
	public String getUTeacher() {
		if (courseGenerationData.getTeacherFirstName(teacher) != null) {
			String firstName = courseGenerationData.getTeacherFirstName(teacher);
			String lastName = courseGenerationData.getTeacherLastName(teacher);
			uteacher = createUsername(firstName, lastName);
			cteacher = firstName + " " + lastName;
		} else {
			uteacher = null;
			cteacher = null;
		}
		return uteacher;
	}
	public String getCTeacher() {
		return cteacher;
	}
	public Collection<String> getLTeachers() {
		try {
			return courseGenerationData.getTeachers(level, course);
		} catch (Exception e) {
			return Arrays.asList("Error obteniendo la lista de cursos del profesor "+teacher+": "+e.getMessage());
		}
	}
	
	private void parseRawData() {
		courseGenerationData = new CourseGeneration();
		Set<String> usernames = F.flow(userManager.listUsers()).map(new Mapper<User, String>() {
			@Override
			public String map(User value) {
				return value.getUsername();
			}
		}).toSet();
		
		Scanner sc = new Scanner(rawdata);
		int lineCount = 0;
		String[] line;
		String firstName;
		String lastName;
		String username;
		String levelName;
		String courseName;
		while (sc.hasNextLine()) {
			lineCount++;
			line = sc.nextLine().split(Pattern.quote(RAW_DATA_SEPARATOR));
			if (line[0].trim().isEmpty() || line[0].startsWith("--")) {
				//empty line, skip
				continue;
			}
			if (line.length < 1) {
				throw new RuntimeException("Falta informacion en la linea "+lineCount);
			}
			if (line.length < 2) {
				throw new RuntimeException("Falta el nombre del curso y la asignatura en la linea "+lineCount);
			}
			if (line.length < 3) {
				throw new RuntimeException("Falta el nombre de la asignatura en la linea "+lineCount);
			}
			if (line.length > 4) {
				throw new RuntimeException("Sobra informacion en la linea "+lineCount);
			}
			if (line.length == 3) {
				username = line[0].trim();
				levelName = line[1].trim();
				courseName = line[2].trim();
				if (!usernames.contains(username)) {
					throw new RuntimeException("No existe el usuario '"+username+"' de la linea "+lineCount);
				}
				courseGenerationData.add(username, levelName, courseName);
			} else {
				firstName = line[0].trim();
				lastName = line[1].trim();
				username = firstName + "." + lastName;
				levelName = line[2].trim();
				courseName = line[3].trim();
				courseGenerationData.add(username,firstName,lastName, levelName, courseName);
			}
		}
	}
	
	/* **
	 * Codigo que hace la generacion del sitio
	 */
	@SuppressWarnings({"unchecked","rawtypes"})
	private void generate() throws Exception {
		long time = System.currentTimeMillis(); 
		templateService.init(TEMPLATE_ASSETS_PATH);
		
		Set<String> teachers = courseGenerationData.getTeachers();
		
		//creemos los profesores
		Set<String> usernames = new TreeSet<String>();
		for (User localUser : userManager.listUsers()) {
			usernames.add(localUser.getUsername());
		}
		//primero, lo hacemos todo para verificar
		for (String teacher : teachers) {
			String firstName = courseGenerationData.getTeacherFirstName(teacher);
			String lastName = courseGenerationData.getTeacherLastName(teacher);
			//veamos si existe
			if (!usernames.contains(teacher)) {
				//no existe, entonces lo crearemos
				if (firstName == null || lastName == null) {
					throw new Exception("Hay un usuario que no existe y no tengo los datos para crearlo!");
				}
			}
		}
		//y ahora de nuevo, pero en serio
		final Map<String,User> localUsers = new HashMap<String, User>();
		final Map<String,String> usernameMap = new HashMap<String, String>();
		for (User localUser : userManager.listUsers()) {
			String username = localUser.getUsername();
			if (teachers.contains(username)) {
				localUsers.put(username, localUser);
				usernameMap.put(username, localUser.getFirstName() + " "+localUser.getLastName());
			}
		}
		final Map<String,String> createdUsers = new TreeMap<String, String>();
		for (String teacher : teachers) {
			String firstName = courseGenerationData.getTeacherFirstName(teacher);
			String lastName = courseGenerationData.getTeacherLastName(teacher);
			//veamos si existe
			if (!usernames.contains(teacher)) {
				//no existe, entonces lo crearemos
				if (firstName != null && lastName != null) {
					User user = userManager.createNewUser();
					String password = getPassword();
					user.setFirstName(firstName);
					user.setLastName(lastName);
					user.setUsername(createUsername(firstName, lastName));
					user.setPlainPassword(password);
					userManager.saveUser(user);
					userManager.relate(user, UserSiteRelationshipType.ACCEPTED);
					createdUsers.put(teacher, user.getUsername());
					createdUserPasswords.put(user.getUsername(), password);
//					localUsers.put(teacher, user);
					usernameMap.put(teacher, firstName + " "+lastName);
					localUsers.put(user.getUsername(), user);
					usernameMap.put(user.getUsername(), firstName + " "+lastName);
					System.out.println("Creado "+user.getUsername()+":"+password);
				} else {
					throw new Exception("ERROR: Hay un usuario que no existe y no tengo los datos para crearlo, aunque lo verifique antes!?!");
				}
			}
		}
		
		Mapper<String, String> userMapper = new Mapper<String, String>() {
			@Override
			public String map(String username) {
				return usernameMap.get(username);
			}
		};
		
		final String basePath = "/cursos";
		final Map params = new HashMap();
		
		List<LinkHelper> levels = new ArrayList<LinkHelper>();
		List<LinkHelper> courses = new ArrayList<LinkHelper>();
		for (String levelName : courseGenerationData.getLevels()) {
			log.info("Creando nivel "+levelName);
			//lo que sea generico para el nivel
			String levelPath = basePath + "/" + levelName;
			
			courses.clear();
			
			
			for(String courseName : courseGenerationData.getCourses(levelName) ) {
				// y ahora para cada asignatura del nivel
				String coursePath = levelPath + "/" + courseName;
				Resource folder = createFolder(coursePath);
				
				String localCourseName = courseName+" "+levelName;
				teachers = courseGenerationData.getTeachers(levelName, courseName);
				
				//1 noticiario, 1 buzon de tareas y 1 formulario de contacto
				Resource news = createNews(coursePath + "/noticias", "Noticias de "+localCourseName);
				Resource formBox = createFormBox(coursePath + "/tareas");
				Resource contactForm = createContactForm(coursePath + "/contacto");
				
				params.clear();
				params.put("title",localCourseName);
				params.put("news", new LinkHelper(news));
				params.put("formBox", new LinkHelper(formBox));
				params.put("contactForm", new LinkHelper(contactForm));
				params.put("teachers",F.flow(teachers).map(userMapper).toList());
				
				Resource doc = createDocument(coursePath+"/"+courseName, localCourseName, "cursos.curso.asignatura_s.vml",params);
				
				courses.add(new LinkHelper(courseName,doc));
				
				for(String teacherUsername : teachers) {
					//finalmente, para cada profesor del curso, permisos
//					accessControlManager.simpleAddEditor(folder, localUsers.get(translate(createdUsers,teacherUsername)) );
					User user = localUsers.get(translate(createdUsers, teacherUsername) );
					accessControlManager.simpleAddEditor(folder, user);
				}
				// aqui estamos en la zona de cada curso del nivel
				//aplicamos permisos a todo en la carpeta
				List<Resource> fail = accessControlManager.copyPermissionsToChildren(folder);
				if (!fail.isEmpty()) {
					throw new PopulationException("Fallo al aplicar los permisos recursivos en "+coursePath+": "+Arrays.toString(fail.toArray()));
				}
			}
			// y aqui nuevamente en el nivel
			params.clear();
			params.put("title",levelName);
			params.put("courses", courses);
			Resource doc = createDocument(levelPath + "/inicio "+levelName, levelName, "cursos.curso.vml",params);
			levels.add(new LinkHelper(levelName,doc));
			log.info("Nivel "+levelName + " listo");
		}
		params.clear();
		params.put("levels", levels);
		createDocument(basePath+"/inicio cursos", "Inicio cursos", "cursos.inicio.vml",params);
		//TODO: falta el menu
		
		time = System.currentTimeMillis() - time;
		log.info("Tiempo total: "+time + "ms ("+(time/1000)+" s)");
	}
	
	public Set<String> getCTeachers() {
		return createdUserPasswords.keySet();
	}
	public String getCTeacherPassword() {
		return createdUserPasswords.get(teacher);
	}
	
	private String getPassword() {
//		return "1234";
		return PasswordGenerator.next();
	}
	
	private String createUsername(String firstName, String lastName) {
		//dejar solo el 1er nombre
		if (firstName.contains(" ")) {
			firstName = firstName.split("\\s")[0];
		}
		//dejar solo el 1er apellido
		if (lastName.contains(" ")) {
			lastName = lastName.split("\\s")[0];
		}
		String username = firstName.charAt(0) + lastName;
		username = normalizeUsername(username);
		String newUsername = findFirstAvailable(username);
		if (!username.equals(newUsername)) {
			//intentemos con estrategia nombre.usuario
			username = normalizeUsername(firstName + "." + lastName);
			String anotherUsername = findFirstAvailable(username);
			if (anotherUsername.equals(username)) {
				//funciono, asi que nos quedamos con esta opcion
				newUsername = anotherUsername;
			}
		}
		username = newUsername;
		return username;
	}
	private String normalizeUsername(String username) {
		username = username.toLowerCase();
		for (Map.Entry<Character, Character> entry : usernameTranslateChars.entrySet()) {
			username = username.replace(entry.getKey(),entry.getValue());
		}
		username = username.replaceAll("\\s+", "");
		return username;
	}
	private String findFirstAvailable(String username) {
		String baseName = username;
		int count = 1;
		while (userManager.existsUsername(username)) {
			username = baseName + (count++);
		}
		return username;
	}
	
	private String translate(Map<String,String> map, String source) {
		String dest = map.get(source);
		if (dest == null || dest.isEmpty()) {
			return source;
		}
		return dest;
	}
	/*
	 * Metodos que generan materiales!
	 */
	

	private Resource createNew(String fullPath, String type) throws PopulationException {
		//		long time = new Date().getTime();
		Resource resource;
		try {
			int lastSlash = fullPath.lastIndexOf("/");
			String path = fullPath.substring(0, lastSlash);
			String name = fullPath.substring(lastSlash+1);
			Folder parent = createFolder(path);
			if (parent == null) {
				throw new UnhandleableException("Could not create parent folder");
			}
			resource = resourceManager.createNew(config.getLatestAvailableResourceType(type), parent);
			String oldName = resource.getName();
			try {
				resourceManager.rename(resource, name);
			} catch (Exception e) {
				resource.setName(oldName);
				throw new PopulationException("No se pudo renombrar el material "+path+"/"+oldName+" a "+name,e);
			}
		} catch (PopulationException e) {
			throw e;
		} catch (Exception e) {
			throw new PopulationException(e);
		}
		return resource;
	}
	
	private Folder createFolder(String fullPath) throws PopulationException {
		try {
			if (fullPath.endsWith("/")) {
				fullPath = fullPath.substring(0, fullPath.length()-1);
			}
			if (fullPath.isEmpty()) {
				return config.getRootFolder();
			}
			int lastSlash = fullPath.lastIndexOf("/");
			String path = fullPath.substring(0, lastSlash);
			String name = fullPath.substring(lastSlash+1);
			Folder parent = createFolder(path);
			if (parent == null) {
				return null;
			}
			Resource current = parent.getChild(name);
			if (current != null && config.getLatestAvailableResourceType("Folder").equals(current.getType())) {
				return (Folder)resourceManager.get(current);
			}
			Folder folder = (Folder)resourceManager.createNew(config.getLatestAvailableResourceType("Folder"), parent);
			String oldName = folder.getName();
			try {
				resourceManager.rename(folder, name);
			} catch (Exception e) {
				throw new PopulationException("No se pudo crear la carpeta "+fullPath+" pero en su lugar se creo: "+path+"/"+oldName,e);
			}
			return folder;
		} catch (PopulationException e) {
			throw e;
		} catch (Exception e) {
			throw new PopulationException("No se pudo crear la carpeta "+fullPath,e);
		}
	}
	@SuppressWarnings("unchecked")
	private Document createDocument(String fullPath, String title, String templateName) throws PopulationException {
		return createDocument(fullPath, title, templateName,new HashMap());
	}
	@SuppressWarnings("unchecked")
	private Document createDocument(String fullPath, String title, String templateName, Map optionalParameters) throws PopulationException {
		Date now = new Date();
		long time = now.getTime();
		
		try {
			Document document = (Document)createNew(fullPath,"Document");
			
			now = new Date();
//			System.out.println(fullPath + " created at "+(now.getTime() - time));
			time = now.getTime();
			
			if (optionalParameters == null) {
				optionalParameters = new HashMap();
			}
			optionalParameters.put("title", title);
			
			String body = templateService.parseTemplate(templateName, document, optionalParameters);
			now = new Date();
//			System.out.println(fullPath + " parsed at "+(now.getTime() - time));
			time = now.getTime();
			((VersionedDocumentData)document.getVersionedResourceData()).setBody(body);
			((VersionedDocumentData)document.getVersionedResourceData()).setTitle(title);
			
			resourceManager.save(document);
			resourceManager.publish(document);
			now = new Date();
//			System.out.println(fullPath + " done at "+(now.getTime() - time));
			time = now.getTime();
			return document;
		} catch (PopulationException e) {
			throw e;
		} catch (Exception e) {
			throw new PopulationException("No se pudo crear el documento "+fullPath+" de template "+templateName,e);
		}
	}
	private File createFile(String fullPath, String fileName) throws PopulationException {
		try {
			File file = (File)createNew(fullPath,"File");
			
			Asset fileAsset = assetSource.getClasspathAsset(TEMPLATE_ASSETS_PATH+fileName);
			UploadedFile uploadedFile = new LocalAssetUploadedFile(fileAsset.getResource());
			((VersionedFileData) file.getVersionedResourceData()).setUploadedFile(uploadedFile);
			
			resourceManager.save(file);
			resourceManager.publish(file);
			return file;
		} catch (Exception e) {
			throw new PopulationException("No se pudo crear el archivo "+fullPath+" de archivo "+fileName,e);
		}
	}
	private ContactForm createContactForm(String fullPath) throws PopulationException {
		try {
			ContactForm contactForm = (ContactForm)createNew(fullPath,"ContactForm");
			return contactForm;
		} catch (PopulationException e) {
			throw e;
		} catch (Exception e) {
			throw new PopulationException("No se pudo crear el formulario de contacto "+fullPath,e);
		}
	}
	private PhotoAlbum createPhotoAlbum(String fullPath) throws PopulationException {
		try {
			PhotoAlbum photoAlbum = (PhotoAlbum)createNew(fullPath,"PhotoAlbum");
			return photoAlbum;
		} catch (PopulationException e) {
			throw e;
		} catch (Exception e) {
			throw new PopulationException("No se pudo crear el álbum de fotos "+fullPath,e);
		}
	}
	private FormBox createFormBox(String fullPath) throws PopulationException {
		try {
			FormBox formBox = (FormBox)createNew(fullPath,"FormBox");
			return formBox;
		} catch (PopulationException e) {
			throw e;
		} catch (Exception e) {
			throw new PopulationException("No se pudo crear el buzón de tareas "+fullPath,e);
		}
	}
	private News createNews(String fullPath,String title, InternalNewsPost ... posts ) throws PopulationException {
		try {
			News news = (News)createNew(fullPath,"News");
			news.setTitle(title);
			resourceManager.save(news);
			long now = new Date().getTime() - (2000L* posts.length);
			//ahora a crear cada post
			for (InternalNewsPost internalNewsPost : posts) {
				try {
					NewsPost post = new NewsPost();
					post.setContent(new SimpleTextEmbeddedResourceContainer());
					post.setMoreContent(new SimpleTextEmbeddedResourceContainer());
					post.setNewsParent(news);
					news.getPosts().add(post);
					post.setPublished(true);
					post.setPublishedBy(userManager.getCurrentUser());
					post.setModifiedDate(new Date(now));
					post.setPublishedDate(new Date(now));
					post.setTitle(internalNewsPost.title);
					post.getContent().setText(templateService.parseTemplate(internalNewsPost.contentTemplateName,news));
					if (internalNewsPost.moreContentTemplateName == null) {
						post.getMoreContent().setText("");
					} else {
						post.getMoreContent().setText(templateService.parseTemplate(internalNewsPost.moreContentTemplateName,news));
					}
					List<EmbeddedResourceContainer> containers = CollectionFactory.newList();
					containers.add(post.getMoreContent());
					containers.add(post.getContent());
					hsm.getSession().save(post);
					embeddedResourceManager.save(containers, news, Arrays.asList(config.getLatestAvailableEmbeddedResourceType("Image"),
							config.getLatestAvailableEmbeddedResourceType("Flash")));
					hsm.getSession().save(post);
					hsm.commit();
				} catch (Exception e) {
					throw new PopulationException("No se pudo crear el post del diario mural "+fullPath+" ("+news.getId()+") llamado \""+internalNewsPost.title+"\"",e);
				}
				now += 2000L;
			}
			Collections.reverse(news.getPosts());
			resourceManager.save(news);
			return news;
		} catch (PopulationException e) {
			throw e;
		} catch (Exception e) {
			throw new PopulationException("No se pudo crear el diario mural "+fullPath,e);
		}
	}
	private InternalNewsPost asPost(String title, String contentTemplateName, String moreContentTemplateName) {
		return new InternalNewsPost(title, contentTemplateName, moreContentTemplateName == null || moreContentTemplateName.trim().isEmpty() ? null : moreContentTemplateName);
	}

	private class InternalNewsPost {
		String title;
		String contentTemplateName;
		String moreContentTemplateName;
		public InternalNewsPost(String title, String contentTemplateName,
				String moreContentTemplateName) {
			this.title = title;
			this.contentTemplateName = contentTemplateName;
			this.moreContentTemplateName = moreContentTemplateName;
		}
		
	}
	

	public static Map<String,String> asMap(String... strings) {
		Map<String,String> map = new HashMap<String, String>();
		for (int i = 0; i < strings.length - 1; i+=2) {
			map.put(strings[i], strings[i+1]);
		}
		return map;
	}
	public static Map<Character,Character> asMap(char... chars) {
		Map<Character,Character> map = new HashMap<Character, Character>();
		for (int i = 0; i < chars.length - 1; i+=2) {
			map.put(chars[i], chars[i+1]);
		}
		return map;
	}
}
