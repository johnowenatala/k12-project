package cl.k12.sitecreator.services;

import org.apache.tapestry5.ContentType;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.dom.MarkupModel;
import org.apache.tapestry5.internal.services.MarkupWriterImpl;
import org.apache.tapestry5.services.MarkupWriterFactory;

public class XhtmlMarkupWriterFactoryImpl implements MarkupWriterFactory {

	private final MarkupModel xmlModel = new ImprovedXhtmlMarkupModel();
	
    public MarkupWriter newMarkupWriter(ContentType contentType) {
        return new MarkupWriterImpl(xmlModel, contentType.getParameter("charset"));
    }

	public MarkupWriter newMarkupWriter(String pageName) {
		return newMarkupWriter(new ContentType("text/html"));
	}

	@Override
	public MarkupWriter newPartialMarkupWriter(ContentType contentType) {
		return newMarkupWriter(new ContentType("text/html"));
	}

}
