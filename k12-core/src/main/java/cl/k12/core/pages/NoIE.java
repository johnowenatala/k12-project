package cl.k12.core.pages;

import org.apache.tapestry5.Block;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.Request;

public class NoIE {

	@Inject
	private Request request;
	
	@Inject
	private Block noIEMessage;
	
	Object onActivate() {
		if(request.isXHR()) {
			return null;
		} else {
			return ViewCore.class;
		}
	}
	
	Block onShowMessage() {
		return noIEMessage; 
	}
}
