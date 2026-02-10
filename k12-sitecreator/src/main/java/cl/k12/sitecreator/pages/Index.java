package cl.k12.sitecreator.pages;


/**
 * Start page of application k12-webapp.
 */
public class Index
{
//	@Inject
//	private ResourceManager rm;
//	
//	@Inject
//	private Configuration config;
//	
//	@Inject
//	private DAOFactory factory;
//	
//	@Inject
//	private HibernateSessionManager hsm;
//	
//	@InjectPage
//	private Index indexPage;
//	
//	private Object[] requestParams = new Object[0];
//
////	public void onActivate(Object ... params) {
////		this.requestParams = params;
////	}
//
//	
//    public String getCurrentTime () {
////    	factory.getUserDAO().find("pepito", "a");
////    	Resource res = factory.getResourceDAO().doRetrieve(1L, false);
////    	res.setPermission(new ResourcePermission());
////    	factory.getResourceDAO().doSave(res);
////		ResourceType rt = 
////		new ResourceType(2,"Carpetita","Carpetata",Version.encodeVersion((short)1, (short)0, (short)2))
////    	factory.getResourceTypeDAO().guardar(rt);
//
////    	for (Folder f : getRoots()) {
////			System.out.println(f.getId()+": "+f.getName());
////		}
////    	System.out.println("REQUEST-LOCALE: "+r.getLocale().getLanguage());
////    	try {
////			rm.createNew(new ResourceType(), new Folder());
////		} catch (UnhandleableException e) {
////			return e.getMessage();
////		} catch (DatabaseException e) {
////			return e.getMessage();
////		}
//    	//EmbeddedResourceLanguageDataTest.main(null);
//    	return Arrays.toString(indexPage.getClass().getInterfaces());
//    	//return Arrays.toString(requestParams);
//    }
    
//	Object onActivate() {
//		return SingleEmptySiteCreator.class;
//    	System.out.println("onActivate()");
//    	return EventReturnConstants.CONTINUE;
//    }
//	Object onActivate(String a, String b, String c) {
//		if ("~jtirado".equals(a) && "crepusculario".equals(b) && "main.html".equals(c)) {
//			System.out.println("Jajá!");
//			
//		}
//		return EventReturnConstants.CONTINUE;
//	}
//    
//    Object onActivate(String a, String b) {
//    	System.out.println("onActivate(String a=\""+a+"\", String bct onActivate() {
//	=\""+b+"\")");
//    	return EventReturnConstants.CONTINUE;
////    	return myOnActivate(a, b);
//    }
//    Object onActivate(String a, String b, Object ... c) {
//    	System.out.println("onActivate(String a=\""+a+"\", String b=\""+b+"\", Object ... c = "+Arrays.toString(c)+")");
//    	return EventReturnConstants.BREAK;
////    	Object[] o = new Object[c.length - 2];
////    	System.arraycopy(c, 2, o, 0, o.length);
////    	return myOnActivate(a, b,o);
//    }
//	Object onActivate(Object ... o) {
//    	System.out.println("onActivate(Object ... o = "+Arrays.toString(o)+")");
//    	return EventReturnConstants.CONTINUE;
//    }
//    
//    private boolean activated = false;
//    
//    Object myOnActivate(String a, String b, Object ... c) {
//    	if (activated) {
//    		return Boolean.FALSE;
//    	}
//		activated = true;
//		System.out.println("myOnActivate(String a=\""+a+"\", String b=\""+b+"\", Object ... c = "+Arrays.toString(c)+")");
//    	return Boolean.FALSE;
//    }
//    
////    @Inject
////    private RequestGlobals r;
//    
//    public List<Folder> getRoots() {
//    	return factory.getFolderDAO().findRootFoldersOnThisSite();
//    }
//    
//    public List<Group> getGroups() {
//    	List<Group> gs = factory.getGroupDAO().findAllOnThisSite();
//    	return gs;
//    }
//    
//    private Map.Entry<Site, Boolean> current;
//    public Map.Entry<Site, Boolean> getCurrent() {
//		return current;
//	}
//    public void setCurrent(Map.Entry<Site, Boolean> current) {
//		this.current = current;
//	}
////    public Set<Map.Entry<Site, Boolean>> getFriendSites() {
////    	return config.getSite().getFriendSites().entrySet();
////    }
//    public Set<Map.Entry<Site, Boolean>> getFriendSites() {
//    	return (config.getSite().getFriendSites().entrySet());
//    }
}