package cl.k12.core.validators;

import org.apache.tapestry5.Field;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.ValidationException;
import org.apache.tapestry5.ioc.MessageFormatter;
import org.apache.tapestry5.services.FormSupport;
import org.apache.tapestry5.validator.AbstractValidator;

public final class PhoneNumber extends AbstractValidator<Void, String> {
	
	private static final String PHONE_NUMBER_REGEXP = "^\\(?\\+?(?:[\\(\\)\\s-]*\\d+){6,}$";
	
	public PhoneNumber() {
		super(null, String.class, "phoneNumber");
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.apache.tapestry5.Validator#validate(org.apache.tapestry5.Field,
	 * java.lang.Object, org.apache.tapestry5.ioc.MessageFormatter,
	 * java.lang.Object)
	 */
	@Override
	public void validate(Field field, Void constraintValue, MessageFormatter formatter, String value)
			throws ValidationException {
		if (!value.matches(PHONE_NUMBER_REGEXP))
			throw new ValidationException(formatter.format(field.getLabel()));
	}

	/*
	 * (non-Javadoc)
	 * 
	 * @see org.apache.tapestry5.Validator#render(org.apache.tapestry5.Field,
	 * java.lang.Object, org.apache.tapestry5.ioc.MessageFormatter,
	 * org.apache.tapestry5.MarkupWriter,
	 * org.apache.tapestry5.services.FormSupport)
	 */
	@Override
	public void render(Field field, Void constraintValue, MessageFormatter formatter, MarkupWriter writer,
			FormSupport formSupport) {
		formSupport.addValidation(field, "phoneNumber", formatter.format(field.getLabel()), null);
	}
}
