var ToolBar = {
	initButton: function(button, onclickFunction,disabled) {
		button = $(button);
		Event.observe(button,'click',function() {if (button.toolBarEnable) onclickFunction.call(button); },true);
		if (disabled) {
			ToolBar.disable(button);
		} else {
			ToolBar.enable(button);
		}
	},
	enable: function(button) {
		button = $(button);
		button.toolBarEnable = true;
		//button.addClassName("toolBarButton");
		button.removeClassName("toolBarButtonDisabled");
		var span = button.firstDescendant();
//		if (span.hasClassName("toolbarImg")) {
//			span.style.backgroundPosition = "";
//		}
	},
	disable: function(button) {
		button = $(button);
		button.toolBarEnable = false;
		button.addClassName("toolBarButtonDisabled");
		//button.removeClassName("toolBarButton");
		var span = button.firstDescendant();
//		if (span.hasClassName("toolbarImg")) {
//			var height = parseInt(span.getStyle('height'));
//		}
	},
	toggle: function(button) {
		button = $(button);
		if (button.toolBarEnable) {
			ToolBar.disable(button);
		} else {
			ToolBar.enable(button);
		}
	}
}; 