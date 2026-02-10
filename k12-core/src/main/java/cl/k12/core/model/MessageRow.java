/**
 * 
 */
package cl.k12.core.model;

import cl.k12.core.model.entities.Message;

public class MessageRow {
	private Message message;
	private boolean checked;

	public MessageRow(Message message, boolean checked) {
		this.message = message;
		this.checked = checked;
	}

	public boolean isChecked() {
		return this.checked;
	}

	public void setChecked(boolean checked) {
		this.checked = checked;
	}

	public Message getMessage() {
		return this.message;
	}

	public void setMessage(Message message) {
		this.message = message;
	}
}