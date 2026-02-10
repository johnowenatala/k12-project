package cl.k12.core.components;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.AfterRender;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.corelib.base.AbstractTextField;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.services.SymbolSource;
import org.apache.tapestry5.ioc.services.ThreadLocale;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.services.ClasspathAssetAliasManager;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.model.entities.Resource;
import cl.k12.core.services.ServiceLocator;
import cl.k12.core.services.internal.GeneratedResource;

@Import(library="classpath:/${ck.components}/fckeditor/fckeditor.js")
public class K12Editor extends AbstractTextField {
	
	@Parameter(allowNull=false,required=true)
	private Resource resource;

	@Parameter(defaultPrefix="literal",value="560px")
	private String width;

	@Parameter(defaultPrefix="literal",value="450px")
	private String height;
	
//	@SuppressWarnings("unused")
//	@Property
//	@Inject
//	@Path("K12Editor.js")
//	private Asset configuration;
	
//	@SuppressWarnings("unused")
//	@Component(parameters = { "value=value","width=prop:width","height=prop:height","customConfiguration=configuration","toolbarSet=k12EditorToolbar" })
//	private Editor editor;

	@Inject
	private ClasspathAssetAliasManager cpam;

	@Inject
	private SymbolSource symbolSource;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	@Inject
	private ThreadLocale locale;

	@Inject
	private AssetSource assetSource;
	
	@Inject
	private ServiceLocator locator;

	private String value;
	
	@Override
	protected final void writeFieldTag(MarkupWriter writer, String value)
	{
		// At it's most basic level, editor should function as a textarea.
		writer.element("textarea",
				"name", getControlName(),
				"id", getClientId(),
				"cols", getWidth());

		// Save until needed in afterRender().
		this.value = value;
	}

	@AfterRender
	final void afterRender(MarkupWriter writer)
	{
		if (value != null) writer.write(value);
		writer.end();
		writeScript();
	}

	final void writeScript()
	{
		String editorVar = "editor_" + getClientId().replace(':', '_').replace('-', '_');

		String fckEditorBasePath = cpam.toClientURL(symbolSource.expandSymbols("${ck.components}")) + "/fckeditor/";

		javaScriptSupport.addScript("var %s = new FCKeditor('%s');", editorVar, getClientId());
		javaScriptSupport.addScript("%s.BasePath = '%s';", editorVar, fckEditorBasePath);

		/*
		 * FCK loads itself via an iframe, in which its own html file is loaded that
		 * takes care of bootstrapping the editor (which includes loading any custom
		 * config files). This html file is stored on the classpath and when it loads
		 * custom config files, it receives a relative name. The path of the html
		 * file is:
		 *
		 * org/apache/tapestry/commons/jslibs/scripts/fckeditor/editor/fckeditor.html
		 *
		 * Now when that page is loaded in the iframe, it will load the configuration
		 * file by writing out a new script tag using the path it receives, which is
		 * relative. Because the path is relative tapestry interprets the config file
		 * to be a relative asset on the classpath (relative to the html file). So
		 * it looks for this on the classpath:
		 *
		 * org/apache/tapestry/commons/jslibs/scripts/fckeditor/editor/myeditor.js
		 *
		 * Instead of something like:
		 *
		 * /MyApp/myeditor.js
		 *
		 * The following hack mangles the URL by appending the interpreted asset
		 * path to the (absolute) context path. This solves the problem for context
		 * and classpath assets.
		 */
		Asset asset = assetSource.getAsset(new GeneratedResource("", locator.getLocator()), "generated:classpath/cl/k12/core/js/K12Editor.js", locale.getLocale());
		Asset skinCSS = assetSource.getAsset(new GeneratedResource("", locator.getLocator()), "generated:css/skin.css", locale.getLocale());
		javaScriptSupport.addScript("%s.Config['CustomConfigurationsPath'] = '%s';", editorVar, asset.toClientURL() + "?rid=" + resource.getId() + "&skinCSS=" + skinCSS.toClientURL());
//		String contextPath = request.getContextPath();
//		String hackedPath = "/generated/classpath/cl/k12/core/js/K12Editor.js?rid=" + resource.getId();
//		if (!hackedPath.startsWith(contextPath))
//			hackedPath = contextPath + "/" + hackedPath;
//		pageRenderSupport.addScript("%s.Config['CustomConfigurationsPath'] = '%s';", editorVar, hackedPath);

		javaScriptSupport.addScript("%s.ToolbarSet = 'k12EditorToolbar';", editorVar);

		javaScriptSupport.addScript("%s.Height = '%s';", editorVar, height);
		javaScriptSupport.addScript("%s.Width = '%s';", editorVar, width);
		javaScriptSupport.addScript("%s.ReplaceTextarea();", editorVar);
		
		// esto es para que al ser enviado por AJAX, igual actualice el campo y pueda ser enviado.
		javaScriptSupport.addScript("$('%s').up('form').observe(Tapestry.FORM_PREPARE_FOR_SUBMIT_EVENT, function(){FCKeditorAPI.Instances['%s'].UpdateLinkedField();});", getClientId(), getClientId());

	}
	
}
