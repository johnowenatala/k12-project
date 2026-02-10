/**
 * $Id: FormMultipartSetter.java 2642 2010-12-30 21:33:11Z raul $
 */
package cl.k12.core.mixins;

import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.MixinAfter;
import org.apache.tapestry5.services.FormSupport;

/**
 * @author raul
 *
 */
@MixinAfter
public class FormMultipartSetter {
	
	public static final String MULTIPART_ENCTYPE = "multipart/form-data";
	
	@Environmental
	private FormSupport formSupport;
	
	void beginRender() {
		formSupport.setEncodingType(MULTIPART_ENCTYPE);
	}

}
