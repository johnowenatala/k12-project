/**
 * 
 */
package cl.k12.core.services.impl;

import java.util.Properties;

/**
 * @author raul
 *
 */
public final class Messages {

	private final Properties props;

	public Messages(Properties props) {
		this.props = props;
	}

	public String get(String key) {
		return props.getProperty(key, '!' + key + '!');
	}
	
	public String format(String key, Object... parameters) {
		String format = props.getProperty(key);
		if (format == null) {
			return '!' + key + '!';
		} else {
			return String.format(format, parameters);
		}
	}
}
