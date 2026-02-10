package cl.k12.docrequest.components;

import java.text.Format;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.util.FormatUtils;
import cl.k12.docrequest.components.base.AbstractDocRequestMessages;
import cl.k12.docrequest.model.entities.DocRequest;

public class DocRequestDetails extends AbstractDocRequestMessages {

	@Property
	@Parameter(required = true, allowNull = false, principal = true)
	private DocRequest docRequest;

	@SuppressWarnings("unused")
	@Property
	@Parameter(allowNull = false, defaultPrefix = BindingConstants.LITERAL)
	private String zone;

	@SuppressWarnings("unused")
	@Property
	@Parameter(allowNull = false, defaultPrefix = BindingConstants.LITERAL)
	private String clientId;

	@Inject
	private Messages messages;

	public Format getDateFormat() {
		return FormatUtils.getDateTimeFormat();
	}

	public String getDocTypeName() {
		return docRequest.getDocRequestType().getName();
	}

	public String getRequestState() {
		return messages.get(docRequest.getRequestState().name());
	}

	public boolean isResoluted() {
		switch (docRequest.getRequestState()) {
		case RESOLVED:
		case REJECTED:
		case PROCESSING:
			return true;
		default:
			return false;
		}
	}
}
