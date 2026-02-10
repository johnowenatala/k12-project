K12.TreeResourceSelector = Class.create({
	RESOURCE_GRID_ELEMENT_PREFIX : 'treeGridData_',
	//TREE_GRID_RESOURCE_CSS_SELECTOR : 'div.treeGridResource',
	//TREE_GRID_FOLDER_CSS_SELECTOR : 'div.treeGridFolder',
	TREE_NAME_CSS_SELECTOR : 'div.treeName',
	TREE_GRID_CHILDS_CSS_SELECTOR : 'div.treeGridChilds',
	CONTEXT_RESOURCE_MARKER : '_CONTEXTRESOURCE_',
	CONTEXT_RESOURCE_SELECTED_MARKER : '_CONTEXTSELECTED_',
	RESOURCE_SELECTED_CSS_CLASS: 'treeName_Selected',
	OPENED_FOLDER_CSS_CLASS: 'treeOpenedFolder',
	
	initialize : function(containerId,getFolderWithSelectedURL,getFolderURL,selectedResourceId,callback,selectableFolders) {
		this.selectedResourceId = selectedResourceId;
		this.selectedResource = $(this.RESOURCE_GRID_ELEMENT_PREFIX + this.selectedResourceId);
		//this.getFolderWithSelectedURL = getFolderWithSelectedURL;
		//this.getFolderURL = getFolderURL;
		this.callback = eval(callback);
		this.container = $(containerId);
		if(this.container) {
			this.container.delegators('click', {
				'div.treeGridResource' : this.selectResource.bindAsEventListener(this),
				'div.treeGridFolder' : (selectableFolders ? this.selectAndOpenClose.bindAsEventListener(this) : this.openCloseFolder.bindAsEventListener(this))
			});
		}
		// function privada
		this.getFolderContents = function(folderId) {
			var url = "";
			if(this.selectedResourceId != null) {
				url = getFolderWithSelectedURL.replace(this.CONTEXT_RESOURCE_MARKER, folderId);
				url = url.replace(this.CONTEXT_RESOURCE_SELECTED_MARKER, this.selectedResourceId);
			} else {
				url = getFolderURL.replace(this.CONTEXT_RESOURCE_MARKER, folderId);
			}
			return url;
		};
	},
	
	getResourceIdFromTreeRowId : function(treeRowId) {
		return treeRowId.substring(treeRowId.lastIndexOf("_")+1);
	},
	
	selectAndOpenClose : function(event) {
		this.selectResource(event);
		this.openCloseFolder(event);
	},
	
	selectResource : function(event) {
		var element = event.element();
		if(this.selectedResource != null) {
			this.selectedResource.down(this.TREE_NAME_CSS_SELECTOR).removeClassName(this.RESOURCE_SELECTED_CSS_CLASS);
		}
		this.selectedResource = element;
		this.selectedResource.down(this.TREE_NAME_CSS_SELECTOR).addClassName(this.RESOURCE_SELECTED_CSS_CLASS);
		this.selectedResourceId = this.getResourceIdFromTreeRowId(element.id);
		this.callback.call(this,this.selectedResourceId);
		event.stop();
	},
	
	openCloseFolder: function(event) {
		var element = event.element();
		var childs = element.parentNode.down(this.TREE_GRID_CHILDS_CSS_SELECTOR);
		if(childs) {
			//esta abierta la carpeta, asi q la cierro
			element.parentNode.removeChild(childs);
			element.removeClassName(this.OPENED_FOLDER_CSS_CLASS);
		} else {
			//esta cerrada, asi que la abro
			var folderId = this.getResourceIdFromTreeRowId(element.id);
			var url = this.getFolderContents(folderId);
			var successHandler = (function(transport) {
				var reply = transport.responseJSON;
				element.insert({after: reply.content});
//				try {
//					var viewable = element.parentNode.down(this.TREE_GRID_CHILDS_CSS_SELECTOR).firstDescendant().firstDescendant();
//					/*if(viewable) {
//						viewable.scrollIntoView(false);
//					}*/
//				} catch(e) {
//				}
				element.addClassName(this.OPENED_FOLDER_CSS_CLASS);
				K12.hideLoading(this.container);
				Tapestry.loadScriptsInReply(reply,function(){});
			}).bind(this);
			K12.showLoading(this.container);
			Tapestry.ajaxRequest(url, successHandler);
		}
		event.stop();
	}	
});