package cl.k12.core.services.internal;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URL;
import java.util.Date;

public interface ConcreteGenerator {

	public void setPath(String path);
	
	public void setUrl(URL url);
	
	public InputStream openStream() throws IOException ;
	
	public String onFailureClientURL(Exception exception) throws RuntimeException;
	
	public boolean isWriteToOutputStreamDirectly();
	
	public void writeToOutputStream(OutputStream outputStream);
	
	public Date getLastModified();
	
	public boolean checkExists();
	
	static final ConcreteGenerator nullGenerator = new ConcreteGenerator() {

		public String onFailureClientURL(Exception exception) throws RuntimeException {
			throw new RuntimeException(exception);
		}

		public InputStream openStream() throws IOException {
			throw new IOException();
		}

		public void setPath(String path) {
		}
		
		public void setUrl(URL url) {
		}

		public boolean isWriteToOutputStreamDirectly() {
			return false;
		}

		public void writeToOutputStream(OutputStream outputStream) {
		}

		@Override
		public Date getLastModified() {
			return new Date();
		}

		@Override
		public boolean checkExists() {
			return false;
		}
	};
}
