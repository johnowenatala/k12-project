package cl.k12.sitecreator.pages;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.sql.Blob;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.apache.tapestry5.OptionGroupModel;
import org.apache.tapestry5.OptionModel;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.IncludeJavaScriptLibrary;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Select;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.HibernateSessionManager;
import org.apache.tapestry5.internal.OptionModelImpl;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.util.AbstractSelectModel;
import org.chenillekit.tapestry.core.encoders.MultipleValueEncoder;
import org.hibernate.LobHelper;

import cl.k12.contactform.ContactFormExtension;
import cl.k12.core.extensions.folder.FolderExtension;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.AccessLevel;
import cl.k12.core.model.EducationType;
import cl.k12.core.model.SupporterType;
import cl.k12.core.model.UserSiteRelationshipType;
import cl.k12.core.model.dao.ExtensionHeaderDAO;
import cl.k12.core.model.dao.ResourceTypeDAO;
import cl.k12.core.model.dao.SiteDAO;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.dao.impl.ResourceTemplateHibernateDAO;
import cl.k12.core.model.dao.impl.SiteConfigurationHibernateDAO;
import cl.k12.core.model.entities.GeneratedAsset;
import cl.k12.core.model.entities.Menu;
import cl.k12.core.model.entities.MenuItem;
import cl.k12.core.model.entities.ResourcePermission;
import cl.k12.core.model.entities.ResourceTemplate;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.SiteConfiguration;
import cl.k12.core.model.entities.Skin;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.UserManager;
import cl.k12.document.DocumentExtension;
import cl.k12.file.EmbeddedFileExtension;
import cl.k12.file.FileExtension;
import cl.k12.formbox.FormBoxExtension;
import cl.k12.news.NewsExtension;
import cl.k12.photoalbum.PhotoAlbumExtension;
import cl.k12.sitecreator.model.GALine;
import cl.k12.sitecreator.model.PasswordGenerator;
import cl.k12.sitecreator.model.SiteType;

@IncludeJavaScriptLibrary( { "SiteGenerator.js" })
public class SingleEmptySiteCreator {

	@Inject
	private PageRenderLinkSource pageLinkSource; 
	
	@Property
	private List<GALine> gaLines;

	@Property
	private String skinParams;
	
	@Component
	private Form create;
	@Component(id = "hostname")
	private TextField hostnameField;
	@Component(id = "supporterType")
	private Select supporterTypeField;

	@SuppressWarnings("unused")
	@Persist(PersistenceConstants.FLASH)
	@Property
	private String successMessage;

	
	@Persist(PersistenceConstants.FLASH)
	@Property
	private SiteType siteType;
	
	@Persist(PersistenceConstants.FLASH)
	@Property
	private Supporter supporter;
	@Persist(PersistenceConstants.FLASH)
	@Property
	private List<EducationType> educationTypes;
	
	@Persist(PersistenceConstants.FLASH)
	@Property
	private SupporterType supporterType;
	@Persist(PersistenceConstants.FLASH)
	@Property
	private String supporterRut;
	@Persist(PersistenceConstants.FLASH)
	@Property
	private List<School> schools;
	private List<School> orphanSchools;

	
	@Persist(PersistenceConstants.FLASH)
	@Property
	private String hostname;
	@Persist(PersistenceConstants.FLASH)
	@Property
	private String name;
	@Persist(PersistenceConstants.FLASH)
	@Property
	private String piwikTrackingCode;

	@Persist(PersistenceConstants.FLASH)
	@Property
	private String siteHostname;

	@Inject
	private HibernateSessionManager hsm;
	@Inject
	private DAOFactory factory;
	@Inject
	private Messages messages;
	@Inject
	private UserManager userManager;

	private List<Site> sites;

	@Property
	private List<GeneratedAsset> paths;
	@Property
	private List<ResourceTemplate> rts;
	
	@Property
	private String adminName;
	@Property
	private String adminLastname;
	/**
	 * Nombre del usuario a usar como admin
	 */
	@Property
	private String username;
	
	/*
	 * CONFIGURACION
	 */

	
	/**
	 * Autocompletacion. Util para basarse en un skin existente
	 */
	private boolean enableAutoComplete = true;
	
	/**
	 * nombre del skin que se usara para autocompletacion. Nótese
	 * que se toma el primer skin que comienza con este string
	 */
	private String skinNameToAutoComplete = "capacitaciones";
	
