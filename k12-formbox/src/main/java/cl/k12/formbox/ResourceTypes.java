package cl.k12.formbox;

import cl.k12.core.model.entities.ResourceType;

public final class ResourceTypes {
	public static final ResourceType formBoxType = new ResourceType("FormBox", (short) 1, "Buzón", ResourceTypes.class
			.getPackage().getName().replace(".", "/")
			+ "/assets/images/formBox.png");
}
