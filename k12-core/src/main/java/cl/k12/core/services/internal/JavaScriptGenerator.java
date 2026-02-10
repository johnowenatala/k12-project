package cl.k12.core.services.internal;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.services.AssetSource;
import org.apache.tapestry5.services.Request;
import org.chenillekit.template.services.FreeMarker;
import org.chenillekit.template.services.TemplateService;

public class JavaScriptGenerator implements ConcreteGenerator {

	private String path;

	private TemplateService templateService;

	private AssetSource source;

	private Request request;

	public JavaScriptGenerator(Request request, AssetSource source,
			@FreeMarker TemplateService templateService) {
		super();
		this.request = request;
		this.source = source;
		this.templateService = templateService;
	}

	public String onFailureClientURL(Exception exception) throws RuntimeException {
		throw new RuntimeException(exception);
	}

	public boolean isWriteToOutputStreamDirectly() {
		return true;
	}

	public InputStream openStream() throws IOException {
		return null;
//		String fileName = path.substring("classpath".length());
//		Asset asset = source.getClasspathAsset(fileName);
//		
//		Map<String,String> parameterMap = new HashMap<String, String>();
//		//Completar el mapa de parametros
//		for (String name : request.getParameterNames()) {
//			parameterMap.put(name, request.getParameter(name));
//		}
//
//		PipedOutputStream outputStream = new PipedOutputStream();
//		PipedInputStream inputStream = new PipedInputStream(outputStream,2000);
//		templateService.mergeDataWithResource(asset.getResource(), outputStream, parameterMap);
//		InternalUtils.close(outputStream);
//		return inputStream;
	}

	public void writeToOutputStream(OutputStream outputStream) {
		String fileName = path.substring("classpath".length());
		Asset asset = source.getClasspathAsset(fileName);
		
		Map<String,String> parameterMap = new HashMap<String, String>();
		//Completar el mapa de parametros
		for (String name : request.getParameterNames()) {
			parameterMap.put(name, request.getParameter(name));
		}
		//TODO: revisar esto.
		try {
			templateService.mergeDataWithStream(asset.getResource().openStream(), outputStream, parameterMap);
		} catch (IOException e) {
			try {
				outputStream.close();
			} catch (IOException e1) {
			}
		}
	}

	public void setPath(String path) {
		this.path = path;
	}

	public void setUrl(URL url) {

	}

	@Override
	public Date getLastModified() {
		return new Date();
	}

	@Override
	public boolean checkExists() {
		return true;
	}

}
