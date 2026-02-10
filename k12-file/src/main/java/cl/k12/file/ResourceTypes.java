package cl.k12.file;

import cl.k12.core.model.entities.ResourceType;

public final class ResourceTypes {
	public static final ResourceType 
		fileType = new ResourceType("File", (short) 1, "Archivo",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/file.png"),
		imageType = new ResourceType("Image", (short) 1, "Imagen",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/image.png"),
		flashType = new ResourceType("Flash", (short) 1, "Flash",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/flash.png");
}
