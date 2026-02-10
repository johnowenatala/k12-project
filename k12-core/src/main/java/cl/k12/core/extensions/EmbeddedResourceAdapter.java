package cl.k12.core.extensions;

import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.Resource;

public interface EmbeddedResourceAdapter extends Extension {

	/**
	 * Decodifica los params.
	 * Si la extension necesita un archivo (ver 
	 * {@link EmbeddedResourceExtension#needFileToCreate(EmbeddedResourceType)}), 
	 * el primer parametro retornado sera un UploadFile o null.
	 * Luego se adjuntara exactamente el argumento params.
	 * @param extension
	 * @param ownerResource
	 * @param type
	 * @param params
	 * @return
	 * @throws IllegalArgumentException
	 */
	public Object[] decodeCreate(EmbeddedResourceExtension extension,
			Resource ownerResource, EmbeddedResourceType type, 
			Object ... params) throws IllegalArgumentException;
	
	public boolean isDirectCreateResponse();
	
	public Object encodeCreateResponse(EmbeddedResource embeddedResource, 
			EmbeddedResourceExtension extension); 
	
	public Object encodeExceptionCreateResponse(Exception e);
}
