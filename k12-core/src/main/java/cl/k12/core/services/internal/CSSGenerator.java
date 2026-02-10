package cl.k12.core.services.internal;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.internal.services.ContextResource;
import org.apache.tapestry5.ioc.Resource;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.apache.tapestry5.ioc.internal.util.ClasspathResource;
import org.apache.tapestry5.ioc.services.ThreadLocale;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.services.Context;
import org.chenillekit.template.services.FreeMarker;
import org.chenillekit.template.services.TemplateService;

import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.model.entities.GeneratedAsset;
import cl.k12.core.model.entities.ResourceTemplate;
import cl.k12.core.model.entities.Skin;
import cl.k12.core.model.entities.GeneratedAsset.DefaultAssetSource;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;

public class CSSGenerator implements ConcreteGenerator{

	private static String CACHE_DIR = "cache";
	
	private File cache_dir;
	
	private String filePath;

	private Configuration config;

	private DAOFactory factory;
	
	private TemplateService templateService;

    private AssetSource source;
    
	private Context context;
	
	private ThreadLocale locale;
	
	public CSSGenerator(Configuration config, Context context,
			DAOFactory factory, AssetSource source,
			ThreadLocale locale,
			@FreeMarker TemplateService templateService,
			@Inject	@Symbol("tapestry.application-version") final String appVersion
		) {
		this.config = config;
		this.context = context;
		this.factory = factory;
		this.locale = locale;
		this.source = source;
		this.templateService = templateService;
		
		this.cache_dir = context.getRealFile(CACHE_DIR);
	}

	public void setPath(String path) {
		filePath = path;
	}
	
	public void setUrl(URL url) {
	}
	
	public String onFailureClientURL(Exception exception) throws RuntimeException {
		Resource res = new ContextResource(context,"");
		Asset asset = source.getAsset(res, "css/defaultSkin.css",new Locale(""));
		return asset.toClientURL();
	}

	public InputStream openStream() throws IOException {
		Skin skin = config.getSkin();
		GeneratedAsset ga = factory.getGeneratedAssetDAO().getByPath(filePath);
		if(ga == null) {
			throw new K12RuntimeException("Recurso no encontrado");
		}
		// obtenemos el file
		File file = generateCacheFile();
		
		// si lo hay, entonces retornamos este archivo como IS
		if(checkCache(skin.getLastModified(), file)) {
			return new FileInputStream(file);
		}
		//si no, tenemos que crear el archivo y guardarlo en cache
		synchronized (CSSGenerator.class) {
			createCacheFile(file, ga);
//			file = checkCache(skin.getLastModified());
			if(file == null) {
				throw new K12RuntimeException("Recurso no encontrado");
			} else {
				//para finalmente, si todo salio bien, enviarlo
				return new FileInputStream(file);
			}
		}
	}
	
	private boolean checkCache(Date lastModified, File file) {
		if(!file.exists() || (lastModified != null && new Date(file.lastModified()).before(lastModified))) {
			return false;
		} else {
			return true;
		}
	}
	
	private File generateCacheFile() {
		String cacheFilePath = (config.getSite().getId() + "-" + filePath).replaceAll("/", "._.");
		URL url = context.getResource("/" + CACHE_DIR);
        File file;
        if(url.toString().startsWith("jndi")) {
        	file = new File(this.cache_dir.getPath() + "/" + cacheFilePath);
        } else {
        	try {
				file = new File(new URI(url.toURI().toString() + "/" + cacheFilePath));
			} catch (URISyntaxException e) {
				file = new File("/" + CACHE_DIR + "/" + cacheFilePath);
			}            	
        }
        return file;
	}
	
//	private String generateCacheFileName() {
//	    if(url.toString().startsWith("jndi")) {
//	    	cacheFilePath = CACHE_PATH+"/" + CACHE_DIR + "/" + cacheFilePath;            	
//	    } else {
//	    	try {
//				cacheFilePath = url.toURI().toString() + "/" + cacheFilePath;
//			} catch (URISyntaxException e) {
//				cacheFilePath = "/" + CACHE_DIR + "/" + cacheFilePath;  
//			}            	
//	    }
//	    cacheFilePath = cacheFilePath.replaceAll("%20", "\\\\ ");
//		return cacheFilePath;
//	}

