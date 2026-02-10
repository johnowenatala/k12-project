package cl.k12.core.dispatchers;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import javax.servlet.http.HttpServletResponse;

import org.apache.tapestry5.internal.InternalConstants;
import org.apache.tapestry5.internal.TapestryInternalUtils;
import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.ioc.internal.util.InternalUtils;
import org.apache.tapestry5.ioc.util.TimeInterval;
import org.apache.tapestry5.services.Dispatcher;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.Response;

import cl.k12.core.services.internal.CoreConstants;
import cl.k12.core.services.internal.GeneratedResource;
import cl.k12.core.services.internal.GeneratedType;
import cl.k12.core.util.K12Utils;

public class GeneratedContentDispatcher implements Dispatcher {

	private static final String IF_MODIFIED_SINCE_HEADER = "If-Modified-Since";

	private static final long TEN_YEARS = new TimeInterval("10y").milliseconds();

	private ServiceResources resources;

	public GeneratedContentDispatcher(ServiceResources resources) {
		this.resources = resources;
	}

	public boolean dispatch(Request request, Response response) throws IOException {

		String path = request.getPath();
		if (!path.startsWith(CoreConstants.GENERATED_RESOURCES_FOLDER)) {
			return false;
		}

		String resourcePath = path.substring(CoreConstants.GENERATED_RESOURCES_FOLDER.length());
		// eliminamos la fechahora (yyyyMMddHHmm/ => 13 caracteres)
		resourcePath = resourcePath.substring(CoreConstants.GENERATED_ASSETS_DATE_FORMAT.length() + 1);

		GeneratedResource resource = new GeneratedResource(resourcePath, resources);

		if (!resource.exists()) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND, "El recurso pedido no existe.");
			return true;
		}

		// se verifica si podemos entregar un NOT MODIFIED en lugar de entregar
		// el recurso
		long modified = resource.getLastModified().getTime();
		long ifModifiedSince = 0;

		try {
			ifModifiedSince = request.getDateHeader(IF_MODIFIED_SINCE_HEADER);
		} catch (IllegalArgumentException ex) {
			// Simulate the header being missing if it is poorly formatted.
			ifModifiedSince = -1;
		}
		if (ifModifiedSince > 0) {
			if (ifModifiedSince >= modified) {
				response.sendError(HttpServletResponse.SC_NOT_MODIFIED, "");
				return true;
			}
		}

		// seteamos headers para que haga cache de lo que le mandemos
		response.setDateHeader("Last-Modified", modified);
		response.setDateHeader("Expires", modified + TEN_YEARS);

		request.setAttribute(InternalConstants.SUPPRESS_COMPRESSION, true);

		// Si el recurso dice que se escribe direto al outputstream de la
		// respuesta
		// le pasamos este outputstream para que se escriba
		if (resource.isWriteToOutputStreamDirectly()) {
			OutputStream os = response.getOutputStream(resource.getContentType());
			resource.writeToOutputStream(os);
			return true;
		}
		InputStream is = null;
		try {
			is = new BufferedInputStream(resource.openStream());

			// Para que no se entregue como content type el image/*
			// issue #570
			String contentType = resource.getContentType();
			if (GeneratedType.IMAGE.getContentType().equals(contentType)) {
				contentType = K12Utils.getMimeType(resourcePath);
			}
			
			OutputStream os = response.getOutputStream(contentType);

			TapestryInternalUtils.copy(is, os);

			is.close();
			is = null;
		} catch (Exception e) {
			try {
				e.printStackTrace();
				response.sendRedirect(resource.onFailureClientURL(e));
			} catch (Exception e2) {
				e2.printStackTrace();
				response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Ocurrió un error :(");
			}
			return true;
		} finally {
			InternalUtils.close(is);
		}
		return true;
	}

}
