package cl.k12.core.services.impl;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.tapestry5.services.ComponentSource;
import org.hibernate.HibernateException;

import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.exceptions.NoSuchAdapterException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.extensions.EmbeddedResourceAdapter;
import cl.k12.core.extensions.EmbeddedResourceExtension;
import cl.k12.core.ipages.IEmbeddedResourcePage;
import cl.k12.core.model.EmbeddedResourceExtensionAction;
import cl.k12.core.model.dao.EmbeddedResourceDAO;
import cl.k12.core.model.entities.EmbeddedResource;
import cl.k12.core.model.entities.EmbeddedResourceContainer;
import cl.k12.core.model.entities.EmbeddedResourceType;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.SimpleTextEmbeddedResourceContainer;
import cl.k12.core.pages.EmbeddedResourcePage;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.core.services.LocalizedMessages;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.UserSessionStateSource;

public class EmbeddedResourceManagerImpl implements EmbeddedResourceManager {


	private DAOFactory factory;
	private Configuration config;
	private LocalizedMessages localizedMessages;
	private ResourceManager resourceManager;
	
	private IEmbeddedResourcePage embeddedResourcePage;
	
	private UserSessionStateSource userSessionStateSource;
	
	public EmbeddedResourceManagerImpl(Configuration config, DAOFactory factory,
			LocalizedMessages localizedMessages, 
			ResourceManager resourceManager,
			ComponentSource componentSource,
			UserSessionStateSource userSessionStateSource) {
		this.config = config;
		this.factory = factory;
		this.localizedMessages = localizedMessages;
		this.resourceManager = resourceManager;
		this.userSessionStateSource = userSessionStateSource;
		
		embeddedResourcePage = (IEmbeddedResourcePage)componentSource.getPage(EmbeddedResourcePage.class);
	}

	public EmbeddedResourceAdapter findAdapter(String adapterName) throws NoSuchAdapterException {
		return config.getLatestAvailableAdapter(adapterName);
	}
	
	public Object create(long resourceId, EmbeddedResourceAdapter adapter, 
			String embeddedResourceTypeName, short embeddedResourceTypeVersion,
			Object ... params) throws IllegalArgumentException, CantHandleEmbeddedResourceTypeException, K12RuntimeException {
		Resource resource = resourceManager.getAnyVersion(resourceId);
		if (resource == null) {
			throw new IllegalArgumentException("No such resource");
		}
		EmbeddedResourceType embeddedResourceType = config.getEmbeddedResourceTypeIfAvailable(embeddedResourceTypeName, embeddedResourceTypeVersion);
		if (embeddedResourceType == null) {
			throw new IllegalArgumentException("No such embedded resource type");
		}
		EmbeddedResourceExtension extension = config.getExtension(embeddedResourceType);
		if (extension == null || !extension.types().contains(embeddedResourceType) ) {
			throw new CantHandleEmbeddedResourceTypeException(embeddedResourceType);
		}
		return create(resource, adapter, embeddedResourceType, extension, params);
	}
	
	private Object create(Resource resource, EmbeddedResourceAdapter adapter, 
			 EmbeddedResourceType embeddedResourceType, EmbeddedResourceExtension extension,
			 Object ... params)  throws IllegalArgumentException, CantHandleEmbeddedResourceTypeException, K12RuntimeException {
		try {
			params = adapter.decodeCreate(extension, resource, embeddedResourceType, params);
			EmbeddedResource embeddedResource = extension.createNew(resource, embeddedResourceType, params);
			embeddedResource.setResource(resource);
			embeddedResource.setSite(resource.getSite());
			embeddedResource.setType(embeddedResourceType);
			getDAO().doSave(embeddedResource);
			factory.commit();
			return adapter.encodeCreateResponse(embeddedResource, extension);
		} catch (IllegalArgumentException e) {
			throw e;
		} catch (CantHandleEmbeddedResourceTypeException e) {
			throw e;
		} catch (K12RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new K12RuntimeException(e);
		}
	}
	
