var WriteSiteNotification = {
	selectAllCheckbox: null,
	
	init: function(selectAllCheckboxId){
		with (WriteSiteNotification) {
			selectAllCheckbox = $(selectAllCheckboxId);
			
			var schoolsDiv = $('enabledSchools');
			
			schoolsDiv.delegators('change', {
				'input.useCheck': checkAllChecked
			});
			
			Event.observe(selectAllCheckbox, 'click', function(){
				toggleCheck(selectAllCheckbox);
			});
			
		}
	},
	
	toggleCheck: function(checkbox){
		$$(".useCheck").each(function(s){
			WriteSiteNotification.toggleSites(s, checkbox.checked);
		});
	},
	
	toggleSites: function(item, value){
		if (value) {
			item.checked = true;
		}
		else {
			item.checked = false;
		}
	},
	
	checkAllChecked: function(){
		var values = $$(".useCheck").pluck('checked');
		with (WriteSiteNotification) {
			if (values.indexOf(false) == -1) {
				selectAllCheckbox.checked = true;
			}
			else {
				selectAllCheckbox.checked = false;
			}
		}
	}
};
