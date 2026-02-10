package cl.k12.core.components;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

/**
 * TODO: agregar más parametros para el mailto, como subject
 * @author john
 *
 */
public class MailTo {

	private static String invalidChars = "#$&~};";
	
	@Environmental
	private JavaScriptSupport javaScriptSupport;
	
	@Parameter(allowNull=false,required=true,defaultPrefix=BindingConstants.LITERAL)
	private String mailAddress;
	
	boolean setupRender(MarkupWriter writer) {
		String mailAddress = this.mailAddress;
		
		if (mailAddress.length() < 3) {
			throw new IllegalArgumentException("e-mail inválido.");
		}
		
		int div = (int)Math.round(Math.random()*(mailAddress.length()-2))+1;
		String part0 = mailAddress.substring(0, div);
		String part1 = mailAddress.substring(div);
		
		char randomCharacter = invalidChars.charAt((int)Math.round(Math.random()*(invalidChars.length()-1)));
		
		mailAddress = part0 + randomCharacter + part1;
		
		String id = javaScriptSupport.allocateClientId("mailadress");
		writer.element("a", "id",id,"href","#").raw("&nbsp;");
		writer.end();
		javaScriptSupport.addScript("var "+id+"email = '"+part0 + "'+'"+ randomCharacter + "'+'" + part1+"'; "+id+"email = "+id+"email.replace('"+randomCharacter+"',''); var "+id+"amail = $('"+id+"'); "+id+"amail.innerHTML="+id+"email; "+id+"amail.href='mailto:'+"+id+"email; ");
		return false;
	}
}
