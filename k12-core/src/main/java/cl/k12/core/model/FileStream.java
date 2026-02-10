package cl.k12.core.model;

import java.io.IOException;
import java.io.InputStream;

import org.apache.tapestry5.StreamResponse;
import org.apache.tapestry5.services.Response;

import cl.k12.core.exceptions.FileNotFoundException;

public class FileStream implements StreamResponse {

	private RealFile file;
	private boolean download;
	
	public FileStream(RealFile file) throws FileNotFoundException {
		this(file,true);
	}
	
	public FileStream(RealFile file, boolean download) throws FileNotFoundException {
		//por si el archivo no existe, hagamos que falle de manera temprana
		file.getFile();
		this.file = file;
		this.download = download;
	}
	
	public String getContentType() {
		return file.getContentType();
	}

	public InputStream getStream() throws IOException {
		try {
			return file.getContent();
		} catch (FileNotFoundException e) {
			throw new IOException(e);
		}
	}

	public void prepareResponse(Response response) {
		String filename = file.getName();
		filename = filename.replaceAll("\"", "");
		if(download) {
			response.setHeader("Content-Disposition", "attachment; filename=\"" + filename+"\"");
		} else {
			response.setHeader("Content-Disposition", "inline; filename=\"" + filename+"\"");
		}
		try {
			response.setContentLength((int) file.getSize());
		} catch (FileNotFoundException e) {
		}
	}

}
