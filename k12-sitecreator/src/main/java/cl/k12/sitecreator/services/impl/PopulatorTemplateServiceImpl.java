/**
 * $Id: PopulatorTemplateServiceImpl.java 3013 2011-05-05 13:29:20Z john $
 */
package cl.k12.sitecreator.services.impl;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.chenillekit.template.services.TemplateService;
import org.chenillekit.template.services.Velocity;
import org.slf4j.Logger;

import cl.k12.core.exceptions.NoSuchAdapterException;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.pages.ViewCore;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.file.EmbeddedResourceTypes;
import cl.k12.news.entities.News;
import cl.k12.news.entities.NewsPost;
import cl.k12.news.pages.ViewPost;
import cl.k12.sitecreator.model.TemplateException;
import cl.k12.sitecreator.services.PopulatorTemplateService;

/**
 * @author john
 *
 */
public class PopulatorTemplateServiceImpl implements PopulatorTemplateService {


//	@Inject
	private AssetSource assetSource;
//	@Inject @Velocity
	private TemplateService templateService;
//	@Inject
	private PageRenderLinkSource pageLinkSource; 
//	@Inject
	private ResourceManager resourceManager;
//	@Inject
	private EmbeddedResourceManager embeddedResourceManager;
//	@Inject
	private Logger log;
//	@Inject
	private Configuration config;
	
	private String TEMPLATE_ASSETS_PATH;
	

	private EmbeddedResourceAdapter adapter;
	private Map<String,Resource> resourceCache;
	
	/*
	 * 
		adapter = embeddedResourceManager.findAdapter("LocalAssetAdapter");
	 */
	
