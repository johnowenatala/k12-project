package cl.k12.core.pages.resourcepermission;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.InjectPage;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.corelib.components.Zone;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.exceptions.AccessNotAllowedException;
import cl.k12.core.extensions.folder.entities.Folder;
import cl.k12.core.extensions.internal.CoreAction;
import cl.k12.core.model.AccessLevel;
import cl.k12.core.model.ResourceVersion;
import cl.k12.core.model.entities.Group;
import cl.k12.core.model.entities.Resource;
import cl.k12.core.model.entities.User;
import cl.k12.core.pages.ViewCore;
import cl.k12.core.pages.error.ResourceHandlingError;
import cl.k12.core.services.AccessControlManager;
import cl.k12.core.services.Configuration;
import cl.k12.core.services.GroupManager;
import cl.k12.core.services.ResourceManager;
import cl.k12.core.services.UserManager;
import cl.k12.core.util.EventReturnConstants;

public final class EditResourcePermission {

	static enum SimpleViewType {
		EVERYONE, ALLUSERS, SOMEUSERS
	};

	@Inject
	private Configuration config;
	@Inject
	private Block editors;
	@Inject
	private Block viewers;
	@Inject
	private ResourceManager resourceManager;
	@Inject
	private AccessControlManager manager;
	@Inject
	private UserManager userManager;
	@Inject
	private GroupManager groupManager;
	@InjectPage
	private ResourceHandlingError errorPage;
	
	@Property
	private Resource resource = null;

	@Persist
	private Date cacheDate;

	@Persist
	private Map<String, List<String>> cacheResults;

	@Persist
	private Map<String, Integer> usersCache;

	@Persist
	private Map<String, Integer> groupsCache;

	@Property
	private SimpleViewType viewType;

	@Property
	private List<Group> editGroups;
	@SuppressWarnings("unused")
	@Property
	private Group editGroup;

	@Property
	private List<User> editUsers;
	
	@SuppressWarnings("unused")
	@Property
	private User editUser;

	@Property
	private List<Group> viewGroups;
	@SuppressWarnings("unused")
	@Property
	private Group viewGroup;
	
	@Property
	private List<User> viewUsers;
	
	@SuppressWarnings("unused")
	@Property
	private User viewUser;

	@Property
	private String newUserOrGroup;

	private Collection<Resource> breadCrumbs = null;
	
	@SuppressWarnings("unused")
	@Property
	private Resource breadCrumb;
	
	@SuppressWarnings("unused")
	@Property 
	private String infoMessage;
	@SuppressWarnings("unused")
	@Property 
	private String warningMessage;
	@SuppressWarnings("unused")
	@Property 
	private String errorMessage;
	@SuppressWarnings("unused")
	@Property 
	private String successMessage;

	@Component
	private Zone messagesZone;

	Object onActivate() {
		if (resource == null) {
			return ViewCore.class;
		}
		return EventReturnConstants.BREAK;
	}

	Object onActivate(long resourceId) {
		resource = null;
		try {
			resource = resourceManager.get(resourceId, ResourceVersion.NEXT);
			manager.check(CoreAction.EDIT_RESOURCE_PERMISSION.toAction(), resource);
		} catch (Exception e) {
			return errorPage.setMessage(e.getLocalizedMessage());
		}
		return EventReturnConstants.BREAK;
	}

	Object onPassivate() {
		if (resource == null) {
			return null;
		}
		return resource.getId();
	}

