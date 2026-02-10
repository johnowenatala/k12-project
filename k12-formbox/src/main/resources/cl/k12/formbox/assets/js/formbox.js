var K12 = (function(pm, $, T){
	
	var m = pm.FormBox = pm.FormBox || {};
	
	var SEND_FEEDBACK_CONTENT_ID = "formboxFeedbackMessage",
		SEND_FEEDBACK_ZONE = "formboxFeedbackMessage";
	
	m.SEND_FEEDBACK_CONTENT_URL = null;
	
	m.closeFeedback = function() {
		pm.hideWindow();
	};
	
	m.initDeliveries = function() {
		$("#deliveriesTable").delegate("a.feedbackbtn, a.sentFeedbackbtn", "click", function() {
			var url = m.SEND_FEEDBACK_CONTENT_URL.replace("_CONTEXT_", this.rel);
			Tapestry.ajaxRequest(url, {
				parameters : {},
				onSuccess : function(transport) {
					var reply = transport.responseJSON;
					Tapestry.loadScriptsInReply(reply, function(){
						pm.showWindow(reply.content, "Respuesta o comentario", 480, 270);
					});
				}
			});
		});
	};
	
	return pm;
	
}(K12 || {}, jQuery, Tapestry));