	private File createCacheFile(File file, GeneratedAsset ga) {
		FileOutputStream os = null;
		try {
			os = new FileOutputStream(file);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
			throw new K12RuntimeException(e);
		}
		InputStream is = null;
		
		// intentamos obtener el template asociado sl sitio
		ResourceTemplate rt = config.getSkin().getGeneratedAssets().get(ga);
		//si el template es null, obtenemos el por default
		if(rt == null) {
			//si no hay default ni tampoco habia template, entonces tiramos error
			if(ga.getDefaultAsset() == null || ga.getDefaultAssetSource() == null) throw new K12RuntimeException("Recurso no encontrado");
			Asset asset = loadAsset(ga.getDefaultAssetSource(), ga.getPath());
			try {
				is = asset.getResource().openStream();
			} catch (IOException e) {
				e.printStackTrace();
				throw new K12RuntimeException(e);
			}
		} else {
			if(rt.getContent() != null) {
				try {
					is = rt.getContent().getBinaryStream();
				} catch (SQLException e) {
					e.printStackTrace();
					throw new K12RuntimeException(e);
				}
			} else {
				throw new K12RuntimeException("Recurso no encontrado");
			}
		}
		writeCacheFile(is,os);
		try {
			os.flush();
			try {
				os.close();
			} catch (IOException e) {
			}
			try {
				is.close();
			} catch (Exception e) {
			}
		} catch (IOException e) {
			e.printStackTrace();
			throw new K12RuntimeException(e);
		}
		return file;
	}

	private void writeCacheFile(InputStream inputStream, OutputStream outputStream) {
		//agregamos el parametro para la fecha del skin
		Map<String, String> configParams = config.getSkin().getSkinParams();
		Date skinLastModified = config.getSkin().getLastModified() == null ? new Date() : config.getSkin().getLastModified();
		String skinDate = new SimpleDateFormat(CoreConstants.GENERATED_ASSETS_DATE_FORMAT).format(skinLastModified);
		configParams.put(CoreConstants.SKIN_DATE_PARAM_NAME, skinDate);
		
		templateService.mergeDataWithStream(inputStream, outputStream, configParams);
		try {
			outputStream.flush();
		} catch (IOException e) {
			throw new K12RuntimeException(e);
		}
	}
	
	private Asset loadAsset(DefaultAssetSource defaultAssetSource, String path) {
		Resource resource;
		if(defaultAssetSource == DefaultAssetSource.CONTEXT) {
			resource = new ContextResource(context,"");
		} else {
			resource = new ClasspathResource("");
		}
		return source.getAsset(resource, path, locale.getLocale());
	}
	
	public boolean isWriteToOutputStreamDirectly() {
		return false;
	}

	public void writeToOutputStream(OutputStream outputStream) {
		
	}

	//TODO: arreglar este metodo... deberia retornar algo mas decente
	@Override
	public Date getLastModified() {
//		try {
////			Date lastModified = null;
//			Skin skin = config.getSkin();
//			GeneratedAsset ga = factory.getGeneratedAssetDAO().getByPath(filePath);
//			ResourceTemplate rt = skin.getGeneratedAssets().get(ga);
//			if(rt != null) {
//				return rt.getLastModified();
//			}
//		} catch (Exception e) {
//		}
		return config.getSkin().getLastModified();
	}

	@Override
	public boolean checkExists() {
		GeneratedAsset ga = factory.getGeneratedAssetDAO().getByPath(filePath);
		return ga != null;
	}
	
}
