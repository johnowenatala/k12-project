package cl.k12.core.model;

/**
 * Representa a un archivo ya contenido en el mensaje, por ejemplo cuando se Forwardea un mensaje.
 *
 */
public class ContainedFile {
	private long fileId;
	private String fileName;
	/**
	 * @param fileName the fileName to set
	 */
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	/**
	 * @return the fileName
	 */
	public String getFileName() {
		return fileName;
	}
	/**
	 * @param fileId the fileId to set
	 */
	public void setFileId(long fileId) {
		this.fileId = fileId;
	}
	/**
	 * @return the fileId
	 */
	public long getFileId() {
		return fileId;
	}
}