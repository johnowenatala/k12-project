package cl.k12.core.services.impl;

import java.util.List;

import org.apache.tapestry5.hibernate.HibernateSessionManager;

import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.model.Moderable;
import cl.k12.core.model.ModerationAction;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.dao.ModerationInfoDAO;
import cl.k12.core.model.entities.ModerationHistory;
import cl.k12.core.model.entities.ModerationInfo;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.ModerationInfo.ModerationInfoIndex;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.ModerationManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.Defense;

public class ModerationManagerImpl implements ModerationManager {

	private DAOFactory factory;
	private UserManager userManager;
	private ResourceManager resourceManager;
	private HibernateSessionManager hsm;
	
	public ModerationManagerImpl(DAOFactory factory, UserManager userManager,
			ResourceManager resourceManager, HibernateSessionManager hsm) {
		this.factory = factory;
		this.userManager = userManager;
		this.resourceManager = resourceManager;
		this.hsm = hsm;
	}

	public ModerationInfo createModerationInfo(Resource forResource) {
		Defense.notNull(forResource, "forResource");
		ModerationInfo created = new ModerationInfo();
		created.setType(ModerableType.RESOURCE);
		created.setEntityClass(Resource.class);
		created.setId(forResource.getId());
		return created;
	}

	public ModerationInfo createModerationInfo(Moderable moderable) {
		Defense.notNull(moderable, "forEmbeddedResource");
		ModerationInfo created = new ModerationInfo();
		created.setType(ModerableType.MODERABLE);
		created.setEntityClass(moderable.getEntityClass());
		created.setId(moderable.getId());
		return created;
	}

	public void doAction(ModerationAction action, Resource resource,String cause) throws UnhandleableException, DatabaseException {
		if (action == ModerationAction.PUBLISH) {
			resource = resourceManager.get(resource,ResourceVersion.NEXT);
			resourceManager.publish(resource);
			ModerationInfo info = findModerationInfo(resource);
			if (info != null) {
				getDAO().doDelete(info);
				factory.commit();
			}
		} else {			
			ModerationHistory newHistory = new ModerationHistory(userManager.getCurrentUser(),action,cause);
			ModerationInfo info = findModerationInfo(resource);
			if (info == null) {
				info = createModerationInfo(resource);
			}
			info.getHistory().add(newHistory);
			getDAO().doSave(info);
			factory.commit();
		}
	}

	public void doAction(ModerationAction action, Moderable moderable, String cause) {
		if (action == ModerationAction.PUBLISH) {
			moderable.publish();
			hsm.getSession().update(moderable);
			//embeddedResourceManager.publish(embeddedResource);
			ModerationInfo info = findModerationInfo(moderable);
			if (info != null) {
				getDAO().doDelete(info);
				factory.commit();
			}
		} else {			
			ModerationHistory newHistory = new ModerationHistory(userManager.getCurrentUser(),action,cause);
			ModerationInfo info = findModerationInfo(moderable);
			if (info == null) {
				info = createModerationInfo(moderable);
			}
			info.getHistory().add(newHistory);
			getDAO().doSave(info);
			factory.commit();
		}
	}

	public ModerationInfo findModerationInfo(Resource resource) {
		try {
			ModerationInfo info = getDAO().doRetrieve(new ModerationInfoIndex(resource.getId(), Resource.class,ModerableType.RESOURCE), false);
			info.getHistory();
			return info;
		} catch (Exception e) {
		}
		return null;
	}

	public ModerationInfo findModerationInfo(Moderable moderable) {
		try {
			return getDAO().doRetrieve(new ModerationInfoIndex(moderable.getId(), moderable.getEntityClass(),ModerableType.MODERABLE), false);
		} catch (Exception e) {
		}
		return null;
	}

	public List<ModerationInfo> listModerables() {
		return getDAO().findAllOnThisSite();
	}
	
	private ModerationInfoDAO getDAO() {
		return factory.getModerationInfoDAO();
	}

}
