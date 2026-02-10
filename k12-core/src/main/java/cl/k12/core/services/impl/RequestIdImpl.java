/**
 * $Id: RequestIdImpl.java 1984 2010-04-16 02:05:13Z john $
 */
package cl.k12.core.services.impl;

import cl.k12.core.services.RequestId;

/**
 * @author john
 *
 */
public class RequestIdImpl implements RequestId {

	private static int uid = 0;
	
	private static synchronized int nextId() {
		return uid++;
	}
	
	private final int id;
	
	public RequestIdImpl() {
		id = nextId();
	}
	
	/* (non-Javadoc)
	 * @see cl.k12.webapp.services.RequestId#getId()
	 */
	@Override
	public int getId() {
		return id;
	}

}
