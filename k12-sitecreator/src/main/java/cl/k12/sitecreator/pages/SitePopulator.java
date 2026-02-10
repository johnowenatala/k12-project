package cl.k12.sitecreator.pages;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.func.F;
import org.apache.tapestry5.func.Predicate;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.internal.util.CollectionFactory;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.upload.services.UploadedFile;
import org.chenillekit.template.services.TemplateService;
import org.chenillekit.template.services.Velocity;
import org.slf4j.Logger;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import cl.k12.contactform.entities.ContactForm;
import cl.k12.core.exceptions.AccessNotAllowedException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.NoSuchAdapterException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.entities.EmbeddedResourceContainer;
import cl.k12.core.model.entities.Group;
import cl.k12.core.model.entities.Menu;
import cl.k12.core.model.entities.MenuItem;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.SimpleTextEmbeddedResourceContainer;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.ViewCore;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.GroupManager;
import cl.k12.core.services.LoginManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.TypesRegistry;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.EventReturnConstants;
import cl.k12.document.entities.Document;
import cl.k12.document.entities.VersionedDocumentData;
import cl.k12.file.EmbeddedResourceTypes;
import cl.k12.file.entities.File;
import cl.k12.file.entities.VersionedFileData;
import cl.k12.formbox.entities.FormBox;
import cl.k12.news.entities.News;
import cl.k12.news.entities.NewsPost;
import cl.k12.news.pages.ViewPost;
import cl.k12.photoalbum.entities.PhotoAlbum;
import cl.k12.sitecreator.model.LocalAssetUploadedFile;

@SuppressWarnings("unused")
public class SitePopulator {
	
	private static final String TEMPLATE_ASSETS_PATH = "cl/k12/sitecreator/templates/";
	
	/*
	 * Variables usadas para registro de sucesos.
	 */
	@Property
	@Persist("flash")
	private List<String> messages;
	@Property
	@Persist("flash")
	private List<String> errors;
	@Property
	@Persist("flash")
	private boolean done;
	
	/*
	 * Servicios
	 */
	@Inject
	private AssetSource assetSource;
	@Inject @Velocity
	private TemplateService templateService;
	@Inject 
	private ComponentResources componentResources;
	@Inject
	private HibernateSessionManager hsm;
	@Inject
	private PageRenderLinkSource pageLinkSource; 
	
	@Inject
	private Configuration config;
	@Inject
	private DAOFactory factory;
	@Inject
	private UserManager userManager;
	@Inject
	private LoginManager loginManager;
	@Inject
	private GroupManager groupManager;
	@Inject
	private ResourceManager resourceManager;
	@Inject
	private TypesRegistry typesRegistry;
	@Inject
	private EmbeddedResourceManager embeddedResourceManager;
	@Inject
	private AccessControlManager accessControlManager;
	
	@Inject
	private Logger log;
	
	/*
	 * Variables locales
	 */
	private Site site;

	private EmbeddedResourceAdapter adapter;
	private List<String> processedPaths;
	private Map<String,Set<ProcessElement>> pendingElements;
	
	/**
	 * Esta variable sirva para agregar profesores. Se setea
	 * con el número de profesores actualmente existentes.
	 */
	private int iniTeachers = 0;
	
	@Inject
	private SiteLoader siteLoader;
	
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
	
	public List<User> getLocalUsers() {
		return F.flow(userManager.listUsers()).filter(new Predicate<User>() {
			@Override
			public boolean accept(User user) {
				return userManager.isAdmin(user);
			}
		}).toList();
	}
	
	@Property
	private User admin;
	
	public void onSuccess() {
	
		try {
			init();
			if (!loginManager.privateLogin(admin.getUsername())) {
				errors.add("No pude loguearme como administrador");
				return;
			}
			if (!userManager.isAdmin()) {
				errors.add("No tengo un administrador");
				return;
			}
			run();
		} catch (Exception e) {
			log(e);
		}
		
	}
	public String getHostname() {
		return site.getHostnames()[0];
	}
	
	
	private void run() {
		long time = new Date().getTime();
		try {
//			createDocument("/inicio/inicio/inicio","Doc "+attempt,"porpublicar.vml");
			DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			DocumentBuilder builder = factory.newDocumentBuilder();
			Asset templateAsset = assetSource.getClasspathAsset(TEMPLATE_ASSETS_PATH+"template.xml");
			org.w3c.dom.Document doc = builder.parse(templateAsset.getResource().openStream());
			Element template = doc.getDocumentElement();
			if (!"template".equals(template.getTagName())) {
				throw new Exception("Illegal DocumentRoot. Expected <template> but <"+template.getTagName()+"> was found");
			}
			Node node;
			Element element;
			Element rootFolder = null;
			Element groups = null;
			Element menu = null;
			System.out.println("Populando "+site.getName()+" ("+getHostname()+") ...");
			NodeList nodeList = template.getChildNodes();
			for (int i = 0; i < nodeList.getLength(); i++) {
				node = nodeList.item(i);
				if (node.getNodeType() == Node.ELEMENT_NODE) {
					element = (Element)node;
					if ("rootFolder".equals(element.getTagName())) {
						rootFolder = element;
					}
					if ("groups".equals(element.getTagName())) {
						groups = element;
					}
					if ("menu".equals(element.getTagName())) {
						menu = element;
					}
				}
			}
			if (rootFolder == null) {
				throw new Exception("Element rootFolder not found.");
			}
//			Ahora es opcional
//			if (groups == null) {
//				throw new Exception("Element groups not found.");
//			}
			
			processXMLRootFolder(rootFolder);
			
			if (groups != null) {
				processXMLGroups(groups);
			}
			if (menu != null) {
				processXMLRootMenu(menu);
			}
			
		} catch (Exception e) {
			log("Error procesando el template.xml",e);
		}
		time = new Date().getTime() - time;
		time = time / 1000;
		
		log("Tiempo total: "+(time/60)+" minutos "+(time%60)+" segundos");
		System.out.println("----ERRORS----");
		for (String error : errors) {
			System.out.println(error);
		}
		System.out.println("Tiempo total: "+(time/60)+" minutos "+(time%60)+" segundos");
	}
	
	
	/*
	 * Métodos genéricos de procesamiento XML
	 */
	