	public Object getViewResponse(long resourceId, 
			long embeddedResourceId, Object... params) throws IllegalArgumentException,
			CantHandleEmbeddedResourceTypeException, K12RuntimeException {
		try {
			Resource resource = resourceManager.getAnyVersion(resourceId);
			if (resource == null) {
				throw new IllegalArgumentException("No such resource");
			}
			EmbeddedResource embeddedResource = get(embeddedResourceId);
			EmbeddedResourceExtension extension = config.getExtension(embeddedResource.getType());
			if (extension == null || !extension.types().contains(embeddedResource.getType()) ) {
				throw new CantHandleEmbeddedResourceTypeException(embeddedResource.getType());
			}
			boolean download = false;
			if(params != null && params.length > 0) {
				try {
					download = Boolean.parseBoolean(params[0].toString());
					if (params[0].toString().equalsIgnoreCase(String.valueOf(download))) {
						Object[] newParams = new Object[params.length - 1];
						System.arraycopy(params, 1, newParams, 0, newParams.length);
						params = newParams;
					}
				} catch (Exception e) {
				}
			}
			return extension.getResponse(EmbeddedResourceExtensionAction.VIEW, embeddedResource, download, params);
		} catch (IllegalArgumentException e) {
			throw e;
		} catch (CantHandleEmbeddedResourceTypeException e) {
			throw e;
		} catch (K12RuntimeException e) {
			throw e;
		} catch (Exception e) {
			throw new K12RuntimeException(e);
		}
	}
	
	public EmbeddedResource get(long id) throws UnhandleableException, DatabaseException, CantHandleEmbeddedResourceTypeException {
		try {
			EmbeddedResource embeddedResource = getDAO().retrieveOnThisSite(id);
			if (embeddedResource == null) {
				throw new UnhandleableException(localizedMessages.forClass(EmbeddedResourceManagerImpl.class).get("unableToLoadEmbeddedResourceType"));
			}
			return load(embeddedResource);
		} catch (HibernateException e) {
			throw new DatabaseException(e);
		}
//		catch (CantHandleEmbeddedResourceTypeException e) {
//			throw new UnhandleableException(localizedMessages.forClass(EmbeddedResourceManagerImpl.class).get("unableToLoadEmbeddedResourceType"));
//		}
	}
	
	public void load(Collection<EmbeddedResourceContainer> embeddedResourceContainers, Resource resource) throws CantHandleEmbeddedResourceTypeException {
		for (EmbeddedResourceContainer embeddedResourceContainer : embeddedResourceContainers) {
			List<EmbeddedResource> fullyLoadedEmbeddedResources = new ArrayList<EmbeddedResource>(embeddedResourceContainer.getEmbeddedResources().size());
			for (EmbeddedResource embeddedResource : embeddedResourceContainer.getEmbeddedResources()) {	
				if (embeddedResource != null) {
					fullyLoadedEmbeddedResources.add(load(embeddedResource));
				}
			}
			embeddedResourceContainer.setEmbeddedResources(fullyLoadedEmbeddedResources);
		}
	}
	
	public void save(Collection<EmbeddedResourceContainer> embeddedResourceContainers, Resource resource, List<EmbeddedResourceType> searchableEmbeddedResourceTypes) throws CantHandleEmbeddedResourceTypeException {
		for (EmbeddedResourceContainer embeddedResourceContainer : embeddedResourceContainers) {
			if (embeddedResourceContainer instanceof SimpleTextEmbeddedResourceContainer) {
				synchronize((SimpleTextEmbeddedResourceContainer)embeddedResourceContainer, searchableEmbeddedResourceTypes, resource);
			}
			for (EmbeddedResource embeddedResource : embeddedResourceContainer.getEmbeddedResources()) {	
				save(embeddedResource);
			}
		}
		factory.flush();
		List<EmbeddedResource> orphans = getDAO().findOrphans(resource);
		for (EmbeddedResource embeddedResource : orphans) {
			delete(embeddedResource);
		}
	}
	
