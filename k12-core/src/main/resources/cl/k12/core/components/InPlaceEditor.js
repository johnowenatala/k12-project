var InPlaceEditors = {
	EDIT_ICON_APPEND: "_edit",
	container: new Hash(),
	currentValues: new Hash(),
	hideEditTimers: new Hash(),
	add: function(id, currentValue,inPlaceEditor) {
		// detenemos los eventos que pueden ocasionar molestos comportamientos en contenedores
		$j(inPlaceEditor.element.parentNode).bind("mouseup mousedown click dblclick", function(e) {
			if (e.target.nodeName == "INPUT" || e.target.nodeName == "IMG" || e.target.nodeName == "A") {
				e.stopPropagation();
				return true;
			}
		});
		
		InPlaceEditors.container.set(id,inPlaceEditor);
		InPlaceEditors.currentValues.set(id,currentValue);
		var editIcon = $(inPlaceEditor.element.id + InPlaceEditors.EDIT_ICON_APPEND);
		Event.observe(inPlaceEditor.element,'blur',inPlaceEditor.handleFormCancellation.bind(inPlaceEditor));
		Event.observe(inPlaceEditor.element,'mouseover',function(){
			InPlaceEditors.showEdit(inPlaceEditor.element,editIcon);
		});
		Event.observe(editIcon,'mouseover',function(){
			InPlaceEditors.showEdit(inPlaceEditor.element,editIcon);
		});
		Event.observe(inPlaceEditor.element,'mouseout',function(){
			InPlaceEditors.hideEdit(inPlaceEditor.element,editIcon);
		});
		Event.observe(editIcon,'mouseout',function(){
			InPlaceEditors.hideEdit(inPlaceEditor.element,editIcon);
		});
	},
	showEdit: function(inplaceElement,element) {
		if(InPlaceEditors.hideEditTimers.get(element.id)) {
			window.clearTimeout(InPlaceEditors.hideEditTimers.get(element.id));
		}
		if (!element.visible() && !inplaceElement._saving) {
			element.style.left = (inplaceElement.getWidth()+2) + "px";
			new Effect.Appear(element, {
				duration: .2
			});
			
		}
	},
	hideEdit: function(inplaceElement,element) {
		var timeout = window.setTimeout(function() {
			if(element && element.visible()) {
				new Effect.Fade(element,{duration:.2});
			}
		},300);
		InPlaceEditors.hideEditTimers.set(element.id,timeout);
	},
	dispose: function(id) {
		InPlaceEditors.container.get(id).dispose();
	},
	enterEditMode: function(id) {
		InPlaceEditors.container.get(id).enterEditMode();
	},
	updateCurrentValue: function(id, currentValue) {
		InPlaceEditors.currentValues.set(id, currentValue);
	},
	getCurrentValue: function(id) {
		return InPlaceEditors.currentValues.get(id);
	},
	handleResponse: function(transport, element,elementId) {
		if(!transport) return;
		if(transport.responseJSON.success) {
			element.update(transport.responseJSON.valueText);
			InPlaceEditors.updateCurrentValue(elementId,element.innerHTML);
		} else {
			element.innerHTML = InPlaceEditors.getCurrentValue(elementId);
			InPlaceEditors.enterEditMode(elementId);
//										"errorPopup = new Tapestry.ErrorPopup(InPlaceEditors.container.get(resourceId)._controls.editor);" +
//										"errorPopup.showMessage('transport.responseJSON.message');" +
		}
	}
}

/**
 * Overrides a lo que viene en controls.js para cambiar algunos comportamientos
 */

Ajax.InPlaceEditor.prototype.handleFormCancellation = function(e) {
    this.wrapUp();
    if (e) Event.stop(e);
    //aqui faltaba retornar false para que no intente seguir el link #
	$(this.element.id + InPlaceEditors.EDIT_ICON_APPEND).hide();
    return false;
  };
Ajax.InPlaceEditor.prototype.leaveEditMode = function() {
	this.element.removeClassName(this.options.savingClassName);
	this.removeForm();
	this.leaveHover();
	this.element.style.backgroundColor = this._originalBackground;
	this.element.show();
	if (this.options.externalControl)
	this.options.externalControl.show();
	this._saving = false;
	this._editing = false;
	this._oldInnerHTML = null;
	this.triggerCallback('onLeaveEditMode');
	//faltaba esto
	$(this.element.id + InPlaceEditors.EDIT_ICON_APPEND).hide();
}
  
Ajax.InPlaceEditor.prototype.handleFormSubmission = function(e) {
    var form = this._form;
    var value = $F(this._controls.editor);
    this.prepareSubmission();
    var params = this.options.callback(form, value) || '';
    if (Object.isString(params))
      params = params.toQueryParams();
    params.editorId = this.element.id;
    if (this.options.htmlResponse) {
      var options = Object.extend({ evalScripts: true }, this.options.ajaxOptions);
      Object.extend(options, {
        parameters: params,
        onComplete: this._boundWrapperHandler,
        onFailure: this._boundFailureHandler
      });
      new Ajax.Updater({ success: this.element }, this.url, options);
    } else {
      var options = Object.extend({ method: 'get' }, this.options.ajaxOptions);
      Object.extend(options, {
        parameters: params,
        onComplete: this._boundWrapperHandler,
        onFailure: this._boundFailureHandler
      });
      new Ajax.Request(this.url, options);
    }
    if (e) Event.stop(e);
    //aqui faltaba retornar false para que no intente seguir el link #
	$(this.element.id + InPlaceEditors.EDIT_ICON_APPEND).hide();
    return false;
  };