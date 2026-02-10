package cl.k12.core.services.internal;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Date;

import org.apache.tapestry5.ioc.ObjectLocator;
import org.apache.tapestry5.ioc.Resource;
import org.apache.tapestry5.ioc.internal.util.AbstractResource;

public class GeneratedResource extends AbstractResource {

	private URL url = null;

	private GeneratedType type = null;
	
	private ObjectLocator locator;
	
	private ConcreteGenerator generator;

	public GeneratedResource(String path) {
		super(path);
	}
	
	public GeneratedResource(String path,ObjectLocator locator) {
		super(path);
		this.locator = locator;
		setType();
	}

	@Override
	protected Resource newResource(String path) {
		return new GeneratedResource(path,locator);
	}

	@Override
	public boolean exists() {
		if(type == null) return false;
		return generator().checkExists();
//		return type != null;
	}
	
	public URL toURL() {
		if (url == null) {
			url = generateURLnotNull();
		}
		return url;
	}
	
	private URL generateURLnotNull() {
		URL url = null;
		try {
			url = new URL("http://k12.cl");
		} catch (MalformedURLException e) {
			e.printStackTrace();
		}
		return url;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == null)
			return false;

		if (obj == this)
			return true;

		if (obj.getClass() != getClass())
			return false;

		GeneratedResource other = (GeneratedResource) obj;

		return other.getPath().equals(getPath());
	}

	@Override
	public int hashCode() {
		return 227 ^ getPath().hashCode();
	}

	@Override
	public String toString() {
		return "generated:" + getPath();
	}

	private ConcreteGenerator generator() {
		if (generator == null && type != null) {
			try {
				generator = locator.getService(type.name(), ConcreteGenerator.class);
				generator.setPath(getPath());
				generator.setUrl(toURL());
			} catch (RuntimeException e) {
				generator = ConcreteGenerator.nullGenerator;
			}
		}
		return generator;
	}
	
	@Override
	public InputStream openStream() throws IOException {
		return generator().openStream();
	}
	
	public boolean isWriteToOutputStreamDirectly() {
		return generator().isWriteToOutputStreamDirectly();
	}
	
	public void writeToOutputStream(OutputStream outputStream) {
		if(isWriteToOutputStreamDirectly()) {
			generator().writeToOutputStream(outputStream);
		}
	}
	
	public String onFailureClientURL(Exception exception) {
		return generator().onFailureClientURL(exception);
	}
	
	private void setType() {
		for (GeneratedType candidateType : GeneratedType.values()) {
			if (candidateType.match(getPath())) {
				type = candidateType;
				break;
			}
		}
	}
	
	public String getContentType() {
		if (type != null) {
			return type.getContentType();
		}
		return "text/plain";
	}
	
	public Date getLastModified() {
		Date date = generator().getLastModified();
		if(date == null) {
			return new Date();
		} else {
			return date;
		}
	}
	
	

}
