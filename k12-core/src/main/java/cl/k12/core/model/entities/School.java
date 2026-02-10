package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.Collection;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ManyToOne;
import javax.persistence.PrimaryKeyJoinColumn;

import cl.k12.core.model.EducationType;

@Entity
@PrimaryKeyJoinColumn(name="id")
public class School extends Site {

	@ManyToOne(fetch=FetchType.LAZY,optional=true)
	private Supporter supporter;
	
	@ElementCollection
	@CollectionTable(name = "SchoolEducationTypes")
	@Column(name = "element")
	private Collection<EducationType> educationTypes;

	public School() {
		super();
	}
	
	public School(String name, String[] hostnames) {
		super(name,hostnames);
		educationTypes = new ArrayList<EducationType>();
	}
	
	public Supporter getSupporter() {
		return supporter;
	}

	public void setSupporter(Supporter supporter) {
		this.supporter = supporter;
	}

	public Collection<EducationType> getEducationTypes() {
		return educationTypes;
	}

	
}