	private boolean createPiwikSite = false;
	
	/**
	 * Lista de generated assets que se presentarán. Si alguno de estos no
	 * existe, entonces se pedirá que se cree (debe crearse a mano).
	 */
	private List<String> gaFilter = Arrays.asList(
			"css/skin.css",
			"images/arrows.gif",
			"images/background.gif",
			"images/bullet.gif",
			"images/ending.png",
			"images/k12.png",
			"images/layout.png",
			"images/logo.png",
			"images/opening.png",
			"images/option-bottom.png",
			"images/option-side.png",
			"images/right.gif",
			"images/top.png",
			"images/top-extra.png",
			"images/userbtn.gif"
); 
	
	/*
	 * FIN CONFIGURACION
	 */

	private Map<Supporter,String> supporters;
	
	private GALine currentGALine;
	
	public GALine getCurrentGALine() {
		// temporalmente seleccionamos el de santiago, para copiar el skin
		if (enableAutoComplete) {
			for (ResourceTemplate rt : rts) {
				if (rt.getName().startsWith(skinNameToAutoComplete)) {
					if (rt.getGeneratedAsset().equals(
							currentGALine.getGeneratedAsset())) {
						currentGALine.setReusedTemplateId(rt.getId());
						break;
					}
				}
			}
		}
		return currentGALine;
	}
	
	public void setCurrentGALine(GALine currentGALine) {
		this.currentGALine = currentGALine;
	}

	@SuppressWarnings("unused")
	@Property
	private ValueEncoder<GALine> gaEncoder = new ValueEncoder<GALine>() {

		@Override
		public String toClient(GALine value) {
			return String.valueOf(value.getGeneratedAsset().getId());
		}

		@Override
		public GALine toValue(String clientValue) {
			try {
				int key = Integer.parseInt(clientValue);
				for (GALine line : gaLines) {
					if (line.getGeneratedAsset().getId() == key) {
						return line;
					}
				}
			} catch (NumberFormatException e) {
			}
			return null;
		}
		
	};
	

	public List<ResourceTemplate> getCurrentUtilsRts() {
		List<ResourceTemplate> list = new ArrayList<ResourceTemplate>();
		// agregamos uno extra para que no queden listas sin ningún option y además como valor default con value 0
		list.add(new ResourceTemplate());
		for (ResourceTemplate rt : rts) {
			if (rt.getGeneratedAsset().equals(currentGALine.getGeneratedAsset())) {
				list.add(rt);
			}
		}
		return list;
	}
	
	public SelectModel getRtModel() {
			return new ResourceTemplateSelectModel(getCurrentUtilsRts());
	}
	
	public ValueEncoder<Integer> getRtEncoder() {
		return new ValueEncoder<Integer>() {
			public String toClient(Integer obj) {
		    	return obj + "";
		    }

		    public Integer toValue(String string) {
		    	return Integer.parseInt(string);
		    }
		};
	}
	
	
	void onActivate() {
		sites = factory.getSiteDAO().findAll();
		List<GeneratedAsset> allGA = factory.getGeneratedAssetDAO().findAll(); 
		paths = new ArrayList<GeneratedAsset>();
		filterloop:
		for (String path : gaFilter) {			
			for (GeneratedAsset generatedAsset : allGA) {
				if (path.equals(generatedAsset.getPath())) {
					paths.add(generatedAsset);
					continue filterloop;
				}
			}
			create.clearErrors();
			create.recordError("Falta el generated asset para el path "+path);
			break;
		}
		SitedGenericDAO<ResourceTemplate, Integer> rtDAO = factory.getSitedDAO(ResourceTemplateHibernateDAO.class);
		rts = rtDAO.findAll();

		// creamos cada una de las líneas de Generated Assets
		gaLines = new ArrayList<GALine>();
		for (GeneratedAsset ga : paths) {
			GALine line = new GALine();
			line.setGeneratedAsset(ga);
			gaLines.add(line);
		}
		orphanSchools = factory.getSiteDAO().findOrphanSchools();
		// List<GeneratedAsset> assets =
		// factory.getGeneratedAssetDAO().findAll();
		// paths = new ArrayList<String>();
		// for (GeneratedAsset generatedAsset : assets) {
		// paths.add(generatedAsset.getId()+":"+generatedAsset.getPath());
		// }
	}

	void onPrepareForRenderFromCreate() {
		piwikTrackingCode = "TMP-" + (sites.size() + 1);
		siteType = SiteType.SCHOOL;
		educationTypes = new ArrayList<EducationType>();
		// adminGroup = "Administradores";
		// moderatedGroup = "Moderados";
		// moderatorGroup = "Moderadores";
	}

	void onValidateFormFromCreate() {
		SiteDAO siteDAO = factory.getSiteDAO();
		siteHostname = hostname + ".k12.cl";
		if (siteDAO.findByHostname(siteHostname) != null) {
			create.recordError(hostnameField, "Ya hay un sitio " + siteHostname);
		}
		if (isCreatingSupporter()) {
			if (supporterType == null) {
				create.recordError(supporterTypeField, "Para un sostenedor hay que elegir un tipo");
			}
		}
	}

	Object onSuccessFromCreate() {
		String password = generatePassword();
		try {
			Date now = new Date();
			Site site = null; //new Site(name, new String[] { siteHostname }, googleTrackingCode);
			if (isCreatingSchool() ) {
				School school = new School(name, new String[] { siteHostname });
				if (supporter != null) {
					school.setSupporter(supporter);
				}
				school.getEducationTypes().addAll(educationTypes);
				
				site = school;
			} else {
				Supporter supporter = new Supporter(name, new String[] { siteHostname }, supporterType);
				supporter.setRut(supporterRut);
				supporter.getSchools().addAll(schools);
				
				site = supporter;
			}
			site.setWebTrackingCode(piwikTrackingCode);
			SiteDAO siteDAO = factory.getSiteDAO();
			siteDAO.doSave(site);
			
			siteDAO.doSave(site);
			
			User admin = new User();
			admin.setFirstName(adminName);
			admin.setLastName(adminLastname);
			admin.setUsername(username);
			admin.setPlainPassword(password);
			factory.getUserDAO().doSave(admin);
			userManager.relate(admin, site, UserSiteRelationshipType.ADMINISTRATOR);

			Menu menu = new Menu(new ArrayList<MenuItem>());
			factory.getMenuDAO().doSave(menu);

			Skin skin = new Skin(now);
			if (skinParams == null) {
				skinParams = "";
			}
			Scanner sc = new Scanner(skinParams);
			String sline;
			String key;
			String value;
			String[] values;
			while (sc.hasNextLine()) {
				sline = sc.nextLine();
				if (sline.contains("/")) {
					values = sline.split("/");
					if (values.length >= 2) {
						key = values[0];
						value = values[1];
						if (!isEmpty(key) && !isEmpty(value)) {
							skin.getSkinParams().put(key,value);
						}
					}
				}
			}
			SitedGenericDAO<ResourceTemplate, Integer> rtDAO = factory.getSitedDAO(ResourceTemplateHibernateDAO.class);

			LobHelper lobHelper = hsm.getSession().getLobHelper();
			InputStream is = null;
			long length = 0;
			
			for (GALine line : gaLines) {
				if (line.isUse() && !isEmpty(line.getResourceTemplateName())
						&& (line.getReusedTemplateId() > 0 || line.getFile() != null)) {
					ResourceTemplate rt = new ResourceTemplate();
					rt.setGeneratedAsset(line.getGeneratedAsset());
					rt.setName(line.getResourceTemplateName());
					rt.setLastModified(now);
					if (line.getReusedTemplateId() > 0) {
						Blob sourceBlob = factory.getSitedDAO(ResourceTemplateHibernateDAO.class).doRetrieve(line.getReusedTemplateId(), false).getContent();
						is = sourceBlob.getBinaryStream();
						length = sourceBlob.length();
					} else {
						is = line.getFile().getStream();
						length = line.getFile().getSize();
					}
					Blob bob = lobHelper.createBlob(asByteArray(is, length));
					rt.setContent(bob);
					rtDAO.doSave(rt);
					skin.getGeneratedAssets().put(line.getGeneratedAsset(), rt);
				}
			}
			factory.getSkinDAO().doSave(skin);

			SiteConfiguration config = new SiteConfiguration(site, menu, skin);
			factory.getSitedDAO(SiteConfigurationHibernateDAO.class).doSave(config);

			site.setConfiguration(config);

			ExtensionHeaderDAO hDAO = factory.getExtensionHeaderDAO();
			ResourceTypeDAO rDAO = factory.getResourceTypeDAO();

			site.addExtension(hDAO.findBy(FolderExtension.header.getName(), (short) 1)); // 1
			site.addExtension(hDAO.findBy(DocumentExtension.header.getName(), (short) 1)); // 2
			site.addExtension(hDAO.findBy(FileExtension.header.getName(), (short) 1)); // 3
			site.addExtension(hDAO.findBy(EmbeddedFileExtension.header.getName(), (short) 1)); // 4
			site.addExtension(hDAO.findBy(PhotoAlbumExtension.header.getName(), (short) 1)); // 5
			site.addExtension(hDAO.findBy(NewsExtension.header.getName(), (short) 1)); // 6
			site.addExtension(hDAO.findBy(ContactFormExtension.header.getName(), (short) 1)); // 10
			site.addExtension(hDAO.findBy(FormBoxExtension.header.getName(), (short) 1)); // 12

			ResourceType fType = rDAO.findBy(cl.k12.core.extensions.folder.ResourceTypes.folderType.getName(),
					(short) 1); // 1

			site.activate(site.addResourceType(fType)); // 1
			site.activate(site.addResourceType(rDAO.findBy(cl.k12.document.ResourceTypes.documentType.getName(),
					(short) 1))); // 2
			site.activate(site.addResourceType(rDAO.findBy(cl.k12.file.ResourceTypes.fileType.getName(), (short) 1))); // 3
			site.activate(site.addResourceType(rDAO.findBy(cl.k12.photoalbum.ResourceTypes.photoAlbumType.getName(),
					(short) 1))); // 6
			site.activate(site.addResourceType(rDAO.findBy(cl.k12.news.ResourceTypes.newsType.getName(), (short) 1))); // 7
			site.activate(site.addResourceType(rDAO.findBy(cl.k12.contactform.ResourceTypes.contactFormType.getName(), (short) 1))); // 8
			site.activate(site.addResourceType(rDAO.findBy(cl.k12.formbox.ResourceTypes.formBoxType.getName(), (short) 1))); // 9

			siteDAO.doSave(site);

			// ResourcePermission rp = new ResourcePermission()

			Folder f = new Folder();
			f.setType(fType);
			f.setSite(site);
			f.setName("Papelera");
			f.setCreatedAt(now);
			f.setLastModified(now);
			f.setPublishedDate(now);
			f.setPermission(new ResourcePermission(AccessLevel.VIEW, AccessLevel.VIEW, admin));
			factory.getFolderDAO().doSave(f);
			f.setParent(f);
			factory.getFolderDAO().doSave(f);
			site.setTrashFolder(f);

			f = new Folder();
			f.setType(fType);
			f.setSite(site);
			f.setName(name != null ? name : ("[Inicio "+siteHostname+"]"));
			f.setCreatedAt(now);
			f.setLastModified(now);
			f.setPublishedDate(now);
			f.setPermission(new ResourcePermission(AccessLevel.VIEW, AccessLevel.VIEW, admin));
			factory.getFolderDAO().doSave(f);
			f.setParent(f);
			factory.getFolderDAO().doSave(f);
			site.setRootFolder(f);

			siteDAO.doSave(site);

			factory.commit();

			// ahora asignamos un id de piwik:
			// https://huidobro.k12.cl/piwik/index.php?module=API&method=SitesManager.addSite&siteName=prueba1.k12.cl&urls[0]=http://prueba1.k12.cl&format=xml&token_auth=34249f0b0ec8cfc980c0d6906f32fd53
			// <result>148</result> // xml
			// {"value":145} //json //[9]-length-1 => Integer
			//
			if (createPiwikSite) {
				URL url = new URL("http://huidobro.k12.cl/piwik/index.php?module=API&method=SitesManager.addSite&siteName="+siteHostname+"&urls[0]=http://"+siteHostname+"&format=json&token_auth=34249f0b0ec8cfc980c0d6906f32fd53");
				Scanner scanner = new Scanner(url.openStream());
				String line = scanner.nextLine();
				String piwikId = line.substring(9, line.length()-1);
				
				System.out.println("Asignando piwikId "+piwikId+" para sitio "+hostname);
				
				site.setWebTrackingCode(piwikId);
				
				siteDAO.doSave(site);
				
				factory.commit();
			}
			
//			Object returnx = pageLinkSource.createPageRenderLinkWithContext(SitePopulator.class, siteHostname);
//			Object returnx = pageLinkSource.createPageRenderLink(Index.class);
			
			// site.setConfiguration(config);
			successMessage = "Se creo el sitio \"" + name + "\" en \""+ siteHostname +"\":http://" + siteHostname +". Usuario: "+username+",  pass: "+password;
			name = "";
			hostname = "";
			return null;
		} catch (Exception e) {
			factory.rollback();
			create.recordError(e.getLocalizedMessage());
			e.printStackTrace();
			return null;
		}
	}
	private byte[] asByteArray(InputStream in, long length) throws IOException {
		if (length >= Integer.MAX_VALUE) {
			throw new RuntimeException("Could not manage files longer than "+Integer.MAX_VALUE + "bytes (trying with "+length+"bytes)");
		}
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		byte[] buff = new byte[2048];
		int read = 0;
		while ((read = in.read(buff)) > 0) {
			out.write(buff, 0, read);
		}
		in.close();
		out.close();
		return out.toByteArray();
	}