	private void processXMLElement(Element element,String parentPath,Map<String,Object> parameters) {
		long time = 0;
		if (!"folder".equals(element.getTagName())) {
			time = new Date().getTime();
		}
		String fullPath = parentPath + "/" + getParametrizedAttribute(element, "name", parameters);
		if ("/".equals(fullPath)) {
			fullPath = "";
		}
		if (element.hasAttribute("requires")) {
			String requires = getParametrizedAttribute(element, "requires", parameters);
			String[] requirements = requires.split(",");
			boolean metReqs = true;
			for (String req : requirements) {
				req = req.trim();
				if (!processedPaths.contains(req)) {
//					System.out.println("---! "+fullPath+" espera a '"+req+"'");
					metReqs = false;
					if (!pendingElements.containsKey(req)) {
						pendingElements.put(req, new HashSet<ProcessElement>());
					}
					pendingElements.get(req).add(new ProcessElement(element, parentPath,parameters));
				}
			}
			if (!metReqs) {
				return;
			}
		}
		String tagName = element.getTagName();
		WellKnownTag tag = WellKnownTag.forName(tagName);
		boolean processed = true;
		Resource createdResource = null; 
		switch (tag) {
		case HOMEFOLDERTEMPLATE:
		case COURSETEMPLATE:
		case FOLDER:
			processXMLFolder(element,fullPath,parameters);
			break;
		case DOCUMENT:
			createdResource = processXMLDocument(element,fullPath,parameters);
			break;
		case FILE:
			createdResource = processXMLFile(element,fullPath,parameters);
			break;
		case CONTACTFORM:
			createdResource = processXMLContactForm(element,fullPath,parameters);
			break;
		case PHOTOALBUM:
			createdResource = processXMLPhotoAlbum(element,fullPath,parameters);
			break;
		case FORMBOX:
			createdResource = processXMLFormBox(element,fullPath,parameters);
			break;
		case NEWS:
			createdResource = processXMLNews(element,fullPath,parameters);
			break;
		case STUDENTS:
			processXMLStudents(element, fullPath,parameters);
			break;
		case TEACHERS:
			processXMLTeachers(element, fullPath,parameters);
			break;
		default:
			processed = false;
			log("No se procesa "+fullPath,new Exception("Unknowed tagName <"+tagName+">"));
		}
		if (processed) {
			if (createdResource != null) {
				String editableByGroups = getParametrizedAttribute(element, "editableByGroups", parameters);
				applyPermissions(createdResource, editableByGroups);
			}
//			System.out.println(tagName+":"+fullPath);
			processed(fullPath);
//			if (time != 0) {
//				System.out.println(tagName+":"+fullPath+" takes "+(new Date().getTime() - time));
//			}
		}
	}
	private void processed(String fullPath) {
		processedPaths.add(fullPath);
		if (pendingElements.containsKey(fullPath)) {
			Set<ProcessElement> toProcess = pendingElements.remove(fullPath);
			for (ProcessElement processElement : toProcess) {
				processXMLElement(processElement.element, processElement.parentPath,processElement.parameters);
			}
		}
	}
	
	/*
	 * Métodos de procesamiento XML específicos a cada tag
	 */
	
	private void processXMLRootFolder(Element rootFolderElement) {
		Map<String,Object> parameters = new HashMap<String, Object>();
		processXMLFolder(rootFolderElement,"",parameters);
		
		if (!pendingElements.isEmpty()) {
			for (Map.Entry<String, Set<ProcessElement>> entry : pendingElements.entrySet()) {
				String path = entry.getKey();
				for (ProcessElement pElement : entry.getValue()) {
					log("Quedo pendiente por procesar "+pElement.toString(),new Exception("Missing "+path));
				}
			}
		}
		
		try {
			String homeFullPath = getParametrizedAttribute(rootFolderElement, "home", parameters);
			if (homeFullPath != null && !homeFullPath.isEmpty()) {
				Resource homeResource = findResource(homeFullPath);
				if (homeResource != null) {
					config.getSiteConfigurationEntity().setIndexResource(homeResource);
					hsm.commit();
				}
			}
		} catch (Exception e) {
			log(e);
		}
	}
	