	void setupRender() {
		if (resource.getPermission().getEveryoneAccess().compareTo(AccessLevel.VIEW) >= 0) {
			viewType = SimpleViewType.EVERYONE;
		} else if (resource.getPermission().getUsersAccess().compareTo(AccessLevel.VIEW) >= 0) {
			viewType = SimpleViewType.ALLUSERS;
		} else {
			viewType = SimpleViewType.SOMEUSERS;
		}

		editGroups = new ArrayList<Group>();
		editUsers = new ArrayList<User>();
		for (Map.Entry<Group, AccessLevel> groupAccessEntry : resource.getPermission().getGroupAccessLevel().entrySet()) {
			if (groupAccessEntry.getValue().compareTo(AccessLevel.VIEW_AND_EDIT) >= 0) {
				editGroups.add(groupAccessEntry.getKey());
			}
		}
		for (Map.Entry<User, AccessLevel> userAccessEntry : resource.getPermission().getUserAccessLevel().entrySet()) {
			if (userAccessEntry.getValue().compareTo(AccessLevel.VIEW_AND_EDIT) >= 0) {
				editUsers.add(userAccessEntry.getKey());
			}
		}
		Collections.sort(editUsers);
		Collections.sort(editGroups);
		
		
		viewGroups = new ArrayList<Group>();
		viewUsers = new ArrayList<User>();
		for (Map.Entry<Group, AccessLevel> groupAccessEntry : resource.getPermission().getGroupAccessLevel().entrySet()) {
			if (groupAccessEntry.getValue() == AccessLevel.VIEW) {
				viewGroups.add(groupAccessEntry.getKey());
			}
		}
		for (Map.Entry<User, AccessLevel> userAccessEntry : resource.getPermission().getUserAccessLevel().entrySet()) {
			if (userAccessEntry.getValue() == AccessLevel.VIEW) {
				viewUsers.add(userAccessEntry.getKey());
			}
		}
		Collections.sort(viewUsers);
		Collections.sort(viewGroups);
		
		clearCache();

	}
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	void afterRender() {
		javaScriptSupport.addScript(
			"$('overR').clonePosition('viewersZone');" +
			"$('overR').setOpacity(0.3);" +
			"checkSomeUsers();" +
			"$('justSomeUsers').observe('click', function() {checkSomeUsers();});" +
			"$('justAllUsers').observe('click', function() {checkSomeUsers();});" +
			"$('everyone').observe('click', function() {checkSomeUsers();});"
		);
	}

	public Collection<Resource> getBreadCrumbs() {
		if (breadCrumbs != null) {
			return breadCrumbs;
		}
		List<Resource> breadCrumbsCreate = new ArrayList<Resource>();
		try {
			long lastId = resource.getId();
			Resource current = resourceManager.get(resource.getParent());
			while (current.getId() != lastId) {
				breadCrumbsCreate.add(current);
				lastId = current.getId();
				current = resourceManager.get(current.getParent());
			}
			breadCrumbsCreate.remove(breadCrumbsCreate.size() - 1);
			Collections.reverse(breadCrumbsCreate);
			breadCrumbs = breadCrumbsCreate;
			return breadCrumbs;
		} catch (Exception e) {
			breadCrumbs = Collections.emptyList();
			return breadCrumbs;
		}
	}

	public long getRootFolderId() {
		return config.getRootFolder().getId();
	}
	
	public SimpleViewType getEveryone() {
		return SimpleViewType.EVERYONE;
	}

	public SimpleViewType getJustAllUsers() {
		return SimpleViewType.ALLUSERS;
	}
	public SimpleViewType getJustSomeUsers() {
		return SimpleViewType.SOMEUSERS;
	}
	public boolean isSomeUsers() {
		return viewType == SimpleViewType.SOMEUSERS;
	}

