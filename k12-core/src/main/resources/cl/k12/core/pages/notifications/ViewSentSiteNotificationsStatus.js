var ViewSentSiteNotificationsStatus = {
	showDetailsURL: null,
	updateZone: null,
	
	init: function(eventURL, updateZoneId){
		with (ViewSentSiteNotificationsStatus) {
			showDetailsURL = eventURL;
			updateZone = $(updateZoneId);
		}
	},
	
	/***
	 * Esta funcion se llama desde el componente de la lista de
	 * notificaciones enviadas (ViewSentSiteNotificationsList),
	 * al cargarse para atar los listeners de los eventos.
	 */
	setEventListeners: function(){
		var tableBody = $$('div.sitenotesMid table tbody')[0];
		
		if (tableBody != null) {
			tableBody.delegators('click', {
				'tr': function(event){
					ViewSentSiteNotificationsStatus.goToDetails(event)
				}
			});
		}
	},
	
	goToDetails: function(event){
		var trId = event.findElement('tr').id;
		
		var siteNotificationId = trId.gsub('siteNotificationRow-', '');
		
		var eventURL = ViewSentSiteNotificationsStatus.showDetailsURL + "/" + siteNotificationId;
		
		var successHandler = function(transport){
			var zoneManager = $T(ViewSentSiteNotificationsStatus.updateZone).zoneManager;
			if (!zoneManager) {
				return;
			}
			K12.hideLoading(ViewSentSiteNotificationsStatus.updateZone);
			zoneManager.processReply(transport.responseJSON);
		};
		
		K12.showLoading(ViewSentSiteNotificationsStatus.updateZone);		
		Tapestry.ajaxRequest(eventURL, successHandler);
		
	}
};
