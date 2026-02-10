package cl.k12.sitecreator.components;

import java.io.File;
import java.util.List;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.ioc.annotations.Symbol;
import org.hibernate.Hibernate;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.services.DAOFactory;
import cl.k12.core.util.SymbolConstants;

public class EnvironmentChecker {

	@Parameter(allowNull=false,defaultPrefix=BindingConstants.LITERAL,required=true)
	private String type;
	
	@Property
	private String title;
	@Property
	private String infoMessage;
	@Property
	private String warningMessage;
	@Property
	private String errorMessage;
	@Property
	private String successMessage;
	
	@Inject
	private Messages messages;
	
	@Inject @Symbol(SymbolConstants.FILES_LOCATION)
	private String fileLocation;
	@Inject @Symbol(SymbolConstants.MOUNT_VERIFICATION_FILE)
	private String verificationFile;
	
	void setupRender() {
		if ("DB".equals(type)) {
			title = messages.get("production-db");
			if (!checkProductionDatabase()) {
				reportTestFail( messages.get("production-db-fail") );
			} else {
				reportTestSuccess( messages.get("production-db-ok") );
			}
		} else if ("K12FILES".equals(type)) {
			title = messages.format("production-k12files",fileLocation);
			try {
				checkProductionK12Files();
				reportTestSuccess( messages.format("production-k12files-ok",fileLocation) );
			} catch (Exception e) {
				reportTestFail( messages.format("production-k12files-fail",fileLocation,e.getMessage()) ); 
			}
		} else {
			title = messages.get("undefined-check");
			errorMessage = title;
		}
	}
	
	@Inject
	private Session session;
	@Inject
	private Logger logger;
	
	@SuppressWarnings("unchecked")
	private boolean checkProductionDatabase() {
		String hostname = null;
		List<Object[]> results = session.createSQLQuery("SHOW VARIABLES LIKE 'hostname'")
			.addScalar("Variable_name",Hibernate.STRING)
			.addScalar("Value",Hibernate.STRING).list();
		for (Object[] objects : results) {
			if (objects.length != 2) {
				logger.debug("no 2 rows");
			}
			if (objects.length == 2 && "hostname".equals(objects[0])) {
				hostname = (String)objects[1];
				logger.debug("Assigned hostname as "+hostname);
			}
		}
		if ("margot".equals(hostname)) {
			return true;
		}
		return false;
	}
	
	private void checkProductionK12Files() throws Exception {
		//alive flare
		File flare = new File(fileLocation+"/"+verificationFile); 
		if (!flare.isFile() || !flare.canRead()) {
			throw new Exception("Could not read "+flare);
		}
		//production flare
		flare = new File(fileLocation+"/"+"PRODUCTION_FLARE"); 
		if (!flare.isFile() || !flare.canRead()) {
			throw new Exception("This is not the production environment. Production flare not found. "+flare);
		}
		File testFile = null;
		testFile = new File(fileLocation,"WriteTest."+((int)(Math.random()*Integer.MAX_VALUE))+".tmp");
		if (!testFile.createNewFile()) {
			throw new Exception("Could not write a test file: "+testFile);
		}
		if (!testFile.delete()) {
			testFile.deleteOnExit();
		}
	}
	
	private void reportTestSuccess(String message) {
		warningMessage = message;
	}
	private void reportTestFail(String message) {
		errorMessage = message;
	}
}
