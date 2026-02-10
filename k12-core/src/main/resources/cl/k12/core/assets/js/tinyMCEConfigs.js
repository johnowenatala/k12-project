K12.fileBrowser = function(field_name, url, type, win, resourceId) {
	var pattern = /^[\w\/\.\-_:]+$/;
	var currentValue = win.document.getElementById(field_name).value;
	if(!pattern.test(currentValue)) {
		currentValue = "";
	}
	var urlParam = currentValue;
	switch(type) {
	case "file":
		tinyMCE.activeEditor.windowManager.open({
	        file : "/icore/resourcebrowser" + urlParam,
	        title : "Explorador de Materiales",
	        width : 400,
	        height : 280,
	        resizable : false,
	        maximizable : false,
	        inline : true,
	        close_previous : false
	    }, {
	        window : win,
	        input : field_name
	    });
		break;
	case "image":
	case "media":
		var params = "";
		if(resourceId) {
			params = resourceId + "/";
		}
		params += type + "/true";
		tinyMCE.activeEditor.windowManager.open({
	        file : "/icore/resourceuploader/" + params,
	        title : "Subir multimedia",
	        width : 300,
	        height : 100,
	        resizable : false,
	        maximizable : false,
	        scrollbars : "no",
	        inline : true,
	        close_previous : false
	    }, {
	        window : win,
	        input : field_name
	    });
		break;
	}
	return false;
};

K12.tinyMCEConfigs = {
	base: {
		doctype : '<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">',
		mode : "specific_textareas",
		theme : "advanced",
		language : "es",
		dialog_type : "modal",
		theme_advanced_toolbar_location : "top",
		relative_urls : false,
		gecko_spellcheck : true,
		skin : "o2k7",
		skin_variant : "silver",
		cleanup_on_startup : true,
		paste_retain_style_properties: "all",
		paste_strip_class_attributes: "mso",
		invalid_elements : "script,input,form",
		fix_list_elements : true,
		fix_table_elements : true,
		fix_nesting : true,
		valid_elements : "@[id|class|style|title|dir<ltr?rtl|lang|xml::lang],"
			+ "a[rel|rev|charset|hreflang|tabindex|accesskey|type|"
			+ "name|href|target|title|class],strong/b,em/i,strike,u,"
			+ "#p,-ol[type|compact],-ul[type|compact],-li,br,img[longdesc|usemap|"
			+ "src|border|alt=|title|hspace|vspace|width|height|align],-sub,-sup,"
			+ "-blockquote,-table[border=0|cellspacing|cellpadding|width|frame|rules|"
			+ "height|align|summary|bgcolor|background|bordercolor],-tr[rowspan|width|"
			+ "height|align|valign|bgcolor|background|bordercolor],tbody,thead,tfoot,"
			+ "#td[colspan|rowspan|width|height|align|valign|bgcolor|background|bordercolor"
			+ "|scope],#th[colspan|rowspan|width|height|align|valign|scope],caption,-div,"
			+ "-span,-code,-pre,address,-h1,-h2,-h3,-h4,-h5,-h6,hr[size|noshade],-font[face"
			+ "|size|color],dd,dl,dt,cite,abbr,acronym,del[datetime|cite],ins[datetime|cite],"
			+ "object[classid|width|height|codebase|*],param[name|value|_value],embed[type|width"
			+ "|height|src|*],map[name],area[shape|coords|href|alt|target],bdo,"
			+ "button,col[align|char|charoff|span|valign|width],colgroup[align|char|charoff|span|"
			+ "valign|width],dfn,fieldset,form[action|accept|accept-charset|enctype|method],"
			+ "input[accept|alt|checked|disabled|maxlength|name|readonly|size|src|type|value],"
			+ "kbd,label[for],legend,noscript,optgroup[label|disabled],option[disabled|label|selected|value],"
			+ "q[cite],samp,select[disabled|multiple|name|size],small,"
			+ "textarea[cols|rows|disabled|name|readonly],tt,var,big,"
			+ "iframe[height|src|style|title|width|scrolling<auto?no?yes|frameborder]"
	}
};

