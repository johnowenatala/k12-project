package cl.k12.core.services.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cl.k12.core.services.XHTMLParser;

/**
 * TODO: registrar como servicio
 * 
 * @author John Owen
 * @deprecated Actualmente no se usa y no lo termine de implementar
 */
public class SimpleXHTMLParser implements XHTMLParser {

	static final Pattern validXMLName = Pattern.compile("\\A[a-zA-Z_:][a-zA-Z0-9_:\\.]*\\z");
	
	public SimpleXHTMLParser() {
	}
	
	public List<XHTMLSimpleTag> findTags(String text, String tagName,
			Set<String> requiredAttributes, Set<String> optionalAttributes,
			Body hasBody) {
		if (hasBody != Body.NONE) {
			throw new UnsupportedOperationException("Find tags with body not yet implemented");
		}
		Matcher matcher = buildEmptyBodyPattern(tagName, requiredAttributes, optionalAttributes).matcher(text);
		Map<String,String> attributes = new HashMap<String, String>();
		List<XHTMLSimpleTag> foundTags = new ArrayList<XHTMLSimpleTag>();
		while (matcher.find()) {
			for (int i = 1; i <= matcher.groupCount(); i++) {
//				System.out.println(i + "=>'" + matcher.group(i) + "'");
				//TODO: obtener los attributes
			}
			if (attributes.keySet().containsAll(requiredAttributes)) {
				//bien, tiene todos los atributos requeridos. Se anota.
				foundTags.add(new XHTMLSimpleTag(tagName,attributes,""));
			}
			attributes = new HashMap<String, String>();
		}
		return foundTags;
	}
	
	Pattern buildEmptyBodyPattern(String tagName, Set<String> requiredAttributes, Set<String> optionalAttributes) {
		assertValidXMLName(tagName);
		assertValidXMLNames(requiredAttributes);
		assertValidXMLNames(optionalAttributes);
		
		
		StringBuilder regex = new StringBuilder();		
		regex.append("(");
		regex.append(openTag(tagName));
		for (String attributeName : requiredAttributes) {
			regex.append("(?:");
			regex.append(attribute(attributeName));
			regex.append(")|");
		}
		for (String attributeName : optionalAttributes) {
			regex.append("(?:");
			regex.append(attribute(attributeName));
			regex.append(")|");
		}
		regex.append("\\s*");
		regex.append(closeEmptyTag(tagName));
		regex.append(")");
		return Pattern.compile(regex.toString());
	}
	
	
	String openTag(String tagName) {
		return "<"+tagName;
	}
	String closeEmptyTag(String tagName) {
		return "(?:></"+tagName+">)|(?:/>)";
	}
	String attribute(String attributeName) {
		return "\\s+("+attributeName+")=\"([^\"<>]*)\"";
	}
	
	static void assertValidXMLName(String name) {
		if (!validXMLName.matcher(name).matches()) {
			throw new IllegalArgumentException(name + " is not a valid XML name");
		}
	}

	static void assertValidXMLNames(Set<String> names) {
		for (String name : names) {
			assertValidXMLName(name);
		}
	}
	
}
