package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;
import javax.persistence.PrimaryKeyJoinColumn;

import org.apache.tapestry5.beaneditor.Validate;

import cl.k12.core.model.SupporterType;

@Entity
@PrimaryKeyJoinColumn(name="id")
public class Supporter extends Site {

	@Enumerated(EnumType.STRING)
	@Basic(optional=false)
	@Validate("required")
	private SupporterType type;
	
	@Column(length=13)
	@Validate("rut")
	private String rut;
	
	@OneToMany(fetch=FetchType.LAZY,mappedBy="supporter")
	@OrderBy
	private List<School> schools;

	public Supporter() {
		super();
	}
	
	public Supporter(String name, String[] hostnames, SupporterType type) {
		super(name,hostnames);
		schools = new ArrayList<School>();
		this.type = type;
	}
	
	public SupporterType getType() {
		return type;
	}

	public void setType(SupporterType type) {
		this.type = type;
	}

	public String getRut() {
		return rut;
	}

	public void setRut(String rut) {
		this.rut = rut;
	}

	public List<School> getSchools() {
		return schools;
	}
	
}
