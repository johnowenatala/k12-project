package cl.k12.core.mixins;

import java.util.List;

import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.corelib.mixins.Autocomplete;
import org.apache.tapestry5.json.JSONObject;

public class UserAutocomplete extends Autocomplete {

	@Override
	protected void configure(JSONObject config) {
		super.configure(config);
	}
	
	@SuppressWarnings("unchecked")
	@Override
	protected void generateResponseMarkup(MarkupWriter writer, List matches) {
		writer.element("ul","class","searchResultWindow");

        for (Object o : matches)
        {
            writer.element("li","class","searchResult");
            writer.writeRaw(o.toString());
            writer.end();
        }

        writer.end(); // ul
	}
	
}
