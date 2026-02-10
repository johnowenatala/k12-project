FCKConfig.ToolbarSets["k12EditorToolbar"] = [
['NewPage','Cut','Copy','Paste','PasteText','PasteWord','Undo','Redo','-','SelectAll','RemoveFormat',
'Link','Unlink','Anchor'
,'-','Table','Rule','SpecialChar','-','Smiley','Image','Flash','YouTube'],
['JustifyLeft','JustifyCenter','JustifyRight','JustifyFull'],
['Style'],
['FontFormat'],
['Bold','Italic','Underline','StrikeThrough','-','Subscript','Superscript'],
['OrderedList','UnorderedList','-','Outdent','Indent','Blockquote']
] ;

FCKConfig.EditorAreaCSS = '${skinCSS!"/css/defaultSkin.css"}';
FCKConfig.BodyId = 'fckeditor' ;
FCKConfig.ImageBrowser = false;
FCKConfig.ImageDlgHideLink = true ;
FCKConfig.ImageDlgHideAdvanced = true ;
FCKConfig.ImageUploadURL = '/EmbeddedResourcePage/${rid}/Create/Editor/Image/1'; //TODO: generar esto a partir de IEmbeddedResourcePage#getCreateURI() 
FCKConfig.ImageUploadAllowedExtensions = ".(jpg|gif|jpeg|png|bmp)\$" ;
FCKConfig.FlashBrowser = false;
FCKConfig.FlashDlgHideAdvanced = true;
FCKConfig.FlashUploadURL = '/EmbeddedResourcePage/${rid}/Create/Editor/Flash/1'; //TODO: generar esto a partir de IEmbeddedResourcePage#getCreateURI()
FCKConfig.ToolbarCanCollapse = false;
FCKConfig.SkinPath = FCKConfig.BasePath + 'skins/office2003/';
FCKConfig.DefaultLinkTarget = '_self';
FCKConfig.DocType = '<!DOCTYPE html PUBLIC "-//W3C//DTD XHTML 1.0 Strict//EN" "http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd">';
FCKConfig.LinkDlgHideAdvanced = true;
FCKConfig.LinkBrowserURL = '/icore/resourcebrowser';
FCKConfig.LinkUpload = false;
FCKConfig.LinkBrowserWindowWidth = '320';
FCKConfig.LinkBrowserWindowHeight = '320';
FCKConfig.PluginsPath = '/assets/cl/k12/icore/js/fckeditor/plugins';
FCKConfig.Plugins.Add( 'googlemaps', 'es,en,de,fr,it,nl,no,zh') ;
FCKConfig.GoogleMaps_Key = 'ABQIAAAAlXu5Pw6DFAUgqM2wQn01gxT2yXp_ZAY8_ufC3CFXhHIE1NvwkxSy5hTGQdsosYD3dz6faZHVrO-02A' ;
FCKConfig.Plugins.Add( 'youtube', 'es,en,ja' ) ;

FCKConfig.CustomStyles = 
{
'Marcador Amarillo' : { Element : 'span', Styles : { 'background-color' : '#F2FE56' } },
'Marcador Verde' : { Element : 'span', Styles : { 'background-color' : '#CEFD00' } },
'Marcador Naranja' : { Element : 'span', Styles : { 'background-color' : '#FF9538' } },
'Pequeño' : { Element : 'span', Styles : { 'font-size' : '0.8em' } },
'Grande' : { Element : 'span', Styles : { 'font-size' : '1.2em' } },
'Borrado' : { Element : 'span', Styles : { 'text-decoration' : 'line-through' } },
'Cita' : { Element : 'span', Styles : { 'font-weight' : 'bold', 'color' : '#666' } },
'Referencia' : { Element : 'span', Styles : { 'font-style' : 'oblique' } }
};

