/**
 * $Id: Unit.java 2736 2011-01-20 13:42:02Z john $
 */
package cl.k12.quiz.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;

import org.apache.tapestry5.beaneditor.Validate;

import cl.k12.core.model.entities.Grade;
import cl.k12.core.model.entities.Subject;

/**
 * @author john
 * 
 */
@Entity
public class Unit {

	@Id
	@GeneratedValue
	private int id;

	@Validate("required,maxLength=100")
	@Basic(optional = false)
	private String name;

	@ManyToOne(optional = false)
	private Grade grade;

	@ManyToOne(optional = false)
	private Subject subject;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "unit")
	@OrderBy("description")
	private List<Content> contents = new ArrayList<Content>();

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
	 * @param name
	 *            the name to set
	 */
	public void setName(String name) {
		this.name = name;
	}

	/**
	 * @return the grade
	 */
	public Grade getGrade() {
		return grade;
	}

	/**
	 * @param grade
	 *            the grade to set
	 */
	public void setGrade(Grade grade) {
		this.grade = grade;
	}

	/**
	 * @return the subject
	 */
	public Subject getSubject() {
		return subject;
	}

	/**
	 * @param subject
	 *            the subject to set
	 */
	public void setSubject(Subject subject) {
		this.subject = subject;
	}

	/**
	 * @return the contents
	 */
	public List<Content> getContents() {
		return contents;
	}
	
	/* (non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		return this == obj || (
				obj != null && obj instanceof Unit && ((Unit)obj).getId() == getId()
			);
	}
}
