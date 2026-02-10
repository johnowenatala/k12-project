K12.PhotoAlbum = (function(){
	
	var DELETED_PHOTO_CSS_CLASS = "deletedPhoto",
		PHOTOS_ZONE = "photosZone";
		PHOTO_CONTAINER_CSS_SELECTOR = "div.photoContainer",
		PHOTO_DISPLAY_CSS_SELECTOR = "a.photoDisplay",
		PHOTOS_DIV_ID = "onlyPhotos",
		DELETED_PHOTOS_UNDO_TIME = 20,
		ARROWS = {LEFT : 37, RIGHT : 39},
		fancyboxOptions = {type : 'image', titlePosition : 'inside', hideOnContentClick : true, overlayShow : false, transitionIn : 'elastic', transitionOut : 'elastic'},
		timers = $H();
	
	function removePhotoContainer(container) {
		if (container && container.hasClassName("deletedPhoto")) {
			Effect.Fade(container, {afterFinish: function(){Tapestry.remove(container)}});
		}
	}
	
	function findContainer(event) {
		return event.findElement("div.photoContainer");
	}
	
	function findActions(container) {
		return container.down("div.photoActions");
	}
	
	return {
		showPhotoActions : function(event) {
			var container, actions;
			if ((container = findContainer(event)) && (actions = findActions(container))) {
				actions.show();
			}
		},
		
		hidePhotoActions : function(event) {
			var form, inputHidden;
			if ((form = event.findElement("form")) && (inputHidden = form.down("input.ignored"))) {
				var beforeValue = inputHidden.value;
				form.down("textarea").value = beforeValue;
				var container, actions;
				if ((container = findContainer(event)) && (actions = findActions(container))) {
					actions.hide();
				}
			} 
		},
		
		deletePhotoContainer : function(photoContainerId) {
			var photoContainer = $(photoContainerId);
			if (photoContainer) {
				photoContainer.addClassName(DELETED_PHOTO_CSS_CLASS);
				timers.set(photoContainer.id, removePhotoContainer.delay(DELETED_PHOTOS_UNDO_TIME, photoContainer));
			}
		},
		
		undeletePhotoContainer : function(photoContainerId) {
			var photoContainer = $(photoContainerId);
			if (photoContainer) {
				var timer;
				if (timer = timers.get(photoContainer.id)) {
					window.clearTimeout(timer);
					timers.unset(photoContainer.id);
				}
				photoContainer.removeClassName(DELETED_PHOTO_CSS_CLASS);
			}
		},
		
		setupPhotos : function(specs) {
			
			$(PHOTOS_DIV_ID).delegators('click', {
				'a.showPhotoActions' : this.showPhotoActions
			});
			
			jQuery("#" + PHOTOS_DIV_ID).sortable({
				scroll : true,
				cancel : "." + DELETED_PHOTO_CSS_CLASS,
				opacity : 0.5,
				handle : "span.movingImages",
				start : function(event, ui){
					jQuery(specs.photoDisplaySelector, ui.item).fancybox("noNext");
				},
				update : function() {
					var zone = Tapestry.findZoneManagerForZone(PHOTOS_ZONE);
					if (zone) {
						var url = specs.reorderURL + "&" + jQuery(this).sortable('serialize', {key : "newPositions[]"});
						zone.updateFromURL(url);
					}
				}
			});
			jQuery(PHOTO_DISPLAY_CSS_SELECTOR).fancybox(fancyboxOptions);
		},
		
		setupOnePhoto : function(photoContainerId) {
			jQuery("#" + photoContainerId + " " + PHOTO_DISPLAY_CSS_SELECTOR).fancybox(fancyboxOptions);
		},
		
		newImageCallback : function(params) {
		},
		
		setupArrowKeys : function() {
			var prevPhotoURL = $j("#previousPhotoButton").attr("href"),
				nextPhotoURL = $j("#nextPhotoButton").attr("href");
			$j(document).keydown(
				function(e) {
					if ($j(e.target).is(":input")) {
						return;
					}
					var photoURL;
					if ((e.which == ARROWS.LEFT && (photoURL = prevPhotoURL)) ||
						(e.which == ARROWS.RIGHT && (photoURL = nextPhotoURL))) {
						window.location.href = photoURL;
						e.preventDefault();
					}
				}
			);
		}
	};
	
})();