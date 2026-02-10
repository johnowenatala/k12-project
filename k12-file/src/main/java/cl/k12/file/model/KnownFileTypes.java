/**
 * $Id: KnownFileTypes.java 2130 2010-05-25 23:36:33Z raul $
 */
package cl.k12.file.model;

/**
 * 
 */
public enum KnownFileTypes {
	PDF("PDFFileType", "pdfFile", "pdf"),
	PPT("PowerpointFileType", "presentationFile", "ppt", "pptx"),
	PPS("PowerpointSlideshowFileType", "presentationFile", "pps"),
	UNKNOWN("UnknownFileType", "unknownFile"),
	;
	
	private final String name;
	private final String fileClass;
	private final String[] extensions;
	
	/**
	 * 
	 * @param name Tipo del archivo en formato "casi" humano, para ser reemplazado por el contenido de una property
	 * @param fileClass Clase del archivo, orientado a estilar el elemento (notar que varios valores pueden ser de la misma clase)
	 * @param extensions arreglo de las extensiones asociadas a un tipo de archivo
	 */
	private KnownFileTypes(String filetype, String fileClass, String... extensions) {
		this.name = filetype;
		this.fileClass = fileClass;
		this.extensions = extensions;
	}
	
	public static KnownFileTypes recognize(String fileName) {
		if(fileName == null || fileName.length() < 2) {
			return UNKNOWN;
		}
		int extensionPosition = fileName.lastIndexOf(".")+1;
		if(extensionPosition >= 0 && extensionPosition < fileName.length()) {
			String fileExtension = fileName.substring(extensionPosition);
			for (KnownFileTypes knownFileType : KnownFileTypes.values()) {
				for (String extension : knownFileType.extensions) {
					if(fileExtension.equals(extension)) {
						return knownFileType;
					}
				}
			}
		}
		return UNKNOWN;
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * @return the fileClass
	 */
	public String getFileClass() {
		return fileClass;
	}

	/**
	 * @return the extensions
	 */
	public String[] getExtensions() {
		return extensions;
	}
}
