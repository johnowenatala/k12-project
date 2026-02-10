window.selectedResource = 0;

function generateURL(selectedResource) {
	return;
}

var FileBrowserDialogue = {
	init : function() {
	},
	selectResource : function() {
		if (window.selectedResource == 0) {
			alert("Debe seleccionar un material.");
			return false;
		}
		var win = tinyMCEPopup.getWindowArg("window");

		win.document.getElementById(tinyMCEPopup.getWindowArg("input")).value = encodeURI(
				viewResourceURL.replace("_RESOURCE_", window.selectedResource))
				.replace("#", "%23");
		tinyMCEPopup.close();
	},
	selectUploadedImage : function(url) {
		var win = tinyMCEPopup.getWindowArg("window");
		win.document.getElementById(tinyMCEPopup.getWindowArg("input")).value = encodeURI(url);
		// are we an image browser
        if (typeof(win.ImageDialog) != "undefined") {
            // we are, so update image dimensions...
            if (win.ImageDialog.getImageData)
                win.ImageDialog.getImageData();

            // ... and preview if necessary
            if (win.ImageDialog.showPreviewImage)
                win.ImageDialog.showPreviewImage(url);
        }
		if (win.updatePreview && typeof win.updatePreview === "function") {
			win.updatePreview();
		}
        // close popup window
		// hacerlo directamente mata a Chrome...
        //tinyMCEPopup.close();
		// así que lo hacemos con un "delay"
		setTimeout(function(){tinyMCEPopup.close();}, 0);

	}
};