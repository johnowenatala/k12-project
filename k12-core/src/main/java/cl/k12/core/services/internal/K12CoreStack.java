/**
 * $Id: K12CoreStack.java 2537 2010-12-03 21:09:31Z raul $
 */
package cl.k12.core.services.internal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.services.javascript.JavaScriptStack;
import org.apache.tapestry5.services.javascript.StylesheetLink;

/**
 * 
 */
public class K12CoreStack implements JavaScriptStack {

	private List<Asset> javaScriptAssets = new ArrayList<Asset>();
	
	private List<StylesheetLink> stylesheets = new ArrayList<StylesheetLink>();
	
	/**
	 * 
	 */
	public K12CoreStack(AssetSource assetSource) {
		javaScriptAssets.add(assetSource.getExpandedAsset("${core.js}/core.js"));
		stylesheets.add(new StylesheetLink(assetSource.getExpandedAsset("${core.css}/core.css")));
		stylesheets.add(new StylesheetLink(assetSource.getExpandedAsset("${core.css}/baseStyle.css")));
	}
	
	/* (non-Javadoc)
	 * @see org.apache.tapestry5.services.javascript.JavaScriptStack#getInitialization()
	 */
	@Override
	public String getInitialization() {
		return null;
	}

	/* (non-Javadoc)
	 * @see org.apache.tapestry5.services.javascript.JavaScriptStack#getJavaScriptLibraries()
	 */
	@Override
	public List<Asset> getJavaScriptLibraries() {
		return javaScriptAssets;
	}

	/* (non-Javadoc)
	 * @see org.apache.tapestry5.services.javascript.JavaScriptStack#getStacks()
	 */
	@Override
	public List<String> getStacks() {
		return Collections.emptyList();
	}

	/* (non-Javadoc)
	 * @see org.apache.tapestry5.services.javascript.JavaScriptStack#getStylesheets()
	 */
	@Override
	public List<StylesheetLink> getStylesheets() {
		return stylesheets;
	}

}