	public void delete(Collection<EmbeddedResourceContainer> embeddedResourceContainers, Resource resource) throws CantHandleEmbeddedResourceTypeException {
		EmbeddedResource embeddedResource;
		for (EmbeddedResourceContainer embeddedResourceContainer : embeddedResourceContainers) {
			List<EmbeddedResource> embeddedResources = embeddedResourceContainer.getEmbeddedResources();
			while (!embeddedResources.isEmpty()) {
				embeddedResource = embeddedResources.remove(0);
				delete(embeddedResource);
			}
		}
	}
	
	private EmbeddedResource load(EmbeddedResource embeddedResource) throws CantHandleEmbeddedResourceTypeException {
		embeddedResource = extension(embeddedResource).load(embeddedResource);
		return embeddedResource;
	}
	
	private void synchronize(SimpleTextEmbeddedResourceContainer textContainer, Collection<EmbeddedResourceType> searchableEmbeddedResourceTypes, Resource resource) throws CantHandleEmbeddedResourceTypeException {
		List<EmbeddedResource> onContainerERs = textContainer.getEmbeddedResources();
		
		//primero hagamos un mapa de los ERs que se declaran como copia (sourceId)
		Map<Long,Long> translateIds = new HashMap<Long, Long>(onContainerERs.size());
		for (EmbeddedResource embeddedResource : onContainerERs) {
			if (embeddedResource.getSourceId() != 0) { 
				translateIds.put(embeddedResource.getSourceId(),embeddedResource.getId());
			}
		}
		//ahora traducimos en el texto todas las referencias de sourceId al id actual
		textContainer.setText(translateIds(textContainer.getText(), resource.getId(), translateIds));
		
		//luego obtengamos todos los ERs que realmente estan en el texto
		List<EmbeddedResource> embeddedResources = parse(textContainer.getText(), searchableEmbeddedResourceTypes, resource.getId());
		
		//ahora hacemos un set de todos los ERs encontrados, donde cada ER estará sólo 1 vez y no habrá null.
		Set<EmbeddedResource> filteredEmbeddedResources = new TreeSet<EmbeddedResource>(new Comparator<EmbeddedResource>(){
			public int compare(EmbeddedResource o1, EmbeddedResource o2) {
				return o1.getId() > o2.getId() ? 1 : o1.getId() == o2.getId() ? 0 : -1;
			}
		});
		for (EmbeddedResource embeddedResource : embeddedResources) {
			if (embeddedResource != null && !filteredEmbeddedResources.contains(embeddedResource)) {
				filteredEmbeddedResources.add(embeddedResource);
			}
		}
				
		Set<EmbeddedResource> removeSet = new HashSet<EmbeddedResource>(onContainerERs.size()/2);
		//ahora todos los ERs que estaban en el contenedor pero que ya no estan, los marcamos para borrar
		for (EmbeddedResource embeddedResource : onContainerERs) {
			if (!filteredEmbeddedResources.contains(embeddedResource)) {
				removeSet.add(embeddedResource);
			}
		}
		
		//limpiamos el container
		onContainerERs.clear();
		
		//y agregamos los ERs encontrados filtrados
		onContainerERs.addAll(filteredEmbeddedResources);
		
		//Ahora sacamos los que deben removerse.
		for (EmbeddedResource er : removeSet) {
			er.setEmbeddedResourceContainer(null);
			er.setEmbeddedResourceIndex(0);
			//esto ya no es necesario, con lo anterior ya queda marcado para ser borrado.
//			delete(er);
			onContainerERs.remove(er);
		}
		factory.flush();
		//finalmente actualizamos los indices:
		for (int i = 0; i < onContainerERs.size(); i++) {
			EmbeddedResource er = onContainerERs.get(i);
			er.setEmbeddedResourceContainer(textContainer);
			er.setEmbeddedResourceIndex(i);
		}
	}
	
	private void save(EmbeddedResource embeddedResource) throws CantHandleEmbeddedResourceTypeException {
		getDAO().doSave(embeddedResource);
		extension(embeddedResource).save(embeddedResource);
	}
	
	public void delete(EmbeddedResource embeddedResource) throws CantHandleEmbeddedResourceTypeException {
		if (embeddedResource != null) {
			extension(embeddedResource).delete(embeddedResource);
		}
	}