	void onClickFromEveryone() {
		try {
			manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_VIEW.toAction(), resource, true);
			manager.simpleChangeViewPermission(resource, true);
		} catch (AccessNotAllowedException e) {
			e.printStackTrace();
		}
	}

	void onClickFromJustAllUsers() {
		try {
			manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_VIEW.toAction(), resource, false);
			manager.simpleChangeViewPermission(resource, false);
		} catch (AccessNotAllowedException e) {
			e.printStackTrace();
		}
	}
	
	void onClickFromJustSomeUsers() {
		try {
			manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_VIEW.toAction(), resource, false);
			manager.simpleDenyViewPermissions(resource);
		} catch (AccessNotAllowedException e) {
			e.printStackTrace();
		}
	}

	Object onSuccessFromAddViewForm() {
		cache();
		if (newUserOrGroup != null) {
			newUserOrGroup = newUserOrGroup.trim();
			try {
				if (usersCache.containsKey(newUserOrGroup)) {
					addViewUser(userManager.loadUser(usersCache.get(newUserOrGroup)));
				} else if (groupsCache.containsKey(newUserOrGroup)) {
					addViewGroup(groupManager.loadGroup(groupsCache.get(newUserOrGroup)));
				} else if (newUserOrGroup.startsWith("(u)") || newUserOrGroup.startsWith("(U)")) {
					User user = userManager.findUser(newUserOrGroup.substring(3).trim());
					if (user != null) {
						addViewUser(user);
					}
				} else if (newUserOrGroup.startsWith("(g)") || newUserOrGroup.startsWith("(G)")) {
					Group group = groupManager.findGroup(newUserOrGroup.substring(3).trim());
					if (group != null) {
						addViewGroup(group);
					}
				} else {
					User user = userManager.findUser(newUserOrGroup);
					if (user != null) {
						addViewUser(user);
					} else {
						Group group = groupManager.findGroup(newUserOrGroup);
						if (group != null) {
							addViewGroup(group);
						}
					}
				}
			} catch (AccessNotAllowedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			newUserOrGroup = "";
		}
		setupRender();
		return viewers;
	}
	
	Object onSuccessFromAddForm() {
		cache();
		if (newUserOrGroup != null) {
			newUserOrGroup = newUserOrGroup.trim();
			try {
				if (usersCache.containsKey(newUserOrGroup)) {
					addUser(userManager.loadUser(usersCache.get(newUserOrGroup)));
				} else if (groupsCache.containsKey(newUserOrGroup)) {
					addGroup(groupManager.loadGroup(groupsCache.get(newUserOrGroup)));
				} else if (newUserOrGroup.startsWith("(u)") || newUserOrGroup.startsWith("(U)")) {
					User user = userManager.findUser(newUserOrGroup.substring(3).trim());
					if (user != null) {
						addUser(user);
					}
				} else if (newUserOrGroup.startsWith("(g)") || newUserOrGroup.startsWith("(G)")) {
					Group group = groupManager.findGroup(newUserOrGroup.substring(3).trim());
					if (group != null) {
						addGroup(group);
					}
				} else {
					User user = userManager.findUser(newUserOrGroup);
					if (user != null) {
						addUser(user);
					} else {
						Group group = groupManager.findGroup(newUserOrGroup);
						if (group != null) {
							addGroup(group);
						}
					}
				}
			} catch (AccessNotAllowedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			newUserOrGroup = "";
		}
		setupRender();
		return editors;
	}

	private void addUser(User user) throws AccessNotAllowedException {
		manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_EDIT.toAction(), resource, "user-add", user.getId());
		manager.simpleAddEditor(resource, user);
	}

	private void addGroup(Group group) throws AccessNotAllowedException {
		manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_EDIT.toAction(), resource, "group-add", group.getId());
		manager.simpleAddEditor(resource, group);
	}
	
	private void addViewUser(User user) throws AccessNotAllowedException {
		manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_VIEW.toAction(), resource, "user-add", user.getId());
		manager.simpleAddViewer(resource, user);
	}
	
	private void addViewGroup(Group group) throws AccessNotAllowedException {
		manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_VIEW.toAction(), resource, "group-add", group.getId());
		manager.simpleAddViewer(resource, group);
	}
	
	Object onRemoveUser(int userId) {
		try {
			manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_EDIT.toAction(), resource, "user-remove", userId);
			manager.simpleRemove(resource, userManager.loadUser(userId));
		} catch (AccessNotAllowedException e) {
			e.printStackTrace();
		}
		setupRender();
		return editors;
	}
	
	Object onRemoveViewUser(int userId) {
		try {
			manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_VIEW.toAction(), resource, "user-remove", userId);
			manager.simpleRemove(resource, userManager.loadUser(userId));
		} catch (AccessNotAllowedException e) {
			e.printStackTrace();
		}
		setupRender();
		return viewers;
	}

	Object onRemoveGroup(int groupId) {
		try {
			manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_EDIT.toAction(), resource, "group-remove",
							groupId);
			manager.simpleRemove(resource, groupManager.loadGroup(groupId));
		} catch (AccessNotAllowedException e) {
			e.printStackTrace();
		}
		setupRender();
		return editors;
	}
	
	Object onRemoveViewGroup(int groupId) {
		try {
			manager.check(CoreAction.EDIT_RESOURCE_PERMISSION_CHANGE_VIEW.toAction(), resource, "group-remove",
					groupId);
			manager.simpleRemove(resource, groupManager.loadGroup(groupId));
		} catch (AccessNotAllowedException e) {
			e.printStackTrace();
		}
		setupRender();
		return viewers;
	}

	List<String> onProvideCompletionsFromNewUserOrGroup(String searchPrefix) {
		cache();
		if (cacheResults.containsKey(searchPrefix)) {
			return cacheResults.get(searchPrefix);
		}

		List<String> results = markSearchResults(searchPrefix, userManager.findUsersStartingWith(searchPrefix, 5,
				resource.getPermission().getUserAccessLevel().keySet()), groupManager.findGroupsStartingWith(
				searchPrefix, 5, resource.getPermission().getGroupAccessLevel().keySet()));
		cacheResults.put(searchPrefix, results);
		return results;
	}
	
	List<String> onProvideCompletionsFromNewUserOrGroupForView(String searchPrefix) {
		cache();
		if (cacheResults.containsKey(searchPrefix)) {
			return cacheResults.get(searchPrefix);
		}
		
		List<String> results = markSearchResults(searchPrefix, userManager.findUsersStartingWith(searchPrefix, 5,
				resource.getPermission().getUserAccessLevel().keySet()), groupManager.findGroupsStartingWith(
						searchPrefix, 5, resource.getPermission().getGroupAccessLevel().keySet()));
		cacheResults.put(searchPrefix, results);
		return results;
	}

	private List<String> markSearchResults(String search, List<User> users, List<Group> groups) {
		List<String> results = new ArrayList<String>();
		String quotedSearch = Pattern.quote(search);
		Pattern pattern = Pattern.compile("\\A" + quotedSearch + ".*", Pattern.CASE_INSENSITIVE);
		String result = "";
		for (User user : users) {
			result = "<span class=\"oneUsers\"><span style=\"display:none;\">(u)</span> "
					+ mark(search, pattern, user.getUsername());
			if (user.getFirstName() != null || user.getLastName() != null) {
				result += " <span class=\"informal\">(" + mark(search, pattern, user.getFirstName())
						+ " " + mark(search, pattern, user.getLastName()) + ")</span>";
			}
			result += "</span>";
			usersCache.put("(u) " + user.getUsername(), user.getId());
			results.add(result);
		}
		for (Group group : groups) {
			result = "<span class=\"groupUsers\"><span style=\"display:none;\">(g)</span> "
					+ mark(search, pattern, group.getName());
			result += "</span>";
			groupsCache.put("(g) " + group.getName(), group.getId());
			results.add(result);
		}
		return results;
	}

	private String mark(String search, Pattern searchPattern, String text) {
		String toMark;
		if (text == null || text.isEmpty()) {
			return "";
		}
		if (searchPattern.matcher(text).matches()) {
			toMark = text.substring(0, search.length());
			text = text.substring(search.length());
			toMark = toMark.replace("<", "&lt;");
			toMark = toMark.replace(">", "&gt;");
			text = text.replace("<", "&lt;");
			text = text.replace(">", "&gt;");
			return "<span class=\"result\">" + toMark + "</span>" + text;
		}
		text = text.replace("<", "&lt;");
		text = text.replace(">", "&gt;");
		return text;
	}

	private void cache() {
		Date now = new Date();
		if (cacheDate == null || now.getTime() - cacheDate.getTime() > 60000) {
			clearCache();
		}
	}
	
	private void clearCache() {
		cacheDate = new Date();
		cacheResults = new HashMap<String, List<String>>();
		usersCache = new HashMap<String, Integer>();
		groupsCache = new HashMap<String, Integer>();
	}
	
	public boolean isFolder() {
		return resource instanceof Folder;
	}
	
	
	public Object onApplyToChildren() {
		try {
			List<Resource> failedResources = manager.copyPermissionsToChildren(resource);
			if (failedResources.isEmpty()) { 
				successMessage = "Permisos aplicados exitosamente a todos los materiales";
			} else {
				warningMessage = "Permisos aplicados exitosamente a algunos materiales. No fue posible aplicar permisos en ("+failedResources.size()+") materiales porque no poseía los permisos necesarios.";
			}
		} catch (Exception e) {
			e.printStackTrace();
			errorMessage = "Ocurrió un error y no fue posible aplicar los permisos ("+e.getClass().getName()+")";
		}
		return messagesZone.getBody();
	}
}
