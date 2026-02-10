/**
 * 
 */
package cl.k12.sitecreator.model;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import org.apache.tapestry5.upload.services.UploadedFile;


public final class LocalAssetUploadedFile implements UploadedFile {

	private org.apache.tapestry5.ioc.Resource resource;
	private long bytesCount;
	private String contentType;
	
	/**
	 * OJO: puede lanzar runtime exception si falla 
	 */
	public LocalAssetUploadedFile(org.apache.tapestry5.ioc.Resource resource) {
		this.resource = resource;
		InputStream is = null;
		try {
			is = resource.openStream();
			bytesCount = 0;
			while (is.read() > -1) {
				bytesCount++;
			}
			is.close();
		} catch (IOException e) {
			if (is != null) {
				try {
					is.close();
				} catch (IOException badLuck) {
				}
			}
			throw new RuntimeException(e.getLocalizedMessage(),e);
		}
		String extension = resource.getPath();
		extension = extension.substring(extension.lastIndexOf(".")+1);
		ContentType ct =  ContentType.valueOfIgnoreCase(extension);
		contentType = ct.getContentType();
	}
	
	@Override
	public String getContentType() {
		return contentType;
	}

	@Override
	public String getFileName() {
		return resource.getFile();
	}


	@Override
	public long getSize() {
		return bytesCount;
	}
	
	/**
	 * OJO: puede lanzar runtime exception si falla 
	 */
	@Override
	public InputStream getStream() {
		try {
			return resource.openStream();
		} catch (IOException e) {
			throw new RuntimeException(e.getLocalizedMessage(),e);
		}
	}
	
	@Override
	public String getFilePath() {
		return resource.getPath();
	}

	@Override
	public boolean isInMemory() {
		return false;
	}

	@Override
	public void write(File file) {
	}
	
}