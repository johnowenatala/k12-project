package cl.k12.docrequest.services.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import cl.k12.core.model.entities.School;
import cl.k12.core.model.entities.Site;
import cl.k12.core.model.entities.Supporter;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.SafeCast;
import cl.k12.docrequest.model.RequestState;
import cl.k12.docrequest.model.SelectableDocumentType;
import cl.k12.docrequest.model.dao.DocRequestActivationDAO;
import cl.k12.docrequest.model.dao.DocRequestDAO;
import cl.k12.docrequest.model.dao.DocRequestPermissionDAO;
import cl.k12.docrequest.model.dao.DocRequestTypeDAO;
import cl.k12.docrequest.model.dao.impl.DocRequestActivationHibernateDAO;
import cl.k12.docrequest.model.dao.impl.DocRequestHibernateDAO;
import cl.k12.docrequest.model.dao.impl.DocRequestPermissionHibernateDAO;
import cl.k12.docrequest.model.dao.impl.DocRequestTypeHibernateDAO;
import cl.k12.docrequest.model.entities.DocRequest;
import cl.k12.docrequest.model.entities.DocRequestActivation;
import cl.k12.docrequest.model.entities.DocRequestPermission;
import cl.k12.docrequest.model.entities.DocRequestType;
import cl.k12.docrequest.services.DocRequestManager;

public class DocRequestManagerImpl implements DocRequestManager {
	private DAOFactory daoFactory;

	private DocRequestDAO docRequestDAO;
	private DocRequestTypeDAO docRequestTypeDAO;
	private DocRequestPermissionDAO docRequestPermissionDAO;
	private DocRequestActivationDAO docRequestActivationDAO;

	private SiteLoader siteLoader;
	private UserManager userManager;

