/**
 * $Id: Migration_26.java 2696 2011-01-11 18:52:52Z john $
 * Based on Migration_26.java 2695 2011-01-11 18:44:48Z john
 */
package cl.k12.migrations;

import static cl.k12.migrations.Migration_23.TABLE_MULTIPLE_CHOICE_QUIZ_SECTION;
import static cl.k12.migrations.Migration_23.TABLE_QUIZ;
import static cl.k12.migrations.Migration_24.TABLE_RESULT;


/**
 * @author john
 * Modifica las tablas de pruebas en linea para mejorar el calculo de nota:
 * Seccion de prueba de opción múltiple: campo que dice cada cuantas preguntas malas descuenta una buena
 * Prueba: nivel de exigencia de la prueba para el cálculo de nota
 * Prueba: nota mínima
 * Prueba: puntaje máximo
 */
public class Migration_26 extends TransactionalK12Migration {
	
	public void realUp() throws Exception {
		addColumn(column("wrongsDiscount", TINYINT), TABLE_MULTIPLE_CHOICE_QUIZ_SECTION);
		addColumn(column("demandLevel", TINYINT), TABLE_QUIZ);
		addColumn(column("minimumQualification", TINYINT), TABLE_QUIZ);
		addColumn(column("maximumScore", TINYINT), TABLE_QUIZ);
		addColumn(column("qualification", FLOAT), TABLE_RESULT);
	}
	
	public void realDown() throws Exception {
		dropColumn("qualification", TABLE_RESULT);
		dropColumn("maximumScore",  TABLE_QUIZ);
		dropColumn("minimumQualification", TABLE_QUIZ);
		dropColumn("demandLevel", TABLE_QUIZ);
		dropColumn("wrongsDiscount", TABLE_MULTIPLE_CHOICE_QUIZ_SECTION);
	}
	
}