	private void processXMLFolder(Element folderElement,String fullPath,Map<String,Object> parameters) {
		System.out.println(fullPath);
		Folder folder = createFolder(fullPath);
		String editableByGroups = getParametrizedAttribute(folderElement, "editableByGroups", parameters);
		applyPermissions(folder, editableByGroups);

		Node node;
		Element element;
		NodeList nodeList = folderElement.getChildNodes();
		for (int i = 0; i < nodeList.getLength(); i++) {
			node = nodeList.item(i);
			if (node.getNodeType() == Node.ELEMENT_NODE) {
				element = (Element)node;
				processXMLElement(element,fullPath,parameters);
			}
		}
	}
	@SuppressWarnings("unchecked")
	private Document processXMLDocument(Element documentElement,String fullPath,Map<String,Object> parameters) {
		long time = new Date().getTime();
		Document document = createDocument(fullPath, getParametrizedAttribute(documentElement, "title", parameters), getParametrizedAttribute(documentElement, "templateName", parameters),new HashMap(parameters));
//		System.out.println("**document-innerTime:"+fullPath+" takes "+(new Date().getTime() - time));
		return document;
	}
	private File processXMLFile(Element fileElement,String fullPath,Map<String,Object> parameters) {
		File file = createFile(fullPath, getParametrizedAttribute(fileElement,"fileName",parameters));
		return file;
	}
	private ContactForm processXMLContactForm(Element contactFormElement,String fullPath,Map<String,Object> parameters) {
		ContactForm contactForm = createContactForm(fullPath);
		return contactForm;
	}
	private PhotoAlbum processXMLPhotoAlbum(Element photoAlbumElement,String fullPath,Map<String,Object> parameters) {
		PhotoAlbum photoAlbum = createPhotoAlbum(fullPath);
		return photoAlbum;
	}
	private FormBox processXMLFormBox(Element photoAlbumElement,String fullPath,Map<String,Object> parameters) {
		FormBox formBox = createFormBox(fullPath);
		return formBox;
	}
	private News processXMLNews(Element newsElement,String fullPath,Map<String,Object> parameters) {
		List<InternalNewsPost> posts = new ArrayList<InternalNewsPost>();
		Node node;
		Element element;
		NodeList nodeList = newsElement.getChildNodes();
		for (int i = 0; i < nodeList.getLength(); i++) {
			node = nodeList.item(i);
			if (node.getNodeType() == Node.ELEMENT_NODE) {
				element = (Element)node;
				if ("post".equals(element.getTagName())) {
					posts.add(asPost(getParametrizedAttribute(element,"title",parameters), getParametrizedAttribute(element,"contentTemplateName",parameters), getParametrizedAttribute(element,"moreContentTemplateName",parameters)));
				}
			}
		}
		News news = createNews(fullPath, getParametrizedAttribute(newsElement,"title",parameters),posts.toArray(new InternalNewsPost[0]) );
		return news;
	}
	private void processXMLTeachers(Element teachersElement,String fullPath,Map<String,Object> parameters) {
		try {

			Folder folder = createFolder(fullPath);
			String editableByGroups = getParametrizedAttribute(teachersElement, "editableByGroups", parameters);
			applyPermissions(folder, editableByGroups);
			
			int quantity = Integer.parseInt(teachersElement.getAttribute("quantity"));
			int coursesQuantity = Integer.parseInt(teachersElement.getAttribute("coursesQuantity"));
			parameters.put("teacherQuantity",String.valueOf(quantity+iniTeachers));
			parameters.put("coursesQuantity",String.valueOf(coursesQuantity));
			int[] teachers = new int[quantity+iniTeachers];
			for (int i = 0; i < teachers.length; i++) {
				teachers[i] = i+1;
			}
			parameters.put("teachersList", teachers);
			int[] courses = new int[coursesQuantity];
			for (int i = 0; i < courses.length; i++) {
				courses[i] = i+1;
			}
			parameters.put("coursesList", courses);
			Node node;
			Element element;
			Element homeFolderTemplate = null;
			Element courseTemplate = null;
			Element initDocument = null;
			
			NodeList nodeList = teachersElement.getChildNodes();
			for (int i = 0; i < nodeList.getLength(); i++) {
				node = nodeList.item(i);
				if (node.getNodeType() == Node.ELEMENT_NODE) {
					element = (Element)node;
					if ("homeFolderTemplate".equals(element.getTagName())) {
						homeFolderTemplate = element;
					}
					if ("courseTemplate".equals(element.getTagName())) {
						courseTemplate = element;
					}
					if ("document".equals(element.getTagName())) {
						initDocument = element;
					}
				}
			}
			if (homeFolderTemplate == null) {
				throw new Exception("Element homeFolderTemplate not found.");
			}
			if (courseTemplate == null) {
				throw new Exception("Element courseTemplate not found.");
			}
			if (initDocument == null) {
				throw new Exception("Element initDocument not found.");
			}
//			log.debug("procesando "+quantity+ " profesores, desde "+(1+iniTeachers)+" hasta "+(iniTeachers -1 + 1+iniTeachers));
			for (int i = 0; i < quantity; i++) {
				int currentTeacher = i+1+iniTeachers;
				parameters.put("teacherIndex", String.valueOf(currentTeacher));
				long time = new Date().getTime();
//				log.debug("Profesor "+homeFolderTemplate+","+courseTemplate+","+fullPath+","+coursesQuantity+",params:"+parameters.toString());
				processXMLTeacher(homeFolderTemplate, courseTemplate, fullPath, coursesQuantity, parameters);
				System.out.println("profesor "+(currentTeacher)+" takes "+(new Date().getTime() - time));
			}
//			log.debug("Procesando initDocument con "+ Arrays.toString((int[])parameters.get("teachersList")));
			processXMLElement(initDocument, fullPath, parameters);
			
		} catch (Exception e) {
			log(e);
		}
	}
	private void processXMLTeacher(Element homeFolderTemplateElement,Element courseTemplate,String parentPath, int coursesQuantity, Map<String,Object> parameters) {
		processXMLElement(homeFolderTemplateElement, parentPath, parameters);
		String fullPath = parentPath + "/" + getParametrizedAttribute(homeFolderTemplateElement, "name", parameters);
		//creacion de cursos
		for (int i = 0; i < coursesQuantity; i++) {
			parameters.put("courseIndex", String.valueOf(i+1));
			long time = new Date().getTime();
			processXMLElement(courseTemplate, fullPath, parameters);
//			System.out.println("course "+(i+1)+" takes "+(new Date().getTime() - time));
		}
	}
	
