package cl.k12.news;

import cl.k12.core.model.entities.ResourceType;

public final class ResourceTypes {
	public static final ResourceType 
		newsType = new ResourceType("News", (short) 1, "Diario Mural",ResourceTypes.class.getPackage().getName().replace(".","/")+"/assets/images/news.png");
}
