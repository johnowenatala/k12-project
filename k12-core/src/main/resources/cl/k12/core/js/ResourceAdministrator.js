var ResourceAdministrator = {
	contentZoneId: "updateableContent",
	nameEditorIdPrefix: "",
	getFolderURL: "",
	goToResourceURL: "",
	goToEditResourceURL: "",
	goToEditPermissionsURL: "",
	goBackFolderURL: "",
	createNewURL: "",
	deleteURL: "",
	copyURL: "",
	moveURL: "",
	resourceTargetChoserURL : "",
	homeFolderId: 0,
	currentFolderId: 0,
	selectedResources: new Array(),
	changeSelectedResourcesEvent: "ra:selectedResourcesChanged",
	RESOURCE_ROW_PREFIX: "rowFor-",
	SELECTED_ROW_CLASS: "rowSelected",
	destinationCallback : null,
	newResourceButton: null,
	
	// Acciones
	makeAction: function(action, id) {
		with(ResourceAdministrator) {
			switch(action) {
				case "home":
					getFolder(homeFolderId);
					break;
				case "back":
					updateContent(goBackFolderURL, contentZoneId);
					break;
				case "toFolder":
					getFolder(id);
					break;
				case "toResource":
					goToResource(id);
					break;
				case "newResource":
					createNew(id,currentFolderId);
					break;
				case "edit":
					goToEditResource(selectedResources[0]);
					break;
				case "delete":
					deleteSelected();
					break;
				case "moveTo":
					startDoMove(selectedResources);
					break;
				case "copyTo":
					startDoCopy(selectedResources);
					break;
				case "editPermissions":
					goToEditPermissions(selectedResources[0]);
					break;
			}
		}
	},
	handleSelectedResourcesChanged: function(e) {
		with(ResourceAdministrator) {
			var activated = false;
			if(selectedResources.length > 0) {
				activated = true;
				selectedResources.each(function(s) {
					activated = activated && Element.hasClassName($("rowFor-"+s),"editable");
				});
			}
			if (activated){
				ToolBar.enable('deleteResourceButton');
				ToolBar.enable('copyResourceButton');
				ToolBar.enable('moveResourceButton');
				if(selectedResources.length == 1) {
					ToolBar.enable('permissionsResourceButton');
					ToolBar.enable('editResourceButton');
				} else {
					ToolBar.disable('permissionsResourceButton');
					ToolBar.disable('editResourceButton');
				}
			} else {
				ToolBar.disable('permissionsResourceButton');
				ToolBar.disable('editResourceButton');
				ToolBar.disable('deleteResourceButton');
				ToolBar.disable('copyResourceButton');
				ToolBar.disable('moveResourceButton');
			}
		}
	},
	createNew: function(typeId,parentId) {
		var url = ResourceAdministrator.createNewURL + "/" + typeId + "/" + parentId;
		ResourceAdministrator.sendRequest(url, function(parameters) {
			ResourceAdministrator.getFolder(parentId,function(){
				InPlaceEditors.enterEditMode(ResourceAdministrator.nameEditorIdPrefix + parameters.resourceId);
			});
		});
	},
	deleteSelected: function() {
		var url = ResourceAdministrator.deleteURL;
		ResourceAdministrator.selectedResources.each(function(s) {
			url += "/" + s;
		});
		ResourceAdministrator.sendRequest(url, function() {ResourceAdministrator.getFolder(ResourceAdministrator.currentFolderId);});
	},
	goToResource: function(resourceId) {
		if(resourceId <= 0) return;
		location.href = ResourceAdministrator.goToResourceURL + "/" + resourceId;
	},
	goToEditResource: function(resourceId) {
		location.href = ResourceAdministrator.goToEditResourceURL + "/" + resourceId;
	},
	goToEditPermissions: function(resourceId) {
		location.href = ResourceAdministrator.goToEditPermissionsURL + "/" + resourceId;
	},
	getFolder: function(folderId,callback) {
		var url = ResourceAdministrator.getFolderURL + "/" + folderId;
		ResourceAdministrator.updateContent(url, ResourceAdministrator.contentZoneId,callback);
	},
	startDoMove: function(resourcesToMove) {
		ResourceAdministrator.askDestination("Mover a...",function(selectedFolderId){
			ResourceAdministrator.doMove(resourcesToMove,selectedFolderId);
		});
	},
	doMove : function(resourcesToMove, toFolderId) {
		var url = ResourceAdministrator.moveURL;
		url += "/" + toFolderId;
		resourcesToMove.each(function(s) {
			url += "/" + s;
		});
		ResourceAdministrator.sendRequest(url, function() {ResourceAdministrator.getFolder(ResourceAdministrator.currentFolderId);});
	},
	startDoCopy: function(resourcesToCopy) {
		ResourceAdministrator.askDestination("Copiar en...",function(selectedFolderId){
			ResourceAdministrator.doCopy(resourcesToCopy,selectedFolderId);
		});
	},
	doCopy : function(resourcesToCopy, toFolderId) {
		var url = ResourceAdministrator.copyURL;
		url += "/" + toFolderId;
		resourcesToCopy.each(function(s) {
			url += "/" + s;
		});
		ResourceAdministrator.sendRequest(url, function() {ResourceAdministrator.getFolder(ResourceAdministrator.currentFolderId);});	
	},
	askDestination : function(message,callback) {
		ResourceAdministrator.destinationCallback = callback;
		var successHandler = function(transport) {
			var reply = transport.responseJSON;
			K12.showWindow(reply.content,message,300,250);
			Tapestry.loadScriptsInReply(reply,function(){});
		};
		Tapestry.ajaxRequest(ResourceAdministrator.resourceTargetChoserURL, successHandler);
	},
	handleRowClick: function(e, which, resourceId) {
		if (!e) var e = window.event;
		if((Prototype.Browser.MAC && e.metaKey) || (e.ctrlKey && !Prototype.Browser.MAC)) {
			ResourceAdministrator.toggleSelectRow(which, resourceId);
		} else {
			ResourceAdministrator.selectRow(which, resourceId);
		}
	},
	clearSelectedRows: function() {
		ResourceAdministrator.selectedResources.each(function(s) {
			Element.removeClassName($(ResourceAdministrator.RESOURCE_ROW_PREFIX + s),ResourceAdministrator.SELECTED_ROW_CLASS);
		});
		ResourceAdministrator.selectedResources.clear();
	},
	selectRow: function(which, resourceId) {
		ResourceAdministrator.clearSelectedRows();
		ResourceAdministrator.addResourceToList(resourceId);
		Element.addClassName(which,ResourceAdministrator.SELECTED_ROW_CLASS);
	},
	toggleSelectRow: function(which, resourceId) {
		with(ResourceAdministrator) {
			if(isResourceSelected(resourceId)) {
				// la fila ya esta seleccionada
				removeResourceFromList(resourceId);
				Element.removeClassName(which,SELECTED_ROW_CLASS);
			} else {
				addResourceToList(resourceId);
				Element.addClassName(which,SELECTED_ROW_CLASS);
			}
		}
	},
	
	// auxiliares para las acciones
	updateContent: function(url, updateZone, callback) {
		var successHandler = function(transport) {
			var zoneManager = $T(updateZone).zoneManager;
			if (!zoneManager) {
				return;
			}
			zoneManager.processReply(transport.responseJSON);
			if(transport.responseJSON.message) {
				ResourceAdministrator.updateMessage(transport.responseJSON.message);
			}
			K12.hideLoading(updateZone);
			if(callback != null) {
				callback.call();
			}
		};
		K12.showLoading(updateZone);
		Tapestry.ajaxRequest(url, successHandler);
	},
	sendRequest: function(url, callback) {
		var successHandler = function(transport) {
			var reply = transport.responseJSON;
			if(reply.success) {
				//exito!!
				ResourceAdministrator.updateMessage(reply.message);
			} else {
				ResourceAdministrator.updateMessage(reply.message);
				//error!!
			}
			callback.call(null,reply.callbackParameters);
		};
		Tapestry.ajaxRequest(url, successHandler);
	},
	fadeMessagePlaceTimer: null,
	updateMessage: function(message) {
		with(ResourceAdministrator) {
			if(fadeMessagePlaceTimer != null) {
				window.clearTimeout(fadeMessagePlaceTimer);
				fadeMessagePlaceTimer = null;
			}
			$("messagePlace").innerHTML = message;
			new Effect.Appear("messagePlace");
			fadeMessagePlaceTimer = window.setTimeout(function(){new Effect.Fade("messagePlace")},10000);
		}
	},
	
	//Esta no se está usando
	generateClickEvent: function(toWhat) {
		if(Prototype.Browser.IE) {
			toWhat.click();
			return;
		}
		var newEvt = document.createEvent("MouseEvents"); 
		// initialize as click with button ID 3 
		newEvt.initMouseEvent("click", true, true, window, 0, 0, 0, 0, 0, false, false, false, false, 3, null);
		toWhat.dispatchEvent(newEvt);
	},
	
	// Manejo de recursos seleccionados
	addResourceToList: function(resourceId) {
		with(ResourceAdministrator) {
			selectedResources.push(resourceId);
			$(contentZoneId).fire(changeSelectedResourcesEvent);
		}
	},
	removeResourceFromList: function(resourceId) {
		with(ResourceAdministrator) {
			selectedResources = selectedResources.without(resourceId);
			$(contentZoneId).fire(changeSelectedResourcesEvent);
		}
	},
	resetSelectedResources: function() {
		with(ResourceAdministrator) {
			selectedResources.clear();
			$(contentZoneId).fire(changeSelectedResourcesEvent);
		}
	},
	isResourceSelected: function(resourceId) {
		if(ResourceAdministrator.selectedResources.indexOf(resourceId) >= 0) return true;
		return false;
	}
};
