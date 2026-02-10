/**
 * $Id: Grade.java 2523 2010-11-29 13:36:09Z raul $
 */
package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToMany;

/**
 * @author john
 * Curso, nivel, como 1o basico, 3o basico, etc.
 */
@Entity
public class Grade {
	
	@Id
	@GeneratedValue
	private int id;
	
	@Basic(optional=false)
	private String name;
	
	@ManyToMany(cascade=CascadeType.ALL)
	private List<Subject> subjects = new ArrayList<Subject>();

	/**
	 * @return the id
	 */
	public int getId() {
		return id;
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}
	/**
	 * @param name the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * @return the subjects
	 */
	public List<Subject> getSubjects() {
		return subjects;
	}
	
	@Override
	public String toString() {
		return name;
	}
	
}
