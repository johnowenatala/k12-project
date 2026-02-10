package cl.k12.core.services.impl;

import java.text.SimpleDateFormat;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.ioc.Resource;
import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.services.AssetFactory;
import org.apache.tapestry5.services.Request;

import cl.k12.core.services.Configuration;
import cl.k12.core.services.internal.CoreConstants;
import cl.k12.core.services.internal.GeneratedResource;

public class GeneratedAssetFactory implements AssetFactory {

	private Request request;
//	private Configuration configuration;
	private ServiceResources resources;

	public GeneratedAssetFactory(Request request, Configuration configuration, ServiceResources resources) {
		this.request = request;
//		this.configuration = configuration;
		this.resources = resources;
	}

	private String clientURL(Resource resource) {
		if(resource instanceof GeneratedResource) {
			return request.getContextPath() + CoreConstants.GENERATED_RESOURCES_FOLDER + new SimpleDateFormat(CoreConstants.GENERATED_ASSETS_DATE_FORMAT).format(((GeneratedResource)resource).getLastModified()) + "/" + resource.getPath();
		}
		return request.getContextPath() + CoreConstants.GENERATED_RESOURCES_FOLDER + resource.getPath();
	}

	public Asset createAsset(final Resource resource) {
		return new Asset() {
			public Resource getResource() {
				return resource;
			}

			public String toClientURL() {
				return clientURL(resource);
			}

			@Override
			public String toString() {
				return toClientURL();
			}
		};
	}

	public Resource getRootResource() {
		return new GeneratedResource("",resources);
	}

}
