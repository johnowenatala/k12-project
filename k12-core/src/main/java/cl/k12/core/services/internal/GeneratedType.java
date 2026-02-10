/**
 * 
 */
package cl.k12.core.services.internal;

public enum GeneratedType {
	CSS("text/css") {
		@Override
		boolean match(String path) {
			return path.toLowerCase().endsWith(".css");
		}
	},
	IMAGE("image/*") {
		@Override
		boolean match(String path) {
			String[] extensions = {".jpg",".gif",".jpeg",".png",".bmp"};
			for(String extension : extensions) {
				if(path.toLowerCase().endsWith(extension)) {
					return true;
				}
			}
			return false;
		}
	},
	JAVASCRIPT("text/javascript"){
		@Override
		boolean match(String path) {
			if (path != null && path.endsWith(".js")) {				
				if (path.startsWith("classpath/")) {				 
					if	(getClass().getResourceAsStream(path.substring("classpath".length())) != null) {
						return true;
					}
				} else {
					//Y si es un JS no del classpath?
				}
			}
			return false;
		}
	};
	
	private String contentType;
	
	private GeneratedType(String contentType) {
		this.contentType = contentType;
	}
	public String getContentType() {
		return contentType;
	}
	abstract boolean match(String path);
}