	private void processXMLStudents(Element studentsElement,String fullPath,Map<String,Object> parameters) {
		try {

			Folder folder = createFolder(fullPath);
			String editableByGroups = getParametrizedAttribute(studentsElement, "editableByGroups", parameters);
			applyPermissions(folder, editableByGroups);
			
			Node node;
			Element element;
			Element basicCourses = null;
			Element mediaCourses = null;
			Element initDocument = null;
			
			NodeList nodeList = studentsElement.getChildNodes();
			for (int i = 0; i < nodeList.getLength(); i++) {
				node = nodeList.item(i);
				if (node.getNodeType() == Node.ELEMENT_NODE) {
					element = (Element)node;
					if ("basicCourses".equals(element.getTagName())) {
						basicCourses = element;
					}
					if ("mediaCourses".equals(element.getTagName())) {
						mediaCourses = element;
					}
					if ("document".equals(element.getTagName())) {
						initDocument = element;
					}
				}
			}
			if (basicCourses == null && mediaCourses == null) {
				throw new Exception("Courses element not found under students (expected basicCourses and/or mediaCourses).");
			}
			if (initDocument == null) {
				throw new Exception("Element initDocument not found.");
			}
			parameters.put("basicCoursesLevelsList",new ArrayList<List<Course>>());
			parameters.put("mediaCoursesLevelsList",new ArrayList<List<Course>>());
			if (basicCourses != null) {
				processXMLCourses(basicCourses, fullPath, parameters);
			}
			if (mediaCourses != null) {
				processXMLCourses(mediaCourses, fullPath, parameters);
			}
			processXMLElement(initDocument, fullPath, parameters);
		} catch (Exception e) {
			log(e);
		}
	}
	private void processXMLCourses(Element courseElement, String parentPath,Map<String,Object> parameters) {
		String fullPath = parentPath + "/" + getParametrizedAttribute(courseElement, "name", parameters);
		Folder folder = createFolder(fullPath);
		applyPermissions(folder, "");
		
		String coursesString = getParametrizedAttribute(courseElement, "courses", parameters);
		String initDocumentPath;
		String[] courses = coursesString.split(",");
		int levelNumber = 0;
		char maxLetter = '?';
		String levelName;
		String levelPath;
		String coursePath;
		String humanCourseName;
		String simpleCourseName;
		String editableByGroups;
		Node node;
		Element element;
		NodeList nodeList;
		List<List<Course>> levelsList = new ArrayList<List<Course>>();
		List<Course> coursesList;
		for (String courseExpression : courses) {
			coursesList = new ArrayList<Course>(); 
			try {
				levelNumber = Integer.parseInt(courseExpression.substring(0,1));
				if (courseExpression.length() > 1) {
					maxLetter = courseExpression.toUpperCase().charAt(1);
				} else {
					maxLetter = 'A';
				}
				if (levelNumber < 1 || levelNumber > 9) {
					throw new Exception();
				}
				if (maxLetter < 'A' || maxLetter > 'Z') {
					throw new Exception();
				}
			} catch (Exception e) {
				throw new IllegalArgumentException(courseElement.getTagName()+" has an error: courses attribute was wrong: expected something like \"[digit][letter]\" values sepparated by ',' but splitted values was wrong");
			}
			parameters.put("levelNumber", String.valueOf(levelNumber));
			parameters.put("levelName", intToLevelName(levelNumber));
			levelName = getParametrizedAttribute(courseElement, "levelName", parameters);
			levelPath = fullPath + "/" + levelName;
			
			if (maxLetter != 'A') {
				folder = createFolder(levelPath);
				applyPermissions(folder, "");
			}
//			char[] levelLetters = new char[maxLetter-'A' + 1];
			for (char c = 'A'; c <= maxLetter; c++) {
//				levelLetters[i] = (char)('A' + i);
				parameters.put("courseLetter", String.valueOf(c));
				if (maxLetter == 'A') {
					coursePath = levelPath;
					humanCourseName = getParametrizedAttribute(courseElement, "humanLevelName", parameters);
					simpleCourseName = getParametrizedAttribute(courseElement, "levelName", parameters);
				} else {
					coursePath = levelPath + "/" + getParametrizedAttribute(courseElement, "courseName", parameters);
					humanCourseName = getParametrizedAttribute(courseElement, "humanCourseName", parameters);
					simpleCourseName = getParametrizedAttribute(courseElement, "courseName", parameters);
				}
				parameters.put("simpleCourseName", simpleCourseName);
				initDocumentPath = coursePath + "/" + getParametrizedAttribute(courseElement, "initDocumentName", parameters);
//				System.out.println(coursePath);
				folder = createFolder(coursePath);
				editableByGroups = getParametrizedAttribute(courseElement, "editableByGroups", parameters);
				applyPermissions(folder, editableByGroups);
				
				nodeList = courseElement.getChildNodes();
				for (int i = 0; i < nodeList.getLength(); i++) {
					node = nodeList.item(i);
					if (node.getNodeType() == Node.ELEMENT_NODE) {
						element = (Element)node;
						processXMLElement(element,coursePath,parameters);
					}
				}
				coursesList.add(new Course(humanCourseName,initDocumentPath));
			}
			levelsList.add(coursesList);
		}
//		System.out.println(courseElement.getTagName()+"LevelsList:"+levelsList.size());
		parameters.put(courseElement.getTagName()+"LevelsList", levelsList);
	}