	private static boolean isEmpty(String s) {
		return s == null || s.isEmpty() || s.trim().isEmpty();
	}
	
	public Map<Supporter,String> getSupportersModel() {
		if (supporters == null) {
			List<Supporter> sups = factory.getSiteDAO().findAllSupporters();
			supporters = new HashMap<Supporter, String>();
			for (Supporter supporter : sups) {
				supporters.put(supporter, supporter.getName() + " ("+ supporter.getHostnames()[0] +")");
			}
		}
		return supporters;
	}

	public boolean isCreatingSchool() {
		return !isCreatingSupporter();
	}
	public boolean isCreatingSupporter() {
		return siteType == SiteType.SUPPORTER;
	}
	public SiteType getSchoolSiteType() {
		return SiteType.SCHOOL;
	}
	public SiteType getSupporterSiteType() {
		return SiteType.SUPPORTER;
	}
	
	@Property
	private MultipleValueEncoder<EducationType> educationTypesEncoder = new MultipleValueEncoder<EducationType>() {
		
		@Override
		public List<EducationType> toValue(String[] clientValues) {
			List<EducationType> values = new ArrayList<EducationType>();
			EducationType type;
			for (String stringValue : clientValues) {
				try {
					type = EducationType.valueOf(stringValue);
					values.add(type);
				} catch (Exception e) {
				}
			}
			return values;
		}
		
		@Override
		public String toClient(EducationType type) {
			return type.name();
		}
	};
	
