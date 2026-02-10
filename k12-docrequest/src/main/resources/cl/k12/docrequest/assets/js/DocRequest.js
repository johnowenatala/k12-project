K12.DocRequest = {
	toggleComment : function(event) {
		var element = event.element();
		var value = $F(element);
		var parent = element.up("span");
		if (value) {
			parent.addClassName("selected");
		} else {
			parent.removeClassName("selected");
		}
	},
	selectDocRequestRow : function(event) {
		var selectedDocument = event.findElement('tbody');
		if (selectedDocument) {
			var table = selectedDocument.up('table');

			var current = table.select('tbody.selected').first();
			if (current !== selectedDocument) {
				selectedDocument.addClassName("selected");
				if (current) {
					current.removeClassName("selected");
				}
			}

		}
	},
	filterDocRequestRows : function(event) {
		var selectedElement = event.element();
		var form = selectedElement.up('form');
		Event.fire(form, Tapestry.FORM_PROCESS_SUBMIT_EVENT);
	}
};