	private void processXMLGroups(Element groupsElement) {
		Node node;
		Element element;
		NodeList nodeList = groupsElement.getChildNodes();
		for (int i = 0; i < nodeList.getLength(); i++) {
			node = nodeList.item(i);
			if (node.getNodeType() == Node.ELEMENT_NODE) {
				element = (Element)node;
				if ("group".equals(element.getTagName())) {
					String groupName = element.getAttribute("name"); 
					createGroup(groupName);
					log("Creado el grupo "+groupName);
				}
			}
		}
	}
	
	private void processXMLRootMenu(Element rootMenuElement) {
		Menu menu = config.getMainMenu();
		MenuItem menuItem;
		
		Node node;
		Element element;
		NodeList nodeList = rootMenuElement.getChildNodes();
		NodeList subNodeList;
		for (int i = 0; i < nodeList.getLength(); i++) {
			node = nodeList.item(i);
			if (node.getNodeType() == Node.ELEMENT_NODE) {
				element = (Element)node;
				if ("menu".equals(element.getTagName())) {
					createMenuItem(menu, element.getAttribute("name"), element.getAttribute("resourcePath"), element.getAttribute("externalURL"));
				} else if ("container".equals(element.getTagName())) {
					//veamos si ya existe primero
					menuItem = null;
					String name = element.getAttribute("name");
					for(MenuItem item : menu.getMenuItems()) {
						if (item.isContainer() && name.equals(item.getName())) {
							menuItem = item;
							break;
						}
					}
					if (menuItem == null) {
						menuItem = MenuItem.createNewMenuContainer(name, (short)(menu.getMenuItems().size()+1));
						menu.getMenuItems().add(menuItem);
					}
					
					subNodeList = element.getChildNodes();
					for (int j = 0; j < subNodeList.getLength(); j++) {
						node = subNodeList.item(j);
						if (node.getNodeType() == Node.ELEMENT_NODE) {
							element = (Element)node;
							if ("menu".equals(element.getTagName())) {
								createMenuItem(menuItem, element.getAttribute("name"), element.getAttribute("resourcePath"), element.getAttribute("externalURL"));
							}
						}
					}
					if (menuItem.getMenuItems() != null && menuItem.getMenuItems().isEmpty()) {
						menu.getMenuItems().remove(menuItem);
						log("El menu-contenedor \""+menuItem.getName()+"\" se eliminará, debido a que estaba quedando vacío.");
					}
				}
			}
		}
		//y el save, cuando? R: se supone que "simplemente funciona" ... ya veremos ...
		factory.commit();
	}
	