K12.tinyMCEConfigs = {
	"full" : Object.extend({
		width : "100%",
		plugins : "k12link,k12image,k12media,k12contextmenu,k12table,safari,spellchecker,pagebreak,style,layer,inlinepopups,paste,noneditable,xhtmlxtras,template",
		theme_advanced_buttons1 : "newdocument,|,cut,copy,paste,pastetext,pasteword,|,undo,redo,|,selectall,removeformat,|,link,unlink,anchor,|,table,hr,charmap,|,emotions,image,media,|,justifyleft,justifycenter,justifyright,justifyfull,|,blockquote",//,|,insertlayer,moveforward,movebackward,absolute",
		theme_advanced_buttons2 : "formatselect,|,fontselect,fontsizeselect,forecolor,backcolor,|,bold,italic,underline,strikethrough,|,sub,sup,|,bullist,numlist,|,outdent,indent",
		theme_advanced_buttons3 : "",
		theme_advanced_toolbar_align : "left",
		
		theme_advanced_statusbar_location : "bottom",
		theme_advanced_resizing : true,
//		theme_advanced_styles : "Especial=special",
		theme_advanced_blockformats : "p,div,h1,h2,h3,h4,h5,h6,pre,blockquote,address",
		
//		invalid_elements : "script,link,style",
		body_id : "fckeditor"
	}, K12.tinyMCEConfigs.base),
	
	"normal": Object.extend({
	}, K12.tinyMCEConfigs.base),
	
	"mini": Object.extend({
		plugins : "k12link,inlinepopups,paste",
		theme_advanced_toolbar_align : "center",
		theme_advanced_buttons1 : "undo,redo,separator,bold,italic,underline,strikethrough,separator,justifyleft,justifycenter,justifyright,justifyfull,separator,link,unlink,separator,bullist,numlist,outdent,indent,separator,removeformat",  
		theme_advanced_buttons2 : "",  
		theme_advanced_buttons3 : ""
	}, K12.tinyMCEConfigs.base),
	
	"messages": Object.extend({
		plugins : "k12link,inlinepopups,paste",
		theme_advanced_toolbar_align : "center",
		theme_advanced_buttons1 : "undo,redo,separator,bold,italic,underline,strikethrough,separator,justifyleft,justifycenter,justifyright,justifyfull,separator,link,unlink,separator,bullist,numlist,outdent,indent,separator,removeformat",  
		theme_advanced_buttons2 : "",  
		theme_advanced_buttons3 : ""
	}, K12.tinyMCEConfigs.base)
};

K12.tinyMCEConfigs["almostfull"] = Object.extend(Object.extend({}, K12.tinyMCEConfigs.full) , {
	theme_advanced_buttons1 : "newdocument,|,cut,copy,paste,pastetext,pasteword,|,undo,redo,|,selectall,removeformat,|,link,unlink,|,table,charmap,|,emotions,image,media,|,justifyleft,justifycenter,justifyright,justifyfull,|,outdent,indent,|,blockquote",//,|,insertlayer,moveforward,movebackward,absolute",
	theme_advanced_buttons2 : "formatselect,|,fontselect,fontsizeselect,forecolor,backcolor,|,bold,italic,underline,strikethrough,|,sub,sup,|,bullist,numlist"
});

K12.tinyMCEConfigs["math"] = Object.extend(Object.extend({}, K12.tinyMCEConfigs.full) , {
	plugins : "k12link,k12image,k12media,k12contextmenu,k12table,safari,spellchecker,pagebreak,style,layer,inlinepopups,paste,noneditable,xhtmlxtras,template,asciisvg,asciimath",
	theme_advanced_buttons1 : "newdocument,|,cut,copy,paste,pastetext,pasteword,|,undo,redo,|,selectall,removeformat,|,link,unlink,|,table,hr,|,emotions,image,media,|,justifyleft,justifycenter,justifyright,justifyfull,|,asciimath,asciimathcharmap",//,asciisvg",
	theme_advanced_buttons2 : "formatselect,|,fontselect,fontsizeselect,forecolor,backcolor,|,bold,italic,underline,strikethrough,|,bullist,numlist,|,outdent,indent,|,blockquote"
});
