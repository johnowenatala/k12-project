package cl.k12.core.model.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.Lob;

@Entity
public class SimpleTextEmbeddedResourceContainer extends EmbeddedResourceContainer implements Cloneable {

	@Lob
	@Basic(optional=false)
	private String text;

	public SimpleTextEmbeddedResourceContainer() {
		// FIXME: esto es por bug http://opensource.atlassian.com/projects/hibernate/browse/HHH-5704?page=com.atlassian.streams.streams-jira-plugin%3Aactivity-stream-issue-tab
		// así que ojalá algún día se pueda volver a poner sin un espacio...
		text = " ";
	}
	
	public String getText() {
		return text;
	}
	
	public void setText(String text) {
		if (text == null || text.isEmpty()) {
			text = " ";
		} else {
			this.text = text;
		}
	}	
	
}