	private void createMenuItem(Menu menuContainer, String name, String resourcePath, String externalURL) {
		createMenuItem(menuContainer.getMenuItems(), name, resourcePath, externalURL);
	}
	private void createMenuItem(MenuItem menuContainer, String name, String resourcePath, String externalURL) {
		createMenuItem(menuContainer.getMenuItems(), name, resourcePath, externalURL);
	}
	private void createMenuItem(List<MenuItem> items, String name, String resourcePath, String externalURL) {
		//FIXME: asegurarse que aún MenuItem.createNewMenuButton haga lo mismo que MenuItem.createNewSubmenuButton
		try {
			String dest;
			Resource resource = null;
			if (resourcePath != null && !resourcePath.trim().isEmpty()) {
				resource = findResource(resourcePath);
				if (resource == null) {
					log("Omitiendo el menu \""+name+"\" porque el material de destino no se encontró ("+resourcePath+")");
					return;
				}
			}
			MenuItem menuItem = MenuItem.createNewMenuButton(name, (short)(items.size()+1));
			items.add(menuItem);
			if (resource != null) {
				menuItem.setResourceId(resource.getId());
				dest = resource.toString();
			} else {
				menuItem.setExternalURL(externalURL);
				dest = externalURL;
			}
			factory.getMenuItemDAO().doSave(menuItem);
//			System.out.println("Menu "+name+" => "+dest);
		} catch (Exception e) {
			log("Error creando el menu '"+name+"'",e);
		}
	}
	
	/*
	 * Métodos de registro e inicialización 
	 */
	
