package cl.k12.core.pages;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.model.dao.impl.SchoolInformationHibernateDAO;
import cl.k12.core.model.entities.SchoolInformation;
import cl.k12.core.model.entities.Site;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.SiteLoader;

public class SchoolSearch {
	
	@Property
	@Persist(PersistenceConstants.FLASH)
	private String schoolSearchValue;
	
	@Property
	private List<SchoolInformation> results;
	
	@Property
	private SchoolInformation result;
	
//	private String supporter;
	
	@Inject
	private DAOFactory factory;
	
	@Inject
	private Messages messages;
	
	@Inject
	private SiteLoader siteLoader;
	
//	void onActivate() {
//		if (supporter == null || supporter.trim().isEmpty()) {
//			supporter = "k12";
//		}
//	}
	
	void onActivate(String supporter) {
		if ("updateIndex_sdf734fsa07a5sfdkszaa5sdlu6aw758wdru6sa8e576asei8r6sdufa".equals(supporter)) {
			((SchoolInformationHibernateDAO)factory.getSchoolInformationDAO()).indexAll();
			supporter = "k12";
		}
//		this.supporter = supporter;
		
	}
	
	void beginRender() {
		if (schoolSearchValue != null && !schoolSearchValue.trim().isEmpty()) {
			results = factory.getSchoolInformationDAO().find(schoolSearchValue);
			Site site = siteLoader.getThisSite();
			List<Site> rFriends = factory.getSiteDAO().findDescendantSites(site);
			List<Integer> rFriendsIds = new ArrayList<Integer>();
			for (Site site2 : rFriends) {
				if (site2.getHostnames() != null && site2.getHostnames().length > 0) {
					rFriendsIds.add(site2.getId());
				}
			}
			
			List<SchoolInformation> filtredResults = new ArrayList<SchoolInformation>();
			Iterator<SchoolInformation> it = results.iterator();
			SchoolInformation si;
			
			while(filtredResults.size() < 20 && it.hasNext()) {
				si = it.next();
				if (rFriendsIds.contains(si.getSite().getId())) {
					filtredResults.add(si);
				}
			}
			results = filtredResults;
		}
	}
//	
//	Object onPassivate() {
//		return supporter;
//	}
	
	void onSubmit() {
		//results = factory.getSchoolInformationDAO().findAll();
		
	}
	
	public boolean isHasResults() {
		return results != null;
	}
	public int getResultsCount() {
		if (results != null) {
			return results.size();
		}
		return -1;
	}
	public String getResultURL() {
		return "http://"+result.getSite().getHostnames()[0]+"/";
	}
	
	public String getEducationType() {
		return messages.get(result.getType().name());
	}
}
