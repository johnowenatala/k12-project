package cl.k12.formbox.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Lob;
import javax.persistence.OneToMany;
import javax.persistence.OneToOne;

import org.apache.tapestry5.beaneditor.Validate;
import org.hibernate.annotations.Cascade;
import org.hibernate.annotations.CascadeType;

import cl.k12.core.model.entities.Resource;
import cl.k12.file.entities.EmbeddedFile;

@Entity
public class FormBox extends Resource {
	@Validate("maxLength=150")
	private String title;

	@Basic(optional = false)
	@Lob
	@Validate("required")
	private String instructions;

	@OneToOne
	private EmbeddedFile file;

	@OneToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "FormBoxData", joinColumns = @JoinColumn(name = "formbox_id"))
	@Cascade(value = { CascadeType.ALL })
	private List<DeliveryData> deliveries = new ArrayList<DeliveryData>();
	
	@Basic(optional = false)
	private boolean allowAnonymousDeliveries;

	public FormBox() {
		this.title = "";
		this.instructions = "";
		this.allowAnonymousDeliveries = false;
	}

	/***
	 * TODO: Esto no clona el embedded file ni las entregas que ya se han hecho
	 */
	@Override
	public Object clone() throws CloneNotSupportedException {
		FormBox other = (FormBox) super.clone();
		return other;
	}

	public List<DeliveryData> getDeliveries() {
		return deliveries;
	}

	public EmbeddedFile getFile() {
		return file;
	}

	public String getInstructions() {
		return instructions;
	}

	public String getTitle() {
		return title;
	}

	@Override
	public boolean isVersioned() {
		return false;
	}

	public void setDeliveries(List<DeliveryData> deliveries) {
		this.deliveries = deliveries;
	}

	public void setFile(EmbeddedFile file) {
		this.file = file;
	}

	public void setInstructions(String instructions) {
		this.instructions = instructions;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public void setAllowAnonymousDeliveries(boolean allowAnonymousDeliveries) {
		this.allowAnonymousDeliveries = allowAnonymousDeliveries;
	}

	public boolean isAllowAnonymousDeliveries() {
		return allowAnonymousDeliveries;
	}
}
