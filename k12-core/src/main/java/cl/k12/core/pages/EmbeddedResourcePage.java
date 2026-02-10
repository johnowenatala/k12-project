package cl.k12.core.pages;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;

import javax.servlet.http.HttpServletResponse;

import org.apache.commons.lang.ArrayUtils;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.StreamResponse;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.util.TimeInterval;
import org.apache.tapestry5.services.PageRenderLinkSource;
import org.apache.tapestry5.services.Request;
import org.apache.tapestry5.services.Response;

import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.K12Exception;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.ipages.IEmbeddedResourcePage;
import cl.k12.core.model.EmbeddedResourceExtensionAction;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.util.EventReturnConstants;


public final class EmbeddedResourcePage implements IEmbeddedResourcePage {
				
	private static final String IF_MODIFIED_SINCE_HEADER = "If-Modified-Since";
	
	private static final long ONE_DAY = new TimeInterval("1d").milliseconds();
	
	private static final long TEN_YEARS = new TimeInterval("10y").milliseconds();
	
	@SuppressWarnings("unused")
	@Property
	private Object response;
	
	@SuppressWarnings("unused")
	@Property
	private String rawResponseValue = null;
		
	@Inject
	private EmbeddedResourceManager manager;
	
	@Inject
	private ComponentResources resources;
	
	@Inject
	private PageRenderLinkSource pageRenderLinkSource;
	
	@Inject
	private Response httpResponse;
	
	@Inject
	private Request httpRequest;
	/**
	 * <ul>
	 * <li>[0] => long resourceId,</li>
	 * <li>[1] => String actionName,</li>
	 * <li>actionName = CREATE:
	 *   <ul>
	 *   <li>[2] => String adapterName,</li>
	 *   <li>[3] => String embeddedResourceTypeName</li>
	 *   <li>[4] => short embeddedResourceTypeVersion</li>
	 *   </ul>
	 * </li>
	 * <li>actionName = VIEW:
	 *   <ul>
	 *   <li>[2] => long embeddedResourceId</li>
	 *   </ul>
	 * </li>
	 * @param args
	 * @return
	 */
	Object onActivate(Object ... args) {
		Object response;
		boolean directResponse = false;
		if (args.length < 2) {
			response = "Dirección incorrecta: faltan argumentos";
		} else {
			long resourceId; //args[0]
			String actionName = args[1].toString();
			try {
				EmbeddedResourceExtensionAction action = EmbeddedResourceExtensionAction.valueOf(actionName.toUpperCase());
				Object[] params;
				switch (action) {
					case CREATE:
						if (args.length < 3) {
							response = "No es posible crear el material: faltan argumentos";
						} else {
							EmbeddedResourceAdapter adapter;
							String adapterName = args[2].toString();
							try {
								adapter = manager.findAdapter(adapterName);
								try {
									if (args.length < 5) {
										throw new IllegalArgumentException("No es posible crear el material: faltan argumentos.");
									}
									resourceId = Long.parseLong(args[0].toString());
									String embeddedResourceTypeName = args[3].toString();
									short embeddedResourceTypeVersion = Short.parseShort(args[4].toString());
									params = new Object[args.length - 5];
									System.arraycopy(args, 5, params, 0, params.length);
									response = manager.create(resourceId, adapter, embeddedResourceTypeName, embeddedResourceTypeVersion, params);
									directResponse = adapter.isDirectCreateResponse();
								} catch (Exception e) {
									response = adapter.encodeExceptionCreateResponse(e);
								}
							} catch (Exception e) {
								response = "No es posible crear el material: error cargando el adaptador '"+adapterName+"'";
							}
						}
						break;
					case VIEW:
						try {
							resourceId = Long.parseLong(args[0].toString());
							if (args.length < 3) {
								throw new IllegalArgumentException("faltan argumentos.");
							}
							long embeddedResourceId = Long.parseLong(args[2].toString());
							params = new Object[args.length - 3];
							System.arraycopy(args, 3, params, 0, params.length);
							response = manager.getViewResponse(resourceId, embeddedResourceId, params);
							directResponse = true;
						} catch (Exception e) {
							Throwable t = e;
							while (t != null) {
								if (t instanceof FileNotFoundException) {
									throw (FileNotFoundException)t;
								}
								if (t instanceof FileTemporarilyUnavailableException) {
									throw (FileTemporarilyUnavailableException)t;
								}		
								if (t == t.getCause()) {
									break;
								}
								t = t.getCause();
							}
							response = "No es posible ver el material: "+e.getLocalizedMessage();
						}
						break;
					default:							
						response = "Dirección incorrecta: accion desconocida '"+actionName+"'";
				}
			} catch (FileNotFoundException f) {
				throw new RuntimeException(f);
			} catch (FileTemporarilyUnavailableException f) {
				throw new RuntimeException(f);
			} catch (Exception e) {
				response = "Dirección incorrecta: accion desconocida '"+actionName+"'";
			}
		}
		//response es null. No se porque podria pasar esto, pero por si acaso...
		if (response == null ) {
			response = "Error inesperado";
			directResponse = false;
		}
		if (directResponse) {
			// seteamos los headers para que el browser haga cache del embedded resource, pues realmente NUNCA cambiará para un id dado
			// y para que responda un 304 si es que hace un request condicional (if modified since)
			long ifModifiedSince = 0;

			try {
				ifModifiedSince = httpRequest.getDateHeader(IF_MODIFIED_SINCE_HEADER);
			} catch (IllegalArgumentException ex) {
				// Simulate the header being missing if it is poorly formatted.
				ifModifiedSince = -1;
			}
			if (ifModifiedSince > 0) {
				return new ErrorStreamResponse(HttpServletResponse.SC_NOT_MODIFIED);
			}
			httpResponse.setDateHeader("Last-Modified", ONE_DAY);
			httpResponse.setDateHeader("Expires", new Date().getTime() + TEN_YEARS);
			return response;
		}
		if (response instanceof CharSequence) {
			this.rawResponseValue = response.toString();
			this.response = resources.getBlock("rawResponseBlock");
		} else {
			this.response = response;		
		}
		return EventReturnConstants.BREAK;
	}
		
