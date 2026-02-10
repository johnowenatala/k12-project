package cl.k12.core.services.internal;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.sql.SQLException;
import java.util.Date;
import java.util.Locale;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.internal.services.ContextResource;
import org.apache.tapestry5.ioc.Resource;
import org.apache.tapestry5.ioc.internal.util.ClasspathResource;
import org.apache.tapestry5.ioc.services.ThreadLocale;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.services.Context;

import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.model.entities.GeneratedAsset;
import cl.k12.core.model.entities.ResourceTemplate;
import cl.k12.core.model.entities.Skin;
import cl.k12.core.model.entities.GeneratedAsset.DefaultAssetSource;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;

public class ImageGenerator implements ConcreteGenerator{
	
	private String filePath;

	private Configuration config;

	private DAOFactory factory;
	
//	private TemplateService templateService;

    private AssetSource source;
    
	private Context context;
	
	private ThreadLocale threadLocale;
	
	public ImageGenerator(Configuration config, Context context,
			DAOFactory factory, AssetSource source, ThreadLocale threadLocale) {
		this.config = config;
		this.context = context;
		this.factory = factory;
		this.source = source;
		this.threadLocale = threadLocale;
//		this.templateService = templateService;
	}

	public void setPath(String path) {
		filePath = path;
	}
	
	public void setUrl(URL url) {
	}
	
	public String onFailureClientURL(Exception exception) throws RuntimeException {
		Resource res = new ContextResource(context,"");
		Asset asset = source.getAsset(res, "${core.images}/1x1.gif",new Locale(""));
		return asset.toClientURL();
	}

	public InputStream openStream() throws IOException {
		Skin skin = config.getSkin();
		GeneratedAsset ga = factory.getGeneratedAssetDAO().getByPath(filePath);
		if(ga == null) {
			throw new K12RuntimeException("Recurso no encontrado");
		}
		ResourceTemplate rt = skin.getGeneratedAssets().get(ga);
		if(rt != null) {
			try {
				return rt.getContent().getBinaryStream();
			} catch (SQLException e) {
				throw new K12RuntimeException("Recurso no encontrado");
			}
		} else if(ga.getDefaultAsset() != null && ga.getDefaultAssetSource() != null) {
			Asset asset = loadAsset(ga.getDefaultAssetSource(), ga.getDefaultAsset());
			return asset.getResource().openStream();
		}
		throw new K12RuntimeException("Recurso no encontrado");
	}
	
	private Asset loadAsset(DefaultAssetSource defaultAssetSource, String path) {
		Resource resource;
		if(defaultAssetSource == DefaultAssetSource.CONTEXT) {
			resource = new ContextResource(context,"");
		} else {
			resource = new ClasspathResource("");
		}
		return source.getAsset(resource, path, threadLocale.getLocale());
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
