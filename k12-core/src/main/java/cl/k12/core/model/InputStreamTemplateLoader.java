package cl.k12.core.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

import freemarker.cache.TemplateLoader;

public class InputStreamTemplateLoader implements TemplateLoader {

	private InputStream is;
	
	public InputStreamTemplateLoader() {
	}
	
	public InputStreamTemplateLoader(InputStream is) {
		this.is= is;
	}

	public void closeTemplateSource(Object is) throws IOException {
		this.is.close();
	}

	public Object findTemplateSource(String path) throws IOException {
		return is;
	}

	public long getLastModified(Object is) {
		return -1;
	}

	public Reader getReader(Object is, String arg1) throws IOException {
		return new InputStreamReader(this.is);
	}
	
}
