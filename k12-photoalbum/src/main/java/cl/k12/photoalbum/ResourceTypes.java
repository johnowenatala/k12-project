package cl.k12.photoalbum;

import cl.k12.core.model.entities.ResourceType;

public final class ResourceTypes {
	public static final ResourceType 
		photoAlbumType = new ResourceType("PhotoAlbum", (short) 1, "Álbum de Fotos",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/photoalbum.png");
}
