/**
 * $Id: Filter.java 1740 2010-03-09 16:42:58Z reacuna $
 */
package cl.k12.docrequest.model;

import cl.k12.docrequest.model.entities.DocRequestType;

/**
 * @author reacuna
 */
public class Filter {
	private String userName;
	private DocRequestType docRequestType;
	private RequestState requestState;

	public String getUserName() {
		return userName;
	}

	public void setUserName(String userName) {
		this.userName = userName;
	}

	public DocRequestType getDocRequestType() {
		return docRequestType;
	}

	public void setDocRequestType(DocRequestType docRequestType) {
		this.docRequestType = docRequestType;
	}

	public RequestState getRequestState() {
		return requestState;
	}

	public void setRequestState(RequestState requestState) {
		this.requestState = requestState;
	}

}
