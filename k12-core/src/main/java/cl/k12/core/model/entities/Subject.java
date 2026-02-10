/**
 * $Id: Subject.java 2523 2010-11-29 13:36:09Z raul $
 */
package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToMany;

/**
 * @author john
 * Asignatura, materia, tales como matemáticas, lenguaje, comprensión del medio social y natural, etc.
 */
@Entity
public class Subject {

	@Id
	@GeneratedValue
	private int id;
	
	@Basic(optional=false)
	private String name;
	
	@ManyToMany(mappedBy="subjects")
	private List<Grade> grades = new ArrayList<Grade>();
	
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
	 * @return the grades
	 */
	public List<Grade> getGrades() {
		return grades;
	}
	
	@Override
	public String toString() {
		return name;
	}
}
