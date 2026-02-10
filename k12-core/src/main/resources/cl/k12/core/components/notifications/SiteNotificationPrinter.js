var SiteNotificationPrinter = {
	changeClass: function(notificationId, readStatus){
		notificationDiv = $(notificationId);
		actionLink = notificationDiv.down('a');
		if (readStatus) {
			notificationDiv.removeClassName('unreadNote');
			notificationDiv.addClassName('readNote');
			actionLink.update("Leido");
		} else {
			notificationDiv.removeClassName('readNote');
			notificationDiv.addClassName('unreadNote');
			actionLink.update("No Leido");
		}
	}
}
