/**
 * $Id: SiteStatus.java 2929 2011-04-08 20:08:03Z john $
 */
package cl.k12.core.model;

/**
 * @author john
 *
 */
public enum SiteStatus {
	//TODO: definir estados que
	OPERATIVE,
	CLOSED_BY_END_OF_CONTRACT,
	TEMPORALY_SUSPENDED
	;
	
	public static SiteStatus getDefault() {
		return OPERATIVE;
	}
	
}
