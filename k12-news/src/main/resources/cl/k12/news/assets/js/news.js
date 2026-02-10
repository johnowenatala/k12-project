var K12 = (function(pm, $, T){
	
	var m = pm.News = pm.News || {};
	
	var STATUSES_CLASSES = {
			"highlighted" : "leading-post",
			"hidden" : "no-post",
			"published" : "post"
		},
		STATUSES_CLASSES_LIST = (function() {
			var status_list = [];
			for (var status in STATUSES_CLASSES) {
				status_list.push(STATUSES_CLASSES[status]);
			}
			return status_list.join(" ");
		}())
	;
	
	m.updatePostStatusInList = function(newStatus, params) {
		var tr = $(this).closest("tr");
		tr.removeClass(STATUSES_CLASSES_LIST);
		tr.addClass(STATUSES_CLASSES[newStatus]);
		if (params.newStatusText) {
			tr.find("td.status").text(params.newStatusText);
		}
	};
	
	return pm;
	
}(K12 || {}, jQuery, Tapestry));
