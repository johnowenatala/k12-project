K12.ListMessages = {
	gotoMessageURL : "",
	refreshEventURL : "",
	updater : null,
	messageList : null,
	interval : null,
	
	setupUpdateInterval : function(interval) {
		var that = K12.ListMessages;
		that.interval = interval;
		that.updater = new PeriodicalExecuter(that.refreshList, interval);
		$(that.messageList).observe("mouseover", that.renewUpdate);
	},
	
	gotoMessage : function(mailboxName, messageId) {
		location.href = K12.ListMessages.gotoMessageURL + "/" + mailboxName + "/" + messageId;
	},
	
	refreshList : function() {
		var that = K12.ListMessages;
		var zoneManager = Tapestry.findZoneManagerForZone(that.messageList);
		if (!zoneManager) return;
		
		zoneManager.updateFromURL(that.refreshEventURL);
	},
	
	renewUpdate : function() {
		var that = K12.ListMessages;
		
		that.updater.stop();
		delete that.updater;
		that.updater = new PeriodicalExecuter(that.refreshList, that.interval);
	},
	
	updateMessageCount : function(messageBox, quantity) {
		var countHolder = $('messageBoxCount_' + messageBox.toLowerCase());
		if(countHolder) {
			countHolder.innerHTML = quantity;
		}
	}
};

K12.WriteMessages = {
	deleteParentDiv : function(event) {
		var container = event.findElement("div");
		var fragment = $T(container).formFragment;
		if (fragment != undefined) {
			var effect = new Effect.Fade(fragment.element, {
				duration : 0.3,
				afterFinish : function() {
					fragment.element.remove();
				}
			});
		} else {
			new Effect.Fade(container, {
				duration : 0.3,
				afterFinish : function() {
					container.remove();
				}
			});
		}
	}
};