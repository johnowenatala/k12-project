package cl.k12.file;

import cl.k12.core.model.entities.EmbeddedResourceType;

public final class EmbeddedResourceTypes {
	public static final EmbeddedResourceType 
	imageType = new EmbeddedResourceType("Image", (short) 1, "Imagen",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/image.png"),
	flashType = new EmbeddedResourceType("Flash", (short) 1, "Flash",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/flash.png"),
	generalType = new EmbeddedResourceType("General", (short) 1, "General",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/image.png");
}
