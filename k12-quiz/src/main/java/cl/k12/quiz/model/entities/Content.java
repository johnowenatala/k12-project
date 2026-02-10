/**
 * $Id: Content.java 2906 2011-04-06 18:27:39Z raul $
 */
package cl.k12.quiz.model.entities;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Transient;

import org.apache.tapestry5.beaneditor.Validate;

import cl.k12.core.util.K12Utils;

/**
 * @author john
 * 
 */
@Entity
public class Content {
	
	@Transient
	public static final int NAME_LENGTH = 50;

	@Id
	@GeneratedValue
	private int id;

	@Column(length=NAME_LENGTH)
	private String name;

	@Validate("required,maxLength=5000")
	@Column(length = 5000,nullable=false)
	private String description;

	@ManyToOne(optional = true)
	private Unit unit;

	@Basic(optional=false)
	private int useCounter;
	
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
		return name == null ? description : name;
	}

	/**
	 * @return the description
	 */
	public String getDescription() {
		return description;
	}

	/**
	 * @param description
	 *            the description to set
	 */
	public void setDescription(String description) {
		name = K12Utils.cutTo(description, NAME_LENGTH);
		if (name == description) {
			name = null;
		}
		this.description = description;
	}

	/**
	 * @return the unit
	 */
	public Unit getUnit() {
		return unit;
	}

	/**
	 * @param unit
	 *            the unit to set
	 */
	public void setUnit(Unit unit) {
		this.unit = unit;
	}

	/**
	 * @return the useCounter
	 */
	public int getUseCounter() {
		return useCounter;
	}

	/**
	 * @param useCounter the useCounter to set
	 */
	public void setUseCounter(int useCounter) {
		this.useCounter = useCounter;
	}
	
	/**
	 * Aumenta en 1 el contador de usos
	 */
	public void incrementUseCounter() {
		this.useCounter++;
	}

}
