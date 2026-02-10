package cl.k12.core.validators;

import org.apache.tapestry5.Field;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.ValidationException;
import org.apache.tapestry5.ioc.MessageFormatter;
import org.apache.tapestry5.services.FormSupport;
import org.apache.tapestry5.validator.AbstractValidator;

import cl.k12.core.util.FormatUtils;
import cl.k12.core.util.RutFormat;

public final class Rut extends AbstractValidator<Void, String>{
	
	private RutFormat rutFormat;
	
	public Rut() {
		super(null, String.class, "rut");
		rutFormat = FormatUtils.getRutFormat();
	}

	public void validate(Field field, Void constraintValue, MessageFormatter formatter, String value)
			throws ValidationException {
		
		if (!rutFormat.isValid(value))
			throw new ValidationException(buildMessage(formatter, field));
	}

	private String buildMessage(MessageFormatter formatter, Field field) {
		return formatter.format(field.getLabel());
	}

	public void render(Field field, Void constraintValue, MessageFormatter formatter, MarkupWriter writer,
			FormSupport formSupport) {
		formSupport.addValidation(field, "rut", buildMessage(formatter, field), null);
	}
}