	private EmbeddedResourceExtension extension(EmbeddedResource embeddedResource) throws CantHandleEmbeddedResourceTypeException {
		return config.getExtension(embeddedResource.getType());
	}
	
	private EmbeddedResourceDAO getDAO() {
		return factory.getEmbeddedResourceDAO();
	}
	
	public String translateIds(String text, long resourceId, Map<Long,Long> replaceMap) {
		String searchURI;
		String replaceURI;
		
		for (Map.Entry<Long, Long> replacement : replaceMap.entrySet()) {
			searchURI = embeddedResourcePage.getViewURI(resourceId, replacement.getKey()) ; 
			replaceURI = embeddedResourcePage.getViewURI(resourceId, replacement.getValue()) ;
			text = text.replace(searchURI, replaceURI);
		}
		
		//security issue!: sacamos el tag script
		text = text.replaceAll("<(?i:script)[^a-zA-Z0-9\\.]", "&lt;script ");
		text = text.replaceAll("</(?i:script)\\s*>", "&lt;/script&gt;");
		//security issue!: y el tag style
		text = text.replaceAll("<(?i:style)[^a-zA-Z0-9\\.]", "&lt;style ");
		text = text.replaceAll("</(?i:style)\\s*>", "&lt;/style&gt;");
		
		// si NO es usuario avanzado, filtramos los iframes
//		if (!userSessionStateSource.getCurrentUser().isAdvanced()) {
//			text = text.replaceAll("<(?i:iframe)[^a-zA-Z0-9\\.]", "&lt;iframe ");
//			text = text.replaceAll("</(?i:iframe)\\s*>", "&lt;/iframe&gt;");
//		}
		return text;
	}
	
	public List<EmbeddedResource> parse(String text, Collection<EmbeddedResourceType> types, long resourceId) {
		List<EmbeddedResource> embeddedResources = new ArrayList<EmbeddedResource>();
		long searchId = -Long.MAX_VALUE + (long)(Math.random()*Integer.MAX_VALUE);
		String searchURI = embeddedResourcePage.getViewURI(resourceId, searchId) ;
		searchURI = Pattern.quote(searchURI);
		// aca la url es del estilo \\Q/icore/embeddedresourcepage/119595/VIEW/-9223372036353191078\\E
		searchURI = "(?i:" + searchURI.replace(String.valueOf(searchId), "\\E)(\\d+)\\Q");
		// y con esto, (?i:\\Q/icore/embeddedresourcepage/119595/VIEW/\\E)(\\d+)\\Q\\E
//		searchURI = "(?i:" + searchURI + ")(?i:/|\"|'|\\))";
		Pattern searchPattern = Pattern.compile(searchURI);
		Matcher matcher = searchPattern.matcher(text);
		
		Set<Long> foundEmbeddedResourceId = new HashSet<Long>();
		
		while (matcher.find()) {
			try {
				if (matcher.groupCount() < 1) {
					continue;
				}
//				System.out.println("~~~~~ MATCH: '"+matcher.group()+"'");
				long embeddedResourceId = Long.parseLong(matcher.group(1));
				//si hubieran mas matches, filo, los ignoramos
//				for (int i = 2; i <= matcher.groupCount(); i++) {
//					if (embeddedResourceId != Long.parseLong(matcher.group(2))) {
//						//this looks like an inconsistent url. Discarting it.
//						continue matching;
//					}
//				}
				foundEmbeddedResourceId.add(embeddedResourceId);
			} catch (Exception e) {
				//no me importa que fallo, pero lo que sea, filo, no debe haber sido un ER valido, y si lo era, que pena :P
				continue;
			}
		}
		EmbeddedResource embeddedResource;
		for (Long embeddedResourceId : foundEmbeddedResourceId) {
//			System.out.println("~~~~~ FOUND ER :"+embeddedResourceId);
			try {
				embeddedResource = get(embeddedResourceId);
				if (embeddedResource.getResource().getId() == resourceId &&
						types.contains(embeddedResource.getType())) {
					embeddedResources.add(embeddedResource);
				}
			} catch (Exception e) {
			}
		}
		return embeddedResources;
	}
}
