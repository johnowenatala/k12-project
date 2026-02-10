package cl.k12.core.model.entities;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Lob;

@Entity
public class SkinCSS {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Basic(optional=false)
	@Lob
	private String css;

	public int getId() {
		return id;
	}

	public String getCss() {
		return css;
	}
}
