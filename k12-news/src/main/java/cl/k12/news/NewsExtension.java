	package cl.k12.news;

import java.util.Arrays;
import java.util.List;

import org.apache.tapestry5.ioc.ServiceResources;
import org.apache.tapestry5.runtime.Component;
import org.apache.tapestry5.services.ComponentClassResolver;
import org.apache.tapestry5.services.ComponentSource;
import org.apache.tapestry5.services.PageRenderLinkSource;

import cl.k12.core.exceptions.CantHandleResourceTypeException;
import cl.k12.core.extensions.AbstractUnversionedResourceExtension;
import cl.k12.core.extensions.ExtensionType;
import cl.k12.core.extensions.ResourceExtension;
import cl.k12.core.extensions.ResponseType;
import cl.k12.core.model.ResourceExtensionAction;
import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.model.entities.ExtensionHeader;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ResourceType;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.news.dao.NewsDAO;
import cl.k12.news.entities.News;
import cl.k12.news.ipages.INewsPage;
import cl.k12.news.pages.EditNews;
import cl.k12.news.pages.NewsPage;

public class NewsExtension extends AbstractUnversionedResourceExtension
		implements ResourceExtension {

	public static final String name = "NewsExtension";
	public static final short version = 1;
	
	public static final ExtensionHeader header = new ExtensionHeader(name,version,ExtensionType.ResourceExtension); 

	public static final List<ResourceType> types = Arrays.asList(ResourceTypes.newsType);

	private NewsDAO newsDAO;
	
	private PageRenderLinkSource pageRenderLinkSource;

	public NewsExtension(LocalizedMessages localizedMessages,
			NewsDAO newsDAO, 
			ServiceResources serviceResources,
			ComponentSource componentSource, 
			ComponentClassResolver resolver, 
			EmbeddedResourceManager embeddedResourceManager,
			DAOFactory factory,
			PageRenderLinkSource pageRenderLinkSource) {
		super(localizedMessages, serviceResources,componentSource,resolver,factory);
		this.newsDAO = newsDAO;
		this.pageRenderLinkSource = pageRenderLinkSource;
	}

	public String name() {
		return name;
	}

	public List<ResourceType> types() {
		return types;
	}

	public short version() {
		return version;
	}

	public ExtensionHeader getHeader() {
		return header;
	}
	
	@Override
	public ResponseType getResponseType(ResourceExtensionAction action, Resource resource) {
		if(ResourceExtensionAction.EDIT.equals(action)) {
			return ResponseType.PAGE;
		}
		return super.getResponseType(action, resource);
	}
	
	public Object getResponse(ResourceExtensionAction action, Resource resource) {
		Component page = getPage(NewsPage.class);
		try {
			News news = (News)resource;
			INewsPage newsPage = INewsPage.class.cast(page);
			newsPage.setNews(news);
		} catch (Exception e) {
			e.printStackTrace();
		}
		switch (action) {
			case VIEW:
				return page.getComponentResources().getBlock("view");
			case EDIT:
				return pageRenderLinkSource.createPageRenderLinkWithContext(EditNews.class, resource.getId());
			default: 
				throw new UnsupportedOperationException("Not supported.");
		}
	}

	public Resource createNew(ResourceType type)
			throws CantHandleResourceTypeException {
		News news = (News) super.createNew(type);
		news.setTitle(localizedMessages.forClass(this.getClass()).get("defaultTitle"));
		return news;
	}
	
	public void delete(Resource resource) {
		// TODO: hay q hacerlo!!
	}
	
	@Override
	public String getTitle(ResourceExtensionAction action, Resource resource) {
		return "";
	}
	
	@Override
	protected Class<? extends Resource> getClass(ResourceType type) {
		if (ResourceTypes.newsType.equals(type)) {
			return News.class;
		}
		return null;
	}

	@Override
	@SuppressWarnings("unchecked")
	protected <T extends Resource> SitedGenericDAO<T, Long> getDAO(
			Class<T> clazz) {
		if(clazz.equals(News.class)) {
			return (SitedGenericDAO<T, Long>) newsDAO;
		}
		return null;
	}
}
