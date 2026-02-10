var EditConfiguration = {
	
	showResourceSelector: function(url) {
		var successHandler = function(transport) {
			var reply = transport.responseJSON;
			K12.showWindow(reply.content, "Selecciona el material de portada", 310,294);
			Tapestry.loadScriptsInReply(reply,function(){});
		};
		Tapestry.ajaxRequest(url, successHandler);
	}
};
