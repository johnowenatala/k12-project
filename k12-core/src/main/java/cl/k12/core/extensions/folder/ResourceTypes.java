package cl.k12.core.extensions.folder;

import cl.k12.core.model.entities.ResourceType;

public final class ResourceTypes {

	public static final ResourceType folderType = new ResourceType("Folder", (short) 1, "Carpeta",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/folder.png");
}
