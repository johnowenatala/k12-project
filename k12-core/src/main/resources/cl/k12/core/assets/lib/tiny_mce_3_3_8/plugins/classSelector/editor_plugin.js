tinymce.create('tinymce.plugins.ClassSelector', {
    createControl: function(n, cm) {
		console.log("ja!2");
        switch (n) {
            case 'classSelector':
            var cSel = cm.createListBox('classSelector', {
                title : 'Estilos',
                onselect: function(v) {
                    if(cSel.selectedValue===v) {
                        tinymce.EditorManager.activeEditor.execCommand('mceSetStyleInfo', 0, {command:'removeformat'});
                        cSel.select();
                        return false;
                    }
                    else tinymce.EditorManager.activeEditor.execCommand('mceSetCSSClass', 0, v);
                }
            });

            // Add your class values to the selectbox: title (listbox entry), value (classname to set), additional options for entry (here: the class)
            cSel.add('Red and bold', 'user-field', {'class' : 'user-field'});
            cSel.add('Blue and bold', 'style2', {'class' : 'style2'});
            cSel.add('Green and bold', 'style3', {'class' : 'style3'});
            return cSel;
        }
        return null;
    }
});
console.log("ko");
tinymce.PluginManager.add('classSelector', tinymce.plugins.ClassSelector);
console.log("ko2");