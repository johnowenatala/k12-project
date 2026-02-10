/**
 * $Id: Slider.java 2872 2011-03-30 22:28:15Z john $
 */
package cl.k12.core.components;

import java.util.Collection;
import java.util.Map.Entry;
import java.util.Set;
import java.util.SortedMap;
import java.util.TreeMap;

import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.json.JSONArray;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.services.FormSupport;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * @author john
 * Temporalmente sólo funciona 100% si se carga de manera tardía o por
 * ajax
 */

@Import(library= {"${tapestry.scriptaculous}/slider.js"})
public class Slider {

	@Parameter(allowNull=false,required=true)
	@Property
	private Integer value;
	
	@Parameter(allowNull=false,required=true)
	private Collection<Integer> values;
	
	@Parameter(allowNull=false)
	private String clientId;
	
	@Parameter
	private ValueEncoder<Integer> encoder;
	
	private SortedMap<Integer,String> valueMap;

	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@SuppressWarnings("unused")
	@Environmental
	private FormSupport formSupport;
	
	public String getSliderId() {
		return clientId;
	}
	
	@Property
	private Entry<Integer, String> currentValue;
	
	public Set<Entry<Integer, String>> getValues() {
		return getValueMap().entrySet();
	}
	
	public boolean isCurrentValueSelected() {
		return value.equals(currentValue.getKey());
	}
	
	protected SortedMap<Integer,String> getValueMap() {
		if (valueMap == null) {
			initValueMap();
		}
		return valueMap;
	}
	
	void setupRender() {
		if (clientId == null) {
			clientId = javaScriptSupport.allocateClientId("slider");
		}
	}
	
	private void initValueMap() {
		valueMap = new TreeMap<Integer, String>();
		if (encoder != null) {
			for (Integer value : values) {
				valueMap.put(value, encoder.toClient(value));
			}
		} else {
			for (Integer value : values) {
				valueMap.put(value, value.toString());
			}
		}
	}
	
	void afterRender() {
		JSONObject spec = new JSONObject();
		spec.put("sliderId", getSliderId());
		JSONArray values = new JSONArray();
		for (Integer value : getValueMap().keySet()) {
			values.put(value);
		}
		spec.put("values", values);
		javaScriptSupport.addInitializerCall("slider", spec);
	}
}
