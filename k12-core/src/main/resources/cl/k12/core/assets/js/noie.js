var NoIE = Class.create({
	initialize: function(identifier){
		var element;
		element = $(identifier);
		link = element.select("#closeNoIE")[0];
		Event.observe(link, 'click', function(){
			element.remove();
		});
	}
});