	public PopulatorTemplateServiceImpl(AssetSource assetSource, @Velocity TemplateService templateService, PageRenderLinkSource pageLinkSource,
			ResourceManager resourceManager, EmbeddedResourceManager embeddedResourceManager, Logger log, Configuration config) {
		this.assetSource = assetSource;
		this.templateService = templateService;
		this.pageLinkSource = pageLinkSource;
		this.resourceManager = resourceManager;
		this.embeddedResourceManager = embeddedResourceManager;
		this.log = log;
		this.config = config;
		resourceCache = new TreeMap<String, Resource>();
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.sitecreator.services.impl.PopulatorTemplateService#init(java.lang.String)
	 */
	@Override
	public void init(String templateAssetsPath) throws NoSuchAdapterException {
		TEMPLATE_ASSETS_PATH = null;
		adapter = embeddedResourceManager.findAdapter("LocalAssetAdapter");
		TEMPLATE_ASSETS_PATH = templateAssetsPath;
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.sitecreator.services.impl.PopulatorTemplateService#parseTemplate(java.lang.String, cl.k12.core.model.entities.Resource)
	 */
	@Override
	public String parseTemplate(String templateName, Resource resource) throws TemplateException {
		return parseTemplate(templateName, resource,null);
	}

	/* (non-Javadoc)
	 * @see cl.k12.sitecreator.services.impl.PopulatorTemplateService#parseTemplate(java.lang.String, cl.k12.core.model.entities.Resource, java.util.Map)
	 */
	@Override
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public String parseTemplate(String templateName, Resource resource, Map optionalParameters) throws TemplateException {
		if (TEMPLATE_ASSETS_PATH == null) {
			throw new IllegalStateException("El servicio no ha sido inicializado con el path de assets");
		}
		if (templateName == null || templateName.trim().isEmpty()) {
			return "";
		}
		Asset templateAsset = assetSource.getClasspathAsset(TEMPLATE_ASSETS_PATH+templateName);
		
		TemplateHelper templateHelper = new TemplateHelper(resource);
		if (optionalParameters == null) {
			optionalParameters = new HashMap();
		}
		optionalParameters.put("t", templateHelper);
		try {
			ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
			org.apache.tapestry5.ioc.Resource tapestryResource = templateAsset.getResource(); 
			templateService.mergeDataWithStream(tapestryResource.openStream(), byteArrayOutputStream, optionalParameters);
			return byteArrayOutputStream.toString("UTF-8");
		} catch (Exception e) {
			Exception source = e;
			Throwable cause;
			cause = source.getCause();
			//si en algun momento la razon de fallo fue una template exception, entregamos esta excepcion simplemente.
			while (cause != null && cause != source) {
				if (cause instanceof TemplateException) {
					throw (TemplateException) cause;
				}
				cause = source.getCause();
			}
			throw new TemplateException(e);
		}
	}
	

	private String createEmbeddedResource(Resource resource, String assetName) throws TemplateException {
		try {
			Asset embeddedResourceAsset = assetSource.getClasspathAsset(TEMPLATE_ASSETS_PATH+assetName);
			String url = (String)embeddedResourceManager.create(resource.getId(), adapter, EmbeddedResourceTypes.imageType.getName(), EmbeddedResourceTypes.imageType.getVersion(), embeddedResourceAsset);
			return url;
		} catch (Exception e) {
			throw new TemplateException("No se pudo crear el embeddedResource "+assetName+" para "+resource.getId(),e);
		}
		
	}
	

	private Resource findResource(String fullPathOrId) {
		Resource resource = fromCache(fullPathOrId);
		if (resource != null) {
			return resource;
		}
		try {
			long rId = Long.parseLong(fullPathOrId);
			resource = resourceManager.getAnyVersion(rId);
			putOnCache(fullPathOrId, resource);
			return resource;
		} catch (NumberFormatException e) {
		}
		//no era un id ... probemos con path a la manera antigua
		return rFindResource(fullPathOrId);
	}
	
	private Resource rFindResource(String fullPath) {
		try {
			Resource resource = fromCache(fullPath);
			if (resource != null) {
				return resource;
			}
			if (fullPath.endsWith("/")) {
				fullPath = fullPath.substring(0, fullPath.length()-1);
			}
			if (fullPath.isEmpty()) {
				return config.getRootFolder();
			}
			int lastSlash = fullPath.lastIndexOf("/");
			String path = fullPath.substring(0, lastSlash);
			String name = fullPath.substring(lastSlash+1);
			Folder parent = (Folder)rFindResource(path);
			resource = parent.getChild(name);

			putOnCache(fullPath, resource);
			return resource;
		} catch (Exception e) {
			throw new RuntimeException("No pude encontrar el material "+fullPath,e);
			//no se encontro
//			return null;
		}
	}

	private Resource fromCache(String pathOrId) {
		if (resourceCache.containsKey(pathOrId)) {
			return resourceCache.get(pathOrId);
		}
		return null;
	}
	private void putOnCache(String pathOrId, Resource resource) {

		resourceCache.put(pathOrId, resource);
	}
	
	public class TemplateHelper {
		private Resource resource;
		
		public TemplateHelper(Resource resource) {
			this.resource = resource;
		}
		public String er(String assetName) {
			try {
				return createEmbeddedResource(resource, assetName);
			} catch (TemplateException e) {
				throw new RuntimeException(e);
				//return null;
			}
		}
		public String link(String fullPath) {
			try {
				Resource resource = findResource(fullPath);
//				if (resource == null) {
//					log("No pude encontrar el material "+fullPath,new Exception("-"));
//					return "/";
//				}
				Link link = pageLinkSource.createPageRenderLinkWithContext(ViewCore.class, resource.getId());
				return link.toURI();
			} catch (Exception e) {
//				log("No pude hacer un link al material "+fullPath, e);
				throw new RuntimeException("No pude hacer un link al material "+fullPath,e);
			}
		}
		public String link2Post(String newsPath,int index) {
			try {
				Resource resource = findResource(newsPath);
//				if (resource == null) {
//					log("No pude encontrar el material "+newsPath,new Exception("-"));
//					return "/";
//				}
				try {
					resource = resourceManager.get(resource);
				} catch (Exception e) {
					resource = null;
				}
				if (resource == null || !(resource instanceof News)) {
					throw new Exception("El material no es un diario mural: "+newsPath);
//					log("El material no es un diario mural: "+newsPath,new Exception("-"));
//					return "/";
				}
				News news = (News)resource;
				List<NewsPost> posts = news.getPosts();
				Link link;
				if (posts.size() <= index) {
//					throw new Exception("El post "+index+" no existe en el diario mural: "+newsPath);
					log.warn("El post "+index+" no existe en el diario mural: "+newsPath);
//					log("El post "+index+" no existe en el diario mural: "+newsPath,new Exception("-"));
					link = pageLinkSource.createPageRenderLinkWithContext(ViewCore.class, resource.getId());
				} else {
					link = pageLinkSource.createPageRenderLinkWithContext(ViewPost.class, resource.getId(),posts.get(index).getId());
				}
				return link.toURI();
			} catch (Exception e) {
				throw new RuntimeException("No pude hacer un link al post "+index+" del material "+newsPath, e);
//				return "/";
			}
		}
	}
}
