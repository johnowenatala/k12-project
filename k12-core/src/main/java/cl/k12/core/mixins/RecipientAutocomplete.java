package cl.k12.core.mixins;

import java.util.List;

import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.corelib.mixins.Autocomplete;
import org.apache.tapestry5.json.JSONObject;

public class RecipientAutocomplete extends Autocomplete {

	@Override
	protected void configure(JSONObject config) {
		super.configure(config);
	}

	@SuppressWarnings("unchecked")
	@Override
	protected void generateResponseMarkup(MarkupWriter writer, List matches) {
		writer.element("ul", "class", "recipientsSearchResults");

		for (Object o : matches) {
			writer.element("li");
			writer.writeRaw(o.toString());
			writer.end();
		}

		writer.end(); // ul
	}
}
