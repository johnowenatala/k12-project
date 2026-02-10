/**
 * $Id: UTPPageCreator.java 3060 2011-05-31 21:38:59Z john $
 */
package cl.k12.sitecreator.pages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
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
import cl.k12.core.model.entities.EmbeddedResourceContainer;
import cl.k12.core.model.entities.Menu;
import cl.k12.core.model.entities.MenuItem;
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
import cl.k12.sitecreator.model.LinkHelper;
import cl.k12.sitecreator.model.LocalAssetUploadedFile;
import cl.k12.sitecreator.model.PopulationException;
import cl.k12.sitecreator.services.PopulatorTemplateService;

/**
 * @author john
 *
 */
public class UTPPageCreator {


	private static final String TEMPLATE_ASSETS_PATH = "cl/k12/sitecreator/templates/utp/";
	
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
	/**
	 * Mapa de nivel => asignaturas
	 */
	@Property(write=false)
	@Persist
	private Map<String,Set<String>> courses;
	
	@Property
	private Site site;

	@Property
	@Persist
	private User admin;
	
	private static String RAW_DATA_SEPARATOR = "|";
	
	@Property 
	private String rawdata;
	
	@Property
	private String level;
	@Property
	private String course;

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
			String message = e.getMessage();
			if (message == null) {
				message = e.getClass().getName();
			}
			introInfo.recordError("Error inesperado: "+message);
			e.printStackTrace();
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
		return rd.success("Seccion de utp generada exitosamente!");
	}
	public Object onReset() {
		reset();
		return introInfoBlock;
	}
	private void reset() {
		admin = null;
		if (courses == null) {
			courses = new TreeMap<String, Set<String>>(LEVEL_ORDER); 
		} else {
			courses.clear();
		}
	}
	
	public List<User> getLocalUsers() {
		return F.flow(userManager.listUsers()).filter(new Predicate<User>() {
			@Override
			public boolean accept(User user) {
				return userManager.isAdmin(user);
			}
		}).toList();
	}
	
	public Collection<String> getLCourses() {
		return courses.get(level);
	}
	
	public String getHostname() {
		return site.getHostnames()[0];
	}
	
	
	private void parseRawData() {
		User adminB = admin;
		reset(); //reset, pero preservemos el admin
		admin = adminB;
		
		Scanner sc = new Scanner(rawdata);
		int lineCount = 0;
		String[] line;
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
				throw new RuntimeException("Falta ingresar el nivel o la asignatura en la linea "+lineCount);
			}
			levelName = line[0].trim();
			courseName = line[1].trim();
			if (!courses.containsKey(levelName)) {
				courses.put(levelName, new TreeSet<String>());
			}
			courses.get(levelName).add(courseName);
		}
	}
	
	private static enum GenerationType {
		TRIMESTRAL,
		SEMESTRAL
	}
	private GenerationType currentType = GenerationType.SEMESTRAL;
	
	/* **
	 * Codigo que hace la generacion del sitio
	 */
	private void generate() throws Exception {
		long time = System.currentTimeMillis(); 
		templateService.init(TEMPLATE_ASSETS_PATH);
		
		final String basePath = "/UTP";
		final Map<String,Object> params = new HashMap<String, Object>();
		final List<LinkHelper> genLevels = new ArrayList<LinkHelper>();
		final List<LinkHelper> genCourses = new ArrayList<LinkHelper>();
		
		
		if (currentType == GenerationType.TRIMESTRAL || currentType == GenerationType.SEMESTRAL) {
			
			final String[] groups;
			final String[] subTitleByGroup;
			if (currentType == GenerationType.TRIMESTRAL) {
				groups = new String[] {"Trimestre I","Trimestre II","Trimestre III"};
				subTitleByGroup = new String[] {"Marzo, Abril, Mayo", "Junio, Julio, Agosto", "Septiembre, Octubre, Noviembre"};
			} else { 
				//semestral
				groups = new String[] {"Primer Semestre","Segundo Semestre"};
				subTitleByGroup = new String[] {"Marzo, Abril, Mayo, Junio, Julio","Agosto, Septiembre, Octubre, Noviembre, Diciembre"};
			}
			
			Menu mainMenu = config.getMainMenu();
			
			MenuItem menuContainer = MenuItem.createNewMenuContainer("UTP", (short)(mainMenu.getMenuItems().size()+1));
			mainMenu.getMenuItems().add(menuContainer);
			hsm.commit();
			
			String groupName;
			String groupSubtitle;
			for (int i = 0; i < groups.length; i++) {
				groupName = groups[i];
				groupSubtitle = subTitleByGroup[i];
				
				log.info("Creando grupo "+groupName);
				final String groupPath = basePath + "/" + groupName;
//				final Resource folder = createFolder(groupPath);
				genLevels.clear();
				for (final String levelName : courses.keySet()) {
					long partialTime = System.currentTimeMillis();
					//para cada nivel
					genCourses.clear();
					final String levelPath = groupPath + "/" + levelName;
					//para cada curso del nivel, un buzon
					for (String courseName : courses.get(levelName)) {
						Resource formBox = createFormBox(levelPath + "/" + courseName, courseName + " / " + levelName + " / " +groupName);
						genCourses.add(new LinkHelper(courseName, formBox));
					}
					//ahora que tenemos todos los buzones del nivel, la página del nivel
					params.put("courses", genCourses);
					Resource level = createDocument(levelPath + "/" + levelName, levelName + ", " +groupName, "level.vml", params);
					genLevels.add(new LinkHelper(levelName,level));
					partialTime = System.currentTimeMillis() - partialTime;
					log.info("Nivel "+levelName+" creado ("+partialTime+" ms).");
				} // fin del nivel
				
				params.put("subtitle", groupSubtitle);
				params.put("levels", genLevels);
				Resource groupIndex = createDocument(groupPath + "/" + groupName, groupName, "group.vml", params);
				//el respectivo boton de menu
				MenuItem menuItem = MenuItem.createNewMenuButton(groupName, (short)(menuContainer.getMenuItems().size()+1));
				menuItem.setResourceId(groupIndex.getId());
				menuContainer.getMenuItems().add(menuItem);
				hsm.commit();
			} // fin del grupo
			
			//TODO: falta el menu
			
		} //fin de generacion trimestral
		
		
		time = System.currentTimeMillis() - time;
		log.info("Tiempo total: "+time + "ms ("+(time/1000)+" s)");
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
//		long now = System.currentTimeMillis();
//		long time = now;
		
		try {
			Document document = (Document)createNew(fullPath,"Document");
			
//			now = System.currentTimeMillis();
//			System.out.println(fullPath + " created at "+(now.getTime() - time));
//			time = now;
			
			if (optionalParameters == null) {
				optionalParameters = new HashMap();
			}
			optionalParameters.put("title", title);
			
			String body = templateService.parseTemplate(templateName, document, optionalParameters);
//			now = System.currentTimeMillis();
//			System.out.println(fullPath + " parsed at "+(now.getTime() - time));
//			time = now;
			((VersionedDocumentData)document.getVersionedResourceData()).setBody(body);
			((VersionedDocumentData)document.getVersionedResourceData()).setTitle(title);
			
			resourceManager.save(document);
			resourceManager.publish(document);
//			now = System.currentTimeMillis();
//			System.out.println(fullPath + " done at "+(now.getTime() - time));
//			time = now;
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
	private FormBox createFormBox(String fullPath, String title) throws PopulationException {
		try {
			FormBox formBox = (FormBox)createNew(fullPath,"FormBox");
			if (title != null && !title.isEmpty()) {
				formBox.setTitle(title);
				resourceManager.save(formBox);
				hsm.commit();
			}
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
			long now = System.currentTimeMillis() - (2000L* posts.length);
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
	
	public static final Comparator<String> LEVEL_ORDER = new Comparator<String>() {
		
		private final Map<String,Integer> cache = new TreeMap<String, Integer>();
		
		@Override
		public synchronized int compare(String o1, String o2) {
			int weight1 = weigh(o1);
			int weight2 = weigh(o2);
			
			return weight1 - weight2;
		}

		private int weigh(String value) {
			if (value == null) {
				return -1;
			}
			Integer weight = cache.get(value); 
			if (weight == null) {
				weight = levelize(value) * 1000 + measureSubGrade(value);
				cache.put(value, weight);
			}
			return weight.intValue();
		}

		
		/**
		 * Mide el nivel (curso) del string
		 * <ul>
		 * <li>Para 1° a 8° Básico retorna el nivel</li>
		 * <li>Para I° a IV° o 1° a 4° Medio retorna el nivel + 10</li>
		 * <li>retorna -1 si value es null</li>
		 * <li>retorna 0 en otros casos</li>
		 * </ul>
		 * @param value
		 * @return
		 */
		private int levelize(String value) {
			if (value == null) {
				return -1;
			}
			int div = value.indexOf('°');
			if (div == -1) {
				return 0;
			}
			String level = value.substring(0, div);
			if (level.length() == 1 && Character.isDigit(level.charAt(0))) {
				int levelDelta = 0;
				if (value.contains("Medio")) {
					levelDelta = 10;
				}
				return level.charAt(0) - '0' + levelDelta;
			}
			if ("I".equals(level)) {
				return 11;
			}
			if ("II".equals(level)) {
				return 12;
			}
			if ("III".equals(level)) {
				return 13;
			}
			if ("IV".equals(level)) {
				return 14;
			}
			return 0;
		}
		
		/**
		 * Mide el subgrado del curso:
		 * 
		 * X° Básico A -> 1,
		 * X° Básico B -> 2,
		 * etc.
		 * Retorna 0 en otros casos.
		 * @param value
		 * @return
		 */
		private int measureSubGrade(String value) {
			if (value == null || value.isEmpty()) {
				return 0;
			}
			value = value.trim();
			char last = value.charAt(value.length()-1);
			if (Character.isUpperCase(last)) {
				return last - 'A' + 1;
			}
			return 0;
		}
	};
}
