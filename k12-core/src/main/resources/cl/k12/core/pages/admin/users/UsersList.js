var UsersList = {
	userBubbleCSS: "div.userDialog",
	createNewUserURL: null,
	createNewGroupURL: null,
	editGroupURL: null,
	editUserURL: null,
	listGroupsURL: null,
	listUsersURL: null,
	showUserBubble: function(event) {
		var element = event.element();
		var bubble = element.next(UsersList.userBubbleCSS);
		RolloverMenu._show(element,bubble);
	},
	hideUserBubble: function(event) {
		var element = event.element();
		var bubble = element.next(UsersList.userBubbleCSS);
		RolloverMenu._hide(bubble);
	},
	hideUserBubbleFromBubble: function(event) {
		var bubble = event.element();
		RolloverMenu._hide(bubble);
	},
	startUserBubbleCloseTimer: function(event) {
		var element = event.element();
		var bubble = element.next(UsersList.userBubbleCSS);
		UsersList._startUserBubbleCloseTimer(bubble);
	},
	startUserBubbleCloseTimerFromBubble: function(event) {
		var bubble = event.element();
		UsersList._startUserBubbleCloseTimer(bubble);
	},
	cancelUserBubbleCloseTimer: function(event) {
		var element = event.element();
		var bubble = element.next(UsersList.userBubbleCSS);
		UsersList._cancelUserBubbleCloseTimer(bubble);
	},
	cancelUserBubbleCloseTimerFromBubble: function(event) {
		var bubble = event.element();
		UsersList._cancelUserBubbleCloseTimer(bubble);
	},
	_startUserBubbleCloseTimer: function(bubble) {
		RolloverMenu._startCloseTimer(bubble);
	},
	_cancelUserBubbleCloseTimer: function(bubble) {
		RolloverMenu._cancelCloseTimer(bubble);
	},
	/*showCreateNewUserDialog: function() {
		var successHandler = function(transport) {
			var reply = transport.responseJSON;
			K12.showWindow(reply.content, "Creación de usuario", 330,338);
			Tapestry.loadScriptsInReply(reply,function(){});
		};
		Tapestry.ajaxRequest(UsersList.createNewUserURL, successHandler);
		return false;
	},*/
	goTo: function(url) {
		window.location = url;
	},
	fadeMessagePlaceTimer: null,
	updateMessage: function(message) {
		with(UsersList) {
			if(fadeMessagePlaceTimer != null) {
				window.clearTimeout(fadeMessagePlaceTimer);
				fadeMessagePlaceTimer = null;
			}
			$("messagePlace").innerHTML = message;
			new Effect.Appear("messagePlace");
			fadeMessagePlaceTimer = window.setTimeout(function(){new Effect.Fade("messagePlace")},10000);
		}
	}
}