	public String getCreateURI(long resourceId, String adapterName,
			String embeddedResourceTypeName, short embeddedResourceTypeVersion) {
		return pageRenderLinkSource.createPageRenderLinkWithContext(resources.getPageName(), new Object[]{
			resourceId,
			EmbeddedResourceExtensionAction.CREATE,
			adapterName,
			embeddedResourceTypeName,
			embeddedResourceTypeVersion
		}).toURI();
	}
	public String getViewURI(long resourceId, long embeddedResourceId, Object... params) {
		return pageRenderLinkSource.createPageRenderLinkWithContext(resources.getPageName(), ArrayUtils.addAll(new Object[]{
			resourceId,
			EmbeddedResourceExtensionAction.VIEW,
			embeddedResourceId
		}, params)).toURI();
		
	}


	public static class ErrorStreamResponse implements StreamResponse {

		private int statusCode;
		
		public ErrorStreamResponse(int statusCode) {
			this.statusCode = statusCode;
		}
		
		/* (non-Javadoc)
		 * @see org.apache.tapestry5.StreamResponse#getContentType()
		 */
		@Override
		public String getContentType() {
			return null;
		}

		/* (non-Javadoc)
		 * @see org.apache.tapestry5.StreamResponse#getStream()
		 */
		@Override
		public InputStream getStream() throws IOException {
			return new ByteArrayInputStream(new byte[0]);
		}

		/* (non-Javadoc)
		 * @see org.apache.tapestry5.StreamResponse#prepareResponse(org.apache.tapestry5.services.Response)
		 */
		@Override
		public void prepareResponse(Response response) {
			
			try {
				response.sendError(statusCode, null);
			} catch (IOException e) {
				response.setStatus(statusCode);
			}
			
		}
		
	}
	
//	
//	void oldOnActivate(String adapter, String embeddedResourceTypeName,short embeddedResourceTypeVersion, String actionName) {
//		this.adapter = manager.findAdapter(adapter);
//		this.embeddedResourceTypeName = embeddedResourceTypeName;
//		try {
//			embeddedResourceType = configuration.getEmbeddedResourceTypeIfAvailable(embeddedResourceTypeName, embeddedResourceTypeVersion);
//			System.out.println("&& ert = "+ embeddedResourceType);
//			if (embeddedResourceType != null) {
//				extension = configuration.getExtension(embeddedResourceType);
//			} else {
////				extension = null;
//			}
//			System.out.println("&& ext = "+ extension);
//		} catch (CantHandleEmbeddedResourceTypeException e) {
//			e.printStackTrace();
//			extension = null;
//		}
//		try {
//			action = EmbeddedResourceExtensionAction.valueOf(actionName.toUpperCase());					
//		} catch (IllegalArgumentException e) {
//			action = null;
//		}
//	}
//
//	Object onActivate(Object ... params) {
//		extension = null;
//		if (params.length >= 4) {
//			oldOnActivate(params[0].toString(), params[1].toString(), Short.parseShort(params[2].toString()), params[3].toString());
//			parameters = new Object[params.length -4];
//			System.arraycopy(params, 4, parameters, 0, parameters.length);
//		}
//		return activate();
//	}
//	
//	Object activate() {
//		Object responseObject = Boolean.TRUE;
//		if (extension != null) {
//			try {
//				EmbeddedResource embeddedResource = null;
//				switch (action) {
//				case CREATE:
////					UploadedFile uploaded = decoder.getFileUpload("NewFile");
////
////			        if (uploaded != null)
////			        {
////			            if (uploaded.getFileName() == null || uploaded.getFileName().length() == 0) uploaded = null;
////			        }
////					
////					long vrdId = Long.parseLong(parameters[0].toString());
////					embeddedResource = manager.createNew(embeddedResourceType,factory.getVersionedResourceDataIndexDAO().findResourceFor(vrdId) , uploaded);
////					factory.getEmbeddedResourceDAO().doSave(embeddedResource);
////					factory.getEmbeddedResourceDAO().commit();
////					String url = resources.createPageLink("EmbeddedResourcePage", true, new Object[] {"Editor","Image","1","View",embeddedResource.getId()}).toURI();
////					response = new UploadResponse(UploadResponse.SC_OK,url,uploaded.getFileName(),"Su imagen ha sido cargada exitosamente").toString();
////					embeddedResourceBlock = resources.getBlock("noSuchEmbeddeResource");
//					break;
//				case VIEW:
//					embeddedResource = manager.get(Long.parseLong(parameters[0].toString()));
//					responseObject = extension.getResponse(action, embeddedResource, embeddedResource.getResource());	
//				default:
//					extension = null;
//				}
//			} catch (Exception e) {
//				e.printStackTrace();
//				extension = null;
//			}
//		}
//		
//		if (extension == null) {
//			response = new UploadResponse(UploadResponse.SC_ERROR,null,null,getErrorMessage()).toString();
//			embeddedResourceBlock = resources.getBlock("noSuchEmbeddeResource"); 
//		}
//		return responseObject;
//	}
//	
//	private String getErrorMessage() {
//		String messageKey = action+embeddedResourceTypeName+"ErrorMessage";
//		if (messages.contains(messageKey)) {
//			return messages.get(messageKey);
//		}
//		messageKey = embeddedResourceTypeName+"ErrorMessage";
//		if (messages.contains(messageKey)) {
//			return  messages.get(messageKey);
//		}
//		messageKey = action+"ErrorMessage";
//		if (messages.contains(messageKey)) {
//			return messages.get(messageKey);
//		}
//		messageKey = "GenericErrorMessage";
//		if (messages.contains(messageKey)) {
//			return messages.get(messageKey);
//		} 
//		return "Error inesperado o desconocido";
//	}
}