	private void initMessages() {
		messages = new ArrayList<String>();
		errors = new ArrayList<String>();
		done = true;
	}
	private void init() throws NoSuchAdapterException {
		initMessages();
		adapter = embeddedResourceManager.findAdapter("LocalAssetAdapter");
		processedPaths = new ArrayList<String>();
		pendingElements = new HashMap<String, Set<ProcessElement>>();
	}
	private void log(String message) {
		messages.add(message);
	}
	private void log(Exception e) {
		errors.add(e.getMessage() == null ? e.toString() : e.getMessage());
	}
	private void log(String message, Exception e) {
		errors.add(message + ". Detalles: <pre>"+(e.getMessage() == null ? e.toString() : e.getMessage())+"</pre>");
	}
	
	
	/*
	 * Métodos básicos
	 */
	private Resource findResource(String fullPath) {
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
			Folder parent = (Folder)findResource(path);
			return parent.getChild(name);
		} catch (Exception e) {
			return null;
		}
	}
	
	/**
	 * Crea el grupo si no existe. Retorna el grupo 
	 * creado u obtenido.
	 * @param groupName
	 * @return
	 */
	private Group createGroup(String groupName) {
		try {
			Group group;
			group = groupManager.findGroup(groupName);
			if (group != null) {
				return group;
			}
			group = groupManager.createNewGroup();
			group.setName(groupName);
			groupManager.saveGroup(group);
			return group;
		} catch (Exception e) {
			log("No se pudo crear el grupo "+groupName,e);
			return null;
		}
	}
	
	private void applyPermissions(Resource resource,String editableByGroups) {
		if (resource != null) {
			Resource parent = resource.getParent();
			if (parent != null && parent.getId() != resource.getId()) {
				try {
					accessControlManager.applyPermission(resource, parent.getPermission());
				} catch (AccessNotAllowedException e) {
					log("No pude aplicar los permisos heredados a "+resource,e);
				}
			}
			String[] groups = editableByGroups.split(",");
			for (String groupName : groups) {
				groupName = groupName.trim();
				if (groupName.isEmpty()) {
					continue;
				}
				Group group = createGroup(groupName);
//				System.out.println(resource.getParent() + "/" + resource + " <= "+groupName);
				try {
					accessControlManager.simpleAddEditor(resource, group);
				} catch (AccessNotAllowedException e) {
					log("No pude agregar como editor el grupo '"+groupName+"' a "+resource,e);
				}
			}
		}
	}
	
	
	/*
	 * Métodos de creación "meta"
	 */
	
	
	
	
	/*
	 * Métodos de creación de recursos atómicos
	 */
	private Folder createFolder(String fullPath) {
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
				log("No se pudo crear la carpeta "+fullPath+" pero en su lugar se creo: "+path+"/"+oldName,e);
			}
			return folder;
		} catch (Exception e) {
			log("No se pudo crear la carpeta "+fullPath,e);
			return null;
		}
	}
	@SuppressWarnings("unchecked")
	private Document createDocument(String fullPath, String title, String templateName) {
		return createDocument(fullPath, title, templateName,new HashMap());
	}
	@SuppressWarnings("unchecked")
	private Document createDocument(String fullPath, String title, String templateName, Map optionalParameters) {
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
			
			String body = parseTemplate(templateName, document, optionalParameters);
			now = new Date();
//			System.out.println(fullPath + " parsed at "+(now.getTime() - time));
			time = now.getTime();
			((VersionedDocumentData)document.getVersionedResourceData()).setBody(body);
			((VersionedDocumentData)document.getVersionedResourceData()).setTitle(title);
			
			resourceManager.save(document);
			resourceManager.publish(document);
			log("Creado documento "+fullPath+" ("+document.getId()+")");
			now = new Date();
//			System.out.println(fullPath + " done at "+(now.getTime() - time));
			time = now.getTime();
			return document;
		} catch (Exception e) {
			log("No se pudo crear el documento "+fullPath+" de template "+templateName,e);
			e.printStackTrace();
			return null;
		}
	}
	private File createFile(String fullPath, String fileName) {
		try {
			File file = (File)createNew(fullPath,"File");
			
			Asset fileAsset = assetSource.getClasspathAsset(TEMPLATE_ASSETS_PATH+fileName);
			UploadedFile uploadedFile = new LocalAssetUploadedFile(fileAsset.getResource());
			((VersionedFileData) file.getVersionedResourceData()).setUploadedFile(uploadedFile);
			
			resourceManager.save(file);
			resourceManager.publish(file);
			log("Creado archivo "+fullPath+" ("+file.getId()+")");
			return file;
		} catch (Exception e) {
			log("No se pudo crear el archivo "+fullPath+" de archivo "+fileName,e);
			e.printStackTrace();
			return null;
		}
	}
	private ContactForm createContactForm(String fullPath) {
		try {
			ContactForm contactForm = (ContactForm)createNew(fullPath,"ContactForm");
			log("Creado formulario de contacto "+fullPath+" ("+contactForm.getId()+")");
			return contactForm;
		} catch (Exception e) {
			log("No se pudo crear el formulario de contacto "+fullPath,e);
			e.printStackTrace();
			return null;
		}
	}
	private PhotoAlbum createPhotoAlbum(String fullPath) {
		try {
			PhotoAlbum photoAlbum = (PhotoAlbum)createNew(fullPath,"PhotoAlbum");
			log("Creado álbum de fotos "+fullPath+" ("+photoAlbum.getId()+")");
			return photoAlbum;
		} catch (Exception e) {
			log("No se pudo crear el álbum de fotos "+fullPath,e);
			e.printStackTrace();
			return null;
		}
	}
	private FormBox createFormBox(String fullPath) {
		try {
			FormBox formBox = (FormBox)createNew(fullPath,"FormBox");
			log("Creado buzón de tareas "+fullPath+" ("+formBox.getId()+")");
			return formBox;
		} catch (Exception e) {
			log("No se pudo crear el buzón de tareas "+fullPath,e);
			e.printStackTrace();
			return null;
		}
	}
	private News createNews(String fullPath,String title, InternalNewsPost ... posts ) {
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
					post.getContent().setText(parseTemplate(internalNewsPost.contentTemplateName,news));
					if (internalNewsPost.moreContentTemplateName == null) {
						post.getMoreContent().setText("");
					} else {
						post.getMoreContent().setText(parseTemplate(internalNewsPost.moreContentTemplateName,news));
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
					log("No se pudo crear el post del diario mural "+fullPath+" ("+news.getId()+") llamado \""+internalNewsPost.title+"\"",e);
				}
				now += 2000L;
			}
			Collections.reverse(news.getPosts());
			resourceManager.save(news);
			log("Creado diario mural "+fullPath+" ("+news.getId()+")");
			return news;
		} catch (Exception e) {
			log("No se pudo crear el diario mural "+fullPath,e);
			e.printStackTrace();
			return null;
		}
	}
	private InternalNewsPost asPost(String title, String contentTemplateName, String moreContentTemplateName) {
		return new InternalNewsPost(title, contentTemplateName, moreContentTemplateName == null || moreContentTemplateName.trim().isEmpty() ? null : moreContentTemplateName);
	}
	
	/*
	 * Métodos internos
	 */
	private String intToLevelName(int levelNumber) {
		switch (levelNumber) {
		case 1:
			return "Primero";
		case 2:
			return "Segundo";
		case 3:
			return "Tercero";
		case 4:
			return "Cuarto";
		case 5:
			return "Quinto";
		case 6:
			return "Sexto";
		case 7:
			return "Séptimo";
		case 8:
			return "Octavo";
		case 9:
			return "Noveno";
		default:
			return "no-level";
		}
	}
	private String getParametrizedAttribute(Element element, String name, Map<String,Object> parameters) {
		String attribute = element.getAttribute(name);
		List<String> keys = new ArrayList<String>(parameters.keySet());
		Collections.sort(keys);
		Collections.reverse(keys);
		String value;
		for (String key : keys) {
			value = parameters.get(key).toString();
			attribute = attribute.replace("$"+key, value);
		}
		return attribute;
	}
	
	private int count = 1;
	
	private Resource createNew(String fullPath, String type) throws UnhandleableException, DatabaseException {
		int lastSlash = fullPath.lastIndexOf("/");
		String path = fullPath.substring(0, lastSlash);
		String name = fullPath.substring(lastSlash+1);
		Folder parent = createFolder(path);
		if (parent == null) {
			throw new UnhandleableException("Could not create parent folder");
		}
//		long time = new Date().getTime();
		Resource resource = resourceManager.createNew(config.getLatestAvailableResourceType(type), parent);
//		System.out.println((count++)+"\t\""+fullPath+"\"\t"+"\""+name+"\"\t"+(new Date().getTime() - time));
		String oldName = resource.getName();
		try {
			resourceManager.rename(resource, name);
		} catch (Exception e) {
			resource.setName(oldName);
			log("No se pudo renombrar el material "+path+"/"+oldName+" a "+name,e);
		}
		return resource;
	}
	private String parseTemplate(String templateName, Resource resource) throws IOException {
		return parseTemplate(templateName, resource,null);
	}
	@SuppressWarnings("unchecked")
	private String parseTemplate(String templateName, Resource resource, Map optionalParameters) throws IOException {
		if (templateName == null || templateName.trim().isEmpty()) {
			return "";
		}
		Asset templateAsset = assetSource.getClasspathAsset(TEMPLATE_ASSETS_PATH+templateName);
		
		TemplateHelper templateHelper = new TemplateHelper(resource);
		if (optionalParameters == null) {
			optionalParameters = new HashMap();
		}
		optionalParameters.put("t", templateHelper);
		ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
		org.apache.tapestry5.ioc.Resource tapestryResource = templateAsset.getResource(); 
		templateService.mergeDataWithStream(tapestryResource.openStream(), byteArrayOutputStream, optionalParameters);
		return byteArrayOutputStream.toString("UTF-8");
	}
	
	private String createEmbeddedResource(Resource resource, String assetName) {
		try {
			Asset embeddedResourceAsset = assetSource.getClasspathAsset(TEMPLATE_ASSETS_PATH+assetName);
			String url = (String)embeddedResourceManager.create(resource.getId(), adapter, EmbeddedResourceTypes.imageType.getName(), EmbeddedResourceTypes.imageType.getVersion(), embeddedResourceAsset);
			log("Creado el embeddedResource "+url);
			return url;
		} catch (Exception e) {
			log("No se pudo crear el embeddedResource "+assetName+" para "+resource.getId(),e);
			return null;
		}
		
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
	public class Course {
		private String name;
		private String fullPath;
		private Course(String name, String fullPath) {
			super();
			this.name = name;
			this.fullPath = fullPath;
		}
		public String getName() {
			return name;
		}
		public String getFullPath() {
			return fullPath;
		}
	}
	public class TemplateHelper {
		private Resource resource;
		
		public TemplateHelper(Resource resource) {
			this.resource = resource;
		}
		public String er(String assetName) {
			return createEmbeddedResource(resource, assetName);
		}
		public String link(String fullPath) {
			try {
				Resource resource = findResource(fullPath);
				if (resource == null) {
					log("No pude encontrar el material "+fullPath,new Exception("-"));
					return "/";
				}
				Link link = pageLinkSource.createPageRenderLinkWithContext(ViewCore.class, resource.getId());
				return link.toURI();
			} catch (Exception e) {
				log("No pude hacer un link al material "+fullPath, e);
				return "/";
			}
		}
		public String link2Post(String newsPath,int index) {
			try {
				Resource resource = findResource(newsPath);
				if (resource == null) {
					log("No pude encontrar el material "+newsPath,new Exception("-"));
					return "/";
				}
				try {
					resource = resourceManager.get(resource);
				} catch (Exception e) {
					resource = null;
				}
				if (resource == null || !(resource instanceof News)) {
					log("El material no es un diario mural: "+newsPath,new Exception("-"));
					return "/";
				}
				News news = (News)resource;
				List<NewsPost> posts = news.getPosts();
				Link link;
				if (posts.size() <= index) {
					log("El post "+index+" no existe en el diario mural: "+newsPath,new Exception("-"));
					link = pageLinkSource.createPageRenderLinkWithContext(ViewCore.class, resource.getId());
				} else {
					link = pageLinkSource.createPageRenderLinkWithContext(ViewPost.class, resource.getId(),posts.get(index).getId());
				}
				return link.toURI();
			} catch (Exception e) {
				log("No pude hacer un link al post "+index+" del material "+newsPath, e);
				return "/";
			}
		}
	}

	private final class ProcessElement {
		Element element;
		String parentPath;
		String fullPath;
		Map<String,Object> parameters;
		public ProcessElement(Element element, String parentPath,Map<String,Object> parameters) {
			this.element = element;
			this.parentPath = parentPath;
			this.parameters = new HashMap<String, Object>(parameters);
			this.fullPath = element.getTagName()+":"+parentPath + "/" + element.getAttribute("name");
		}
		@Override
		public String toString() {
			return fullPath;
		}
		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result
					+ ((fullPath == null) ? 0 : fullPath.hashCode());
			return result;
		}
		@Override
		public boolean equals(Object obj) {
			if (this == obj) {
				return true;
			}
			if (obj == null) {
				return false;
			}
			if (getClass() != obj.getClass()) {
				return false;
			}
			ProcessElement other = (ProcessElement) obj;
			if (fullPath == null) {
				if (other.fullPath != null) {
					return false;
				}
			} else if (!fullPath.equals(other.fullPath)) {
				return false;
			}
			return true;
		}
	}
	
	private enum WellKnownTag {
		UNKNOWED,FOLDER,DOCUMENT,FILE,CONTACTFORM,PHOTOALBUM,NEWS,TEACHERS,STUDENTS,
		HOMEFOLDERTEMPLATE,COURSETEMPLATE,FORMBOX
		;
		static WellKnownTag forName(String value) {
			try {
				return valueOf(value.toUpperCase());
			} catch (Exception e) {
				return UNKNOWED;
			}
		}
	}
}
