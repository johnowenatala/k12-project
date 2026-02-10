package cl.k12.core.pages.error;

import org.apache.tapestry5.annotations.Import;

import cl.k12.core.ipages.ErrorPage;

@Import( stylesheet = { "${core.css}/baseStyle.css","context:pages/css/error.css"} )
public class InternalServerError extends AbstractErrorPage implements ErrorPage {

//	private String message;
//	
//	@Override
//	public void reportException(String directMessage) {
//		this.message = directMessage;
//	}
//	
//	public String getExceptionMessage() {
//		return (message!= null && !message.isEmpty()) ? message : "500 Internal Server Error";
//	}
}
