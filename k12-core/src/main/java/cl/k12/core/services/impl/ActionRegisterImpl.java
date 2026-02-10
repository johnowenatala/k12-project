package cl.k12.core.services.impl;

import java.util.Arrays;
import java.util.Date;

import org.apache.commons.lang.ArrayUtils;

import cl.k12.core.exceptions.CantCheckActionSecurityException;
import cl.k12.core.extensions.AccessControlExtension;
import cl.k12.core.model.Action;
import cl.k12.core.model.dao.RegistryDAO;
import cl.k12.core.model.entities.Registry;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.User;
import cl.k12.core.services.ActionRegister;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.util.Defense;
import cl.k12.core.util.K12Utils;

public class ActionRegisterImpl implements ActionRegister {

	private DAOFactory factory;
	private SiteLoader siteLoader;
	private Configuration config;
	
    public ActionRegisterImpl (DAOFactory factory, SiteLoader siteLoader, Configuration config) {
    	this.factory = factory;
    	this.siteLoader = siteLoader;
    	this.config = config;
    }
    
    public void register (User user, Action action, Resource resource, Object ...objects ) throws CantCheckActionSecurityException {
    	Defense.notNull(action, "action");
    	AccessControlExtension extension = config.getExtension(action);
    	getDAO().doSave(new Registry(
    			siteLoader.getThisSite(),
    			user == User.ANONYMOUS ? null : user,
    			new Date(),
    			resource == null? "" : resource.toString(),
    			action.getName(),
    			action.getRequiredAccessLevel().toString(),
    			extension.getHeader().toString(),
    			objects == null? "" : Arrays.toString(ArrayUtils.add(objects, "@"+K12Utils.getInstanceName())),
    			resource,
//    			Esto está mal así, pues es siempre transiente… no sé pq funciona antes de actualizar tapestry y hibernate, pero ya no, así que lo saco
//    			extension.getHeader()
    			null
    			));
    	factory.commit();
    }
    
    private RegistryDAO getDAO() {
    	return factory.getRegistryDAO();
    }
    
//    public void register (ResourceExtension who, String action, Resource what, Date when) {
//    }
//
//    public void register (ResourceExtension who, String action, Date when) {
//    }

}

