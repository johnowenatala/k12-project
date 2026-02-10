package cl.k12.document;

import cl.k12.core.model.entities.ResourceType;

public final class ResourceTypes {
	public static final ResourceType 
		documentType = new ResourceType("Document", (short) 1, "Documento",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/document.png");
}
