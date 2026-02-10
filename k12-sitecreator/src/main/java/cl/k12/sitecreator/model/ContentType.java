/**
 * 
 */
package cl.k12.sitecreator.model;

public enum ContentType {
	PDF("application/pdf"),
	RAR("application/rar"),
	GIF("image/gif"),
	JPG("image/jpeg"),
	JPEG("image/jpeg"),
	PNG("image/png"),
	DOC("application/msword"),
	;
	
	private String contentType;
	private ContentType(String contentType) {
		this.contentType = contentType;
	}
	public String getContentType() {
		return contentType;
	}
	public static ContentType valueOfIgnoreCase(String name) {
		return valueOf(name.toUpperCase());
	}
}