	public Map<EducationType,String> getEducationTypesModel() {
//		return Arrays.asList(EducationType.values());
		Map<EducationType,String> model = new EnumMap<EducationType, String>(EducationType.class);
		for (EducationType type : EducationType.values()) {
			model.put(type, type.name()+" ("+messages.get(type.name())+")");
		}
		return model;
	}

	@Property
	private MultipleValueEncoder<School> schoolsEncoder = new MultipleValueEncoder<School>() {
		
		@Override
		public List<School> toValue(String[] clientValues) {
			List<School> values = new ArrayList<School>();
			int id = 0;
			for (String stringValue : clientValues) {
				try {
					id = Integer.parseInt(stringValue);
				} catch (Exception e) {
					continue;
				}
				for (School school : orphanSchools) {
					if (school.getId() == id) {
						values.add(school);
						break;
					}
				}
			}
			return values;
		}
		
		@Override
		public String toClient(School school) {
			return String.valueOf(school.getId());
		}
	};
	
	public List<School> getSchoolsModel() {
		return orphanSchools;
	}
	
	
	public class ResourceTemplateSelectModel extends AbstractSelectModel {

	    private Collection<ResourceTemplate> list;

	    public ResourceTemplateSelectModel(Collection<ResourceTemplate> list) {
	        this.list = list;
	    }

	    public void addOptionGroup(String label, boolean disabled, List<ResourceTemplate> options) {
	    }

	    public List<OptionGroupModel> getOptionGroups() {
	        return null;
	    }

	    public List<OptionModel> getOptions() {
	        List<OptionModel> optionModelList = new ArrayList<OptionModel>();
	        for (ResourceTemplate obj : list) {
	            optionModelList.add(new OptionModelImpl(obj.getName(),obj.getId()));
	        }
	        return optionModelList;
	    }

	}

	private String generatePassword() {
		return PasswordGenerator.next(6);
	}
	@OnEvent(component = "username", value = "blur")
	public JSONObject onBlurEvent(String value) {
		boolean available = !userManager.existsUsername(value);
		return new JSONObject().put("available", available);
	}
}
