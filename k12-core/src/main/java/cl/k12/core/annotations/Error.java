/**
 * 
 */
package cl.k12.core.annotations;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * @author raul
 *
 */
@Target({ PARAMETER, FIELD })
@Retention(RUNTIME)
@Documented
public @interface Error {

}
