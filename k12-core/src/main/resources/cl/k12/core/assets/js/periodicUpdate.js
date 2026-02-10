Tapestry.PeriodicUpdater = Class.create({
    initialize: function(element, url, period) {
//        this.options = options;
 
        this.period = (period || 2);
 
        this.element = element;
        this.url = url;
 
        this.start();
    },
 
    start: function() {
        this.onUpdate = this.updateComplete.bind(this);
        this.timer = this.onTimerEvent.bind(this).delay(this.period);
    },
 
    stop: function() {
        this.onUpdate = undefined;
        clearTimeout(this.timer);
    },
 
    updateComplete: function() {
        this.timer = this.onTimerEvent.bind(this).delay(this.period);
    },
 
    onTimerEvent: function() {
        var zoneObject = Tapestry.findZoneManagerForZone(this.element);
 
        if (!zoneObject) return;
 
        zoneObject.updateFromURL(this.url);
 
        (this.onUpdate || Prototype.emptyFunction).apply(this, arguments);
    }
});
 
Tapestry.Initializer.periodicupdater = function(specs) {
    $T(elementId).periodicUpdater = new Tapestry.PeriodicUpdater(specs.zoneId, specs.url, specs.period);
};