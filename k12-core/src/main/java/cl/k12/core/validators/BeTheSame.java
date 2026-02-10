package cl.k12.core.validators;

import org.apache.tapestry5.Field;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.ValidationException;
import org.apache.tapestry5.ioc.MessageFormatter;
import org.apache.tapestry5.services.FormSupport;
import org.apache.tapestry5.validator.AbstractValidator;

public class BeTheSame extends AbstractValidator<String, String>
{
    public BeTheSame()
    {
        super(String.class, String.class, "bethesame");
    }

    private String buildMessage(MessageFormatter formatter, Field field, String constraintValue)
    {
        return formatter.format(constraintValue.toString(), field.getLabel());
    }

    public void render(Field field, String constraintValue, MessageFormatter formatter, MarkupWriter writer,
                       FormSupport formSupport)
    {
        formSupport.addValidation(field, "bethesame", buildMessage(formatter, field, constraintValue),
                                  constraintValue);
    }

    public void validate(Field field, String constraintValue, MessageFormatter formatter, String value)
            throws ValidationException
    {
//    	TextField f; f.
//    	if(value.equals(constraintValue.))
//        Matcher matcher = constraintValue.matcher(value);
//
//        if (!matcher.matches()) throw new ValidationException(buildMessage(formatter, field, constraintValue));
    }

}
