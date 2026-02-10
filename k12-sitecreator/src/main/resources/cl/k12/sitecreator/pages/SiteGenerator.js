function checkAll() {
	$$(".useCheck").each(
		function(s) {
			s.checked = true;
		}
	);
}
function checkNone() {
	$$(".useCheck").each(
		function(s) {
			s.checked = false;
		}
	);
}
function generateNamesStart() {
	var nameInput = $('hostname');
	$$(".resourceTemplateName").each(
		function(s) {
			var l = s.previous("legend").innerHTML;
			s.value = nameInput.value + "-" + l.substring(l.indexOf("/")+1,l.indexOf(".",l.indexOf("/")));
		}
	);
}