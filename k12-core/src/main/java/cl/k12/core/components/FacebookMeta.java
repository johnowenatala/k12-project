/**
 * $Id: FacebookMeta.java 3004 2011-04-29 22:39:24Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.InjectContainer;
import org.apache.tapestry5.ioc.Resource;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.AssetFactory;
import org.apache.tapestry5.services.BaseURLSource;
import org.apache.tapestry5.services.Request;

import cl.k12.core.annotations.GeneratedProvider;
import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.util.SafeCast;

/**
 * @author raul
 *
 */
public class FacebookMeta {
	
	private static final String FB_APP_ID = "184645208250382";
	private static final String IMAGE_PATH = "images/officialLogo.png";

	@InjectContainer
	private Layout layout;
	
	@Inject
	private SiteLoader siteLoader;
	
	@Inject
	private Request request;
	
	@Inject
	@GeneratedProvider
	private AssetFactory generatedAssetFactory;
	
	@Inject
	private BaseURLSource baseURLSource;
	
	void beginRender(MarkupWriter writer) {
		String path = request.getPath();
		Site site = siteLoader.getThisSite();

		writer.element("meta", "property", "fb:app_id", "content", FB_APP_ID);
		writer.end();
		
		writer.element("meta", "property", "og:site_name", "content", site.getName());
		writer.end();

		writer.element("meta", "property", "og:title", "content", layout.getTitle());
		writer.end();
		
		writer.element("meta", "property", "og:url", "content", baseURLSource.getBaseURL(false) + request.getPath());
		writer.end();

		if ("/".equals(path)) {
			String image = getOpenGraphImage();
			if (image != null) {
				writer.element("meta", "property", "og:image", "content", image);
				writer.end();
			}
		}

		String type = "";
		if (!"/".equals(path)) {
			type = "article";
		} else if (SafeCast.is(site, School.class)) {
			type = "school";
		} else if (SafeCast.is(site, Supporter.class)) {
			type = "non_profit";
		} else {
			type = "company";
		}
		
		writer.element("meta", "property", "og:type", "content", type);
		writer.end();
		
	}
	
	private String getOpenGraphImage() {
		Resource gr = generatedAssetFactory.getRootResource().forFile(IMAGE_PATH);
		if (gr.exists()) {
			Asset asset = generatedAssetFactory.createAsset(gr);
			return baseURLSource.getBaseURL(false) + asset.toClientURL();
		}
		return null;
	}
	
}
