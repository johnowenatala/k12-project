/**
 * $Id: ImageSize.java 2462 2010-11-03 21:52:21Z john $
 */
package cl.k12.core.model;

/**
 * @author john
 *
 */
public enum ImageSize {
	THUMB(150,150),
	STD(5960,596),
	FULL(-1,-1);
	
	private static final ImageSize defaultValue = STD; 
	
	public static ImageSize getDefaultValue() {
		return defaultValue;
	}
	
	public static ImageSize toValue(String name) {
		if (name == null || name.isEmpty() || name.equalsIgnoreCase(defaultValue.name())) {
			return defaultValue;
		}
		try {
			return valueOf(name.toUpperCase());
		} catch (Exception e) {
			return defaultValue;
		}
	}
	
	private int height;
	private int width;

	private ImageSize(int height, int width) {
		this.height = height;
		this.width = width;
	}

	/**
	 * @return the height
	 */
	public int getHeight() {
		return height;
	}
	/**
	 * @return the width
	 */
	public int getWidth() {
		return width;
	}
	
	
}