	public DocRequestManagerImpl(DAOFactory daoFactory, SiteLoader siteLoader, UserManager userManager) {
		this.daoFactory = daoFactory;
		this.siteLoader = siteLoader;
		this.userManager = userManager;

		docRequestDAO = this.daoFactory.getGenericDAO(DocRequestHibernateDAO.class);
		docRequestTypeDAO = this.daoFactory.getGenericDAO(DocRequestTypeHibernateDAO.class);
		docRequestPermissionDAO = this.daoFactory.getGenericDAO(DocRequestPermissionHibernateDAO.class);
		docRequestActivationDAO = this.daoFactory.getGenericDAO(DocRequestActivationHibernateDAO.class);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#saveDocRequest(cl.k12.docrequest
	 * .model.entities.DocRequest, cl.k12.core.model.entities.User)
	 */
	@Override
	public DocRequest saveDocRequest(DocRequest docRequest, User user) {
		Date currentDate = new Date();
		docRequest.setLastChangeDate(currentDate);
		docRequest.setLastChange(user);
		return docRequestDAO.doSave(docRequest);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#getRequestedDocuments(cl
	 * .k12.core.model.entities.User, cl.k12.core.model.entities.Site,
	 * cl.k12.docrequest.model.entities.DocRequestType,
	 * cl.k12.docrequest.model.RequestState, int, int)
	 */
	@Override
	public List<DocRequest> getRequestedDocuments(User user, Site site, DocRequestType docRequestType,
			RequestState requestState, int startIndex, int endIndex) {
		return docRequestDAO.getDocRequestsForUser(user, site, docRequestType, requestState, startIndex, endIndex);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#getRequestedDocuments(cl
	 * .k12.core.model.entities.Site, java.lang.String,
	 * cl.k12.docrequest.model.entities.DocRequestType,
	 * cl.k12.docrequest.model.RequestState, int, int)
	 */
	@Override
	public List<DocRequest> getRequestedDocuments(Supporter supporter, Long userId,
			DocRequestType docRequestType, RequestState requestState, int startIndex, int endIndex) {
		return docRequestDAO.getDocRequestsForSite(supporter, userId, docRequestType, requestState, startIndex, endIndex);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#countRequestedDocuments(
	 * cl.k12.core.model.entities.User, cl.k12.core.model.entities.Site,
	 * cl.k12.docrequest.model.entities.DocRequestType,
	 * cl.k12.docrequest.model.RequestState, int, int)
	 */
	@Override
	public int countRequestedDocuments(User user, Site site, DocRequestType docRequestType, RequestState requestState) {
		return docRequestDAO.countDocRequestsForUser(user, site, docRequestType, requestState);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#countRequestedDocuments(
	 * cl.k12.core.model.entities.Site, java.lang.String,
	 * cl.k12.docrequest.model.entities.DocRequestType,
	 * cl.k12.docrequest.model.RequestState)
	 */
	@Override
	public int countRequestedDocuments(Supporter supporter, Long userId, DocRequestType docRequestType,
			RequestState requestState) {
		return docRequestDAO.countDocRequestsForSite(supporter, userId, docRequestType, requestState);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#createType(java.lang.String)
	 */
	@Override
	public DocRequestType createDocRequestType(String name, Supporter supporter) {
		DocRequestType docRequestType = new DocRequestType();
		docRequestType.setName(name);
		docRequestType.setSupporter(supporter);
		docRequestType.setActive(true);
		return docRequestTypeDAO.doSave(docRequestType);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * 
	 * @seecl.k12.docrequest.services.DocRequestManager#deleteDocRequestType(cl.k12
	 * .docrequest.model.entities. DocRequestType,
	 * cl.k12.core.model.entities.Site)
	 */
	@Override
	public void deactivateDocRequestType(DocRequestType docRequestType) {
		docRequestType.setActive(false);
		docRequestTypeDAO.doSave(docRequestType);

	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#activateDocRequestType(cl
	 * .k12.docrequest.model.entities.DocRequestType )
	 */
	@Override
	public void activateDocRequestType(DocRequestType docRequestType) {
		docRequestType.setActive(true);
		docRequestTypeDAO.doSave(docRequestType);

	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#getUsersRequestingDocs(cl
	 * .k12.core.model.entities.Site)
	 */
	@Override
	public List<User> getUsersRequestingDocs(Supporter supporter, String userPartialText) {
		return daoFactory.getUserDAO().findAccesibleUsersStartingWith(supporter, userPartialText, 10);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#deleteDocRequest(cl.k12.
	 * docrequest.model.entities.DocRequest)
	 */
	@Override
	public void deleteDocRequest(DocRequest docRequest) {
		docRequestDAO.doDelete(docRequest);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#createDocRequest(cl.k12.
	 * docrequest.model.SelectableDocumentType ,
	 * cl.k12.core.model.entities.User)
	 */
	@Override
	public DocRequest createDocRequest(SelectableDocumentType selectableDocumentType, Date creationDate, User owner) {
		DocRequest docRequest = new DocRequest();
		DocRequestType docRequestType = docRequestTypeDAO.getDocRequestType(selectableDocumentType.getDocumentTypeId());

		docRequest.setOwner(owner);
		docRequest.setSite(siteLoader.getThisSite());
		docRequest.setRequestDate(creationDate);
		docRequest.setRequestState(RequestState.PENDING);
		docRequest.setDocRequestType(docRequestType);
		docRequest.setDocumentComment(selectableDocumentType.getComment());

		return saveDocRequest(docRequest, owner);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#getAvailableDocRequestTypes
	 * (cl.k12.core.model.entities.School)
	 */
	@Override
	public List<DocRequestType> getAvailableDocRequestTypes(Site site) {
		Supporter supporter = null;

		if (SafeCast.is(site, Supporter.class)) {
			supporter = SafeCast.cast(site);
		} else if (SafeCast.is(site, School.class)) {
			supporter = SafeCast.cast(site,School.class).getSupporter();
		}
		if (supporter == null) {
			return new ArrayList<DocRequestType>(0);
		}

		List<DocRequestType> docRequestTypes = docRequestTypeDAO.getAvailableDocRequestTypes(supporter);
		return docRequestTypes;
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @seecl.k12.docrequest.services.DocRequestManager#
	 * getUsedAndAvailableDocRequestTypes(cl.k12.core.model.entities.Site,
	 * cl.k12.core.model.entities.User)
	 */
	@Override
	public List<DocRequestType> getUsedAndAvailableDocRequestTypes(Site site, User user) {
		Supporter supporter = null;

		if (SafeCast.is(site, Supporter.class)) {
			supporter = SafeCast.cast(site);
		} else if (SafeCast.is(site, School.class)) {
			supporter = SafeCast.cast(site,School.class).getSupporter();
		}
		if (supporter == null) {
			return new ArrayList<DocRequestType>(0);
		}
		return docRequestTypeDAO.getUsedAndAvailableDocRequestTypes(supporter, site, user);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @seecl.k12.docrequest.services.DocRequestManager#
	 * getUsedAndAvailableDocRequestTypes(cl.k12.core.model.entities.Supporter )
	 */
	@Override
	public List<DocRequestType> getUsedAndAvailableDocRequestTypes(Supporter supporter) {
		return docRequestTypeDAO.getUsedAndAvailableDocRequestTypes(supporter);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#getCreatedDocRequestTypes
	 * (cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public List<DocRequestType> getDeactivatedDocRequestTypes(Supporter supporter) {
		return docRequestTypeDAO.getDeactivatedDocRequestTypes(supporter);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#getUsersWithPermissions(
	 * cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public List<User> getUsersWithPermissions(Supporter supporter) {
		return docRequestPermissionDAO.getUsersForSupporter(supporter);
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#removePermission(cl.k12.
	 * core.model.entities.User, cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public void removePermission(User user, Supporter supporter) {
		docRequestPermissionDAO.removeUserPermission(user, supporter);
	}

	/* (non-Javadoc)
	 * @see cl.k12.docrequest.services.DocRequestManager#isDocRequestTypeCreated(java.lang.String, cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public boolean isDocRequestTypeCreated(String name, Supporter supporter) {
		DocRequestType docRequestType = docRequestTypeDAO.getDocRequestType(name, supporter);
		return docRequestType != null;
	}

	/* (non-Javadoc)
	 * @see cl.k12.docrequest.services.DocRequestManager#givePermission(cl.k12.core.model.entities.User, cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public void givePermission(User user, Supporter supporter) {
		docRequestPermissionDAO.giveUserPermission(user, supporter);
	}

	/* (non-Javadoc)
	 * @see cl.k12.docrequest.services.DocRequestManager#isActivatedForSupporter(cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public boolean isActivatedForSupporter(Supporter supporter) {
		DocRequestActivation activation = docRequestActivationDAO.retrieveActivation(supporter);
		return activation != null;
	}
	
	/*
	 * (non-Javadoc)
	 * 
	 * @see
	 * cl.k12.docrequest.services.DocRequestManager#checkUserCanProcessRequests
	 * (cl.k12.core.model.entities.User, cl.k12.core.model.entities.Supporter)
	 */
	@Override
	public boolean canUserProcessRequests(User user, Site site) {
		Supporter supporter = getSupporter(site);
		if(supporter == null){
			return false;
		}
			
		DocRequestPermission docRequestPermission = docRequestPermissionDAO.getDocRequestPermission(user, supporter);
		
		return isActivatedForSupporter(supporter) && (userManager.isAdmin(user) || docRequestPermission != null);
	}

	/*
	 * (non-Javadoc)
	 * @see cl.k12.docrequest.services.DocRequestManager#canUserCreateRequests(cl.k12.core.model.entities.User, cl.k12.core.model.entities.Site)
	 */
	@Override
	public boolean canUserCreateRequests(User user, Site site) {
		Supporter supporter = getSupporter(site);
		if(supporter == null) {
			return false;
		}
		
		return isActivatedForSupporter(supporter) && userManager.isDependantWorker(user, site);
	}

	/**
	 * Obtiene el {@link Supporter} para un {@link Site}.
	 * @param site
	 * @return El {@link Supporter} más cercano, o null si no hay ninguno.
	 */
	private Supporter getSupporter(Site site) {
		if(SafeCast.is(site, Supporter.class)) {
			return SafeCast.cast(site, Supporter.class);
		} else if(SafeCast.is(site, School.class)) {
			School school = SafeCast.cast(site);
			return school.getSupporter();
		}
		return null;
	}

}
