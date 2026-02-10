package cl.k12.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import cl.k12.core.util.Defense;

/*
 * <object name="embeddedResource" id="er.%d" ><param name="" /><param /></object>
 */
public final class EmbeddedResourceLanguageData {
	
	private static final int NO_EMBEDDED_RESOURCE_ID = -1;
	private static final String EMPTY = "";
	private static final char SPACE = ' ';
	private static final char DOUBLE_QUOTE = '"';
	private static final char END_TAG = '>';
	private static final String SHORT_CLOSE_TAG = "/>";
	private static final String OBJECT_TAG_OPENING = "<object";
	private static final String OBJECT_ID_ATT_INIT_DOUBLE_QUOTES = "id=\"id:";
	private static final String OBJECT_ID_ATT_INIT_SINGLE_QUOTES = "id='id:";
	private static final String OBJECT_NAME_ATT_DOUBLE_QUOTES = "name=\"EmbeddedResource\"";
	private static final String OBJECT_NAME_ATT_SINGLE_QUOTES = "name='EmbeddedResource'";
	private static final String OBJECT_TAG_CLOSING = "</object";
	private static final String PARAM_TAG_OPENING = "<param";
	private static final String PARAM_ID_ATT = "id=";
	private static final String PARAM_NAME_ATT = "name=";
	private static final String PARAM_VALUE_ATT = "value=";
	private static final String PARAM_TAG_CLOSING = "</param";
	
	private String textData;
	private String embeddedResourceRawString;
	private long embeddedResourceId;
	private List<Parameter> embeddedResourceParameters;

	private EmbeddedResourceLanguageData(String rawString) {
		this(rawString,NO_EMBEDDED_RESOURCE_ID,null);
	}
	private EmbeddedResourceLanguageData(String rawString, long embeddedResourceId) {
		this(rawString,embeddedResourceId,null);
	}
	private EmbeddedResourceLanguageData(String rawString,
			long embeddedResourceId,
			List<Parameter> embeddedResourceParameters) {
		if (rawString != null) {
			this.textData = rawString;
		} else {
			this.textData = EMPTY;
		}
		if (embeddedResourceId > 0) {
			this.embeddedResourceId = embeddedResourceId;
		} else {
			this.embeddedResourceId = NO_EMBEDDED_RESOURCE_ID;
		}
		if (embeddedResourceParameters != null ) {
			this.embeddedResourceParameters = embeddedResourceParameters;
		} else {
			this.embeddedResourceParameters = Collections.emptyList();
		}
		if (embeddedResourceId == NO_EMBEDDED_RESOURCE_ID) {
			embeddedResourceRawString = EMPTY;
		} else {
			embeddedResourceRawString = null;
		}
	}
	public String getTextData() {
		return textData;
	}
	
	public String getEmbeddedResourceRawString() {
		if (embeddedResourceRawString == null) {
			embeddedResourceRawString = ERLStringWriter.toString(embeddedResourceId, embeddedResourceParameters);
		}
		return embeddedResourceRawString;
	}
	public boolean hasEmbeddedResource() {
		return embeddedResourceId != NO_EMBEDDED_RESOURCE_ID;
	}
	public List<Parameter> getEmbeddedResourceParameters() {
		return embeddedResourceParameters;
	}
	public long getEmbeddedResourceId() {
		return embeddedResourceId;
	}
	public String getERLString() {
		return textData + getEmbeddedResourceRawString();
	}

	public static List<EmbeddedResourceLanguageData> parse(String data) {
		ERLParser parser = new ERLParser(data);
		return parser.parse();
	}
	
	public static class Parameter {
		private String id;
		private String name;
		private String value;
		private Parameter(String id, String name, String value) {
			this.id = id;
			this.name = Defense.notBlank(name, "name");
			this.value = value;
		}
		public String getId() {
			return id;
		}
		public String getName() {
			return name;
		}
		public String getValue() {
			return value;
		}
	}
	
	private static boolean isEmpty(String value) {
		return value == null || EMPTY.equals(value.trim());
	}
	
	static class ERLStringWriter {
		private ERLStringWriter() {
		}
		public static String toString(long id, List<Parameter> parameters) {
			
			StringBuilder builder = new StringBuilder();
			builder.append(OBJECT_TAG_OPENING);
			builder.append(SPACE).append(OBJECT_NAME_ATT_DOUBLE_QUOTES);
			builder.append(SPACE).append(OBJECT_ID_ATT_INIT_DOUBLE_QUOTES).append(id).append(DOUBLE_QUOTE);
			builder.append(END_TAG);
			if (parameters != null) {
				for (Parameter parameter : parameters) {
					builder.append(PARAM_TAG_OPENING);
					builder.append(SPACE).append(PARAM_NAME_ATT).append(DOUBLE_QUOTE).append(parameter.getName()).append(DOUBLE_QUOTE);
					if (!isEmpty(parameter.getId())) {
						builder.append(SPACE).append(PARAM_ID_ATT).append(DOUBLE_QUOTE).append(parameter.getId()).append(DOUBLE_QUOTE);
					}
					if (!isEmpty(parameter.getValue())) {
						builder.append(SPACE).append(PARAM_VALUE_ATT).append(DOUBLE_QUOTE).append(parameter.getValue()).append(DOUBLE_QUOTE);
					}
					builder.append(SHORT_CLOSE_TAG);
				}
			}
			builder.append(OBJECT_TAG_CLOSING).append(END_TAG);
			
			return builder.toString();
		}
	}
	
	/**
	 * <object name="EmbeddedResource" id="id:%dL?">
	 * <param id="[^"]*"? name="[^"]*"? value="[^"]*"?></param>
	 * </object>
	 * @author John Owen
	 *
	 */
	static class ERLParser {
		
		private static final char[] SHORT_CLOSE_TAG_ca = SHORT_CLOSE_TAG.toCharArray();
		private static final char[] OBJECT_TAG_OPENING_ca = OBJECT_TAG_OPENING.toCharArray();
		private static final char[] OBJECT_ID_ATT_INIT_DOUBLE_QUOTES_ca = OBJECT_ID_ATT_INIT_DOUBLE_QUOTES.toCharArray();
		private static final char[] OBJECT_ID_ATT_INIT_SINGLE_QUOTES_ca = OBJECT_ID_ATT_INIT_SINGLE_QUOTES.toCharArray();
		private static final char[] OBJECT_NAME_ATT_DOUBLE_QUOTES_ca = OBJECT_NAME_ATT_DOUBLE_QUOTES.toCharArray();
		private static final char[] OBJECT_NAME_ATT_SINGLE_QUOTES_ca = OBJECT_NAME_ATT_SINGLE_QUOTES.toCharArray();
		private static final char[] OBJECT_TAG_CLOSING_ca = OBJECT_TAG_CLOSING.toCharArray();
		private static final char[] PARAM_TAG_OPENING_ca = PARAM_TAG_OPENING.toCharArray();
		private static final char[] PARAM_ID_ATT_ca = PARAM_ID_ATT.toCharArray();
		private static final char[] PARAM_NAME_ATT_ca = PARAM_NAME_ATT.toCharArray();
		private static final char[] PARAM_VALUE_ATT_ca = PARAM_VALUE_ATT.toCharArray();
		private static final char[] PARAM_TAG_CLOSING_ca = PARAM_TAG_CLOSING.toCharArray();
		
		private final char[] charArray;
		
		private int index;
		private int openTagIndex;
		private int rollBackIndex;
		
		ERLParser(String sourceString) {
			charArray = new char[sourceString.length()+1];
			sourceString.getChars(0, sourceString.length(), charArray, 0);
			charArray[charArray.length-1] = 'x';
			index = 0;
		}
		List<EmbeddedResourceLanguageData> parse() {
			Long ERId;
			List<Parameter> parameters;
			Parameter parameter;
			int offset = 0;
			List<EmbeddedResourceLanguageData> embeddedResourceLanguageDataList = new ArrayList<EmbeddedResourceLanguageData>();
			while (index < charArray.length) {
				rollBackIndex = -1;
				ERId = findNextERId();
				if (ERId == null) {
					continue;
				}
				//abrimos bien el tag, pero... ¿lo cerramos?
				if (checkCharArray(SHORT_CLOSE_TAG_ca)) {
					//si, fue un "cierre corto" (<object ... />)
					embeddedResourceLanguageDataList.add(new EmbeddedResourceLanguageData(
							new String(charArray,offset,openTagIndex-offset),
							ERId
							));
					//new String(charArray,openTagIndex,index-openTagIndex)
					offset = index;
					continue;
				}
				//mmm... no lo hemos cerrado por completo
				if (!checkChar(END_TAG)) {
					//o bien hay mas atributos o hay algo extraño. Como sea, no es un ER valido. Lastima, pero desechamos el id encontrado...
					continue;
				}
				//ahora queda procesar los 0 o mas parametros
				parameters = new ArrayList<Parameter>();
				parameter = processParameter();
				while (parameter != null ) {
					parameters.add(parameter);
					parameter = processParameter();					
				}
				//finalmente, revisemos el cierre del tag
				if (!checkObjectEndTag()) {
					//NOOOooo!! fallo en el cierre del tag object! Que lastima, pero a descartar todo...
					if (rollBackIndex != -1) {
						index = rollBackIndex;
					}
					continue;
				}
				embeddedResourceLanguageDataList.add(new EmbeddedResourceLanguageData(
						new String(charArray,offset,openTagIndex-offset),
						//new String(charArray,openTagIndex,index-openTagIndex),
						ERId,
						parameters
						));
				offset = index;
			}
			//al final agregamos un EmbeddedResourceLanguageData con todo lo que quedaba
			//de rawString, sin informacion de ER
			embeddedResourceLanguageDataList.add(new EmbeddedResourceLanguageData(
					new String(charArray,offset,charArray.length-offset-1)
					));
			return embeddedResourceLanguageDataList;			
		}
		
		/**
		 * Procesa <object name="EmbeddedResource" id="id:\d+L?"> y entrega el id extraido.
		 * Avanza index hasta el primer caracter de cierre (debiera ser '>' o '/' del cierre />).
		 * Si no encontro la apertura del tag retorna null.
		 * @return el id del ER encontrado o null si no encontro ninguno.
		 */
		private Long findNextERId() {
			if (!findObjectTag()) {
				return null;
			}
			Long id;
			//ahora procesemos los atributos
			if (!skipSpaces()) {
				return null;
			}
			//ya no vemos un espacio. O bien es el atributo id o es el name
			if (charArray[index] == OBJECT_ID_ATT_INIT_DOUBLE_QUOTES_ca[0]) {
				id = processIdAttribute();
				if (id == null) {
					return null;
				}
				if (!skipSpaces()) {
					return null;
				}
				if (!processNameAttribute()) {
					return null;
				}
			} else {
				if (!processNameAttribute()) {
					return null;
				}
				if (!skipSpaces()) {
					return null;
				}
				id = processIdAttribute();
				if (id == null) {
					return null;
				}
			}
			if (!skipSpaces()) {
				return null;
			}
			return id;
		}
		/**
		 * Busca la apertura del tag object y deja el index en el caracter
		 * inmediatamente posterior a {@link #OBJECT_TAG_OPENING_ca}.
		 * Retorna false si alcanzo el final del array buscando la apertura.
		 * @return Si encontro una apertura de object o no
		 */
		private boolean findObjectTag() {
			int found = 0;
			while (index < charArray.length && found < OBJECT_TAG_OPENING_ca.length) {
				if (found > 0 && charArray[index] != OBJECT_TAG_OPENING_ca[found]) {
					found = 0;
				}
				if (charArray[index] == OBJECT_TAG_OPENING_ca[found]) {
					if (found == 0) {
						openTagIndex = index;
					}
					found++;
				}
				index++;
			}
			return (index < charArray.length);
		}
		private boolean checkObjectEndTag() {
			return checkEndTag(OBJECT_TAG_CLOSING_ca);
		}
		private Parameter processParameter() {
			if (!skipSpaces()) {
				return null;
			}
			int previousIndex = index;
			int previousRollbackIndex = rollBackIndex;
			Parameter parameter = tryProcessParameter();
			if (parameter == null) {
				index = previousIndex;
				rollBackIndex = previousRollbackIndex;
			}
			return parameter;
		}
		private Parameter tryProcessParameter() {
			if (!checkCharArray(PARAM_TAG_OPENING_ca)) {
				return null;
			}
			if (!skipSpaces()) {
				return null;
			}
			List<char[]> remainingAtts = new ArrayList<char[]>(3);
			remainingAtts.add(PARAM_ID_ATT_ca);
			remainingAtts.add(PARAM_NAME_ATT_ca);
			remainingAtts.add(PARAM_VALUE_ATT_ca);
			//ahora los atributos. Puede ser: id, name o value.
			String id = EMPTY;
			String name = null;
			String value = EMPTY;
			String currentAttValue;
			char[] currentAtt;
			while (remainingAtts.size()>0) {
				currentAtt = null;
				for (char[] cs : remainingAtts) {
					if (checkCharArray(cs)) {
						currentAtt = cs;
						break;
					}
				}
				if (currentAtt == null) {
					//no era ningun att conocido
					break;
				}
				remainingAtts.remove(currentAtt);
				if (rollBackIndex == -1) {
					rollBackIndex = index;
				}
				currentAttValue = processAtt();
				if (currentAttValue == null) {
					return null;
				}
				if (currentAtt == PARAM_ID_ATT_ca) {
					id = currentAttValue;
				} else if (currentAtt == PARAM_NAME_ATT_ca) {
					name = currentAttValue;
				} else if (currentAtt == PARAM_VALUE_ATT_ca) {
					value = currentAttValue;
				}
				if (!skipSpaces()) {
					return null;
				}
			}
			if (name == null) {
				//no habia ningun atributo name, pero es required!
				return null;
			}
			if (checkCharArray(SHORT_CLOSE_TAG_ca))  {
				//estamos listos
			} else if (checkChar(END_TAG)) {
				if (!checkEndTag(PARAM_TAG_CLOSING_ca)) {
					return null;
				}
				//aca tambien, todo OK
			} else {
				//no se que caracter venia, pero no es lo que esperaba...
				return null;
			}
			return new Parameter(id,name,value);
			
		}
		private String processAtt() {
			char quote = DOUBLE_QUOTE; 
			//primero intentamos con double quote
			if (!checkChar(quote)) {
				//si no se pudo, ahora probemos con single quote 
				quote = '\'';
				if (!checkChar(quote)) {
					//no era ningun quote...
					return null;
				}
			}
			int offset = index;
			//debe ser no vacio y no puede comenzar con espacio
			if (charArray[index] == quote || Character.isWhitespace(charArray[index])) {
				//NO! o es vacio o es un whitespace... rechazado!
				return null;
			}
			//mientras quede array, sea un caracter valido y no nos topemos con el cierre quote
			while (index < charArray.length 
					&& charArray[index] != quote
					&& charArray[index] != DOUBLE_QUOTE
					&& charArray[index] != '<') {
				index++; //avancemos el index
			}
			if (index < charArray.length && charArray[index] != quote) {
				//nos salimos porque charArray[index] es un caracter prohibido!
				return null;
			} 
			if (index >= charArray.length) {				
				//cuac! se acabo el array y no pudimos cerrar el quote
				return null;
			}
			//si estabamos en el quote. Pasemos al siquiente caracter 
			//(sabemos que esto es seguro porque por construccion el ultimo caracter no es quote)
			index++;
			//y retornamos desde el offset de tamanio index-offset pero -1, porque recien
			//pasamos al caracter posterior al quote
			return new String(charArray,offset,index-offset-1);
		}
		private boolean checkEndTag(final char[] tagClosing) {
			if (!skipSpaces()) {
				return false;
			}
			if (!checkCharArray(tagClosing)) {
				return false;
			}
			if (!skipSpaces()) {
				return false;
			}
			return checkChar(END_TAG);
		}
		
		/**
		 * Avanza index mientras apunte a espacios. Retorna false si alcanza el final del array.
		 * @return false si alcanzó el final del array saltando espacios.
		 */
		private boolean skipSpaces() {
			while (index < charArray.length && Character.isWhitespace(charArray[index])) {
				index++;
			}
			return (index < charArray.length);
		}
		/**
		 * Valida id="id:[1-9]\d*" o id='id:[1-9]\d*' y entrega \d+ como long.
		 * Si encuentra algo distinto a esto, retorna null
		 * @return el id encontrado o null si no era un atributo id valido.
		 */
		private Long processIdAttribute() {
			//validamos la apertura del tag de id y almacenamos la quote usada, para validar su cerrado
			char quote;
			if (checkCharArray(OBJECT_ID_ATT_INIT_DOUBLE_QUOTES_ca)) {
				quote = DOUBLE_QUOTE;
			} else if (checkCharArray(OBJECT_ID_ATT_INIT_SINGLE_QUOTES_ca)) { 
				quote = '\'';
			} else {
				//no era lo que esperabamos
				return null;				
			}
			//Ahora vamos por el id
			//en realidad la regex del id es [1-9]\d*, asi que el primer numero no puede ser 0
			if (charArray[index] == '0') {
				return null;
			}
			int longArrayOffset = index;
			while (index < charArray.length && Character.isDigit(charArray[index])) {
				index++;
			}
			if (index == charArray.length) {
				return null;
			}
			if (!checkChar(quote)) {
				//no se que caracter haya luego del numero, pero no es el cierre que esperabamos. Cancelando.
				return null;
			}
			//ahora a procesar el numero. Sabemos que esta entre longArrayOffset y index-1 (porque incrementamos index en 1 para pasar el quote)
			// es decir, esto es asi: id:xxxxxxxxxx"...
			//                           A          A
			//                           |          |
			//                  longArrayOffset  index
			//por eso el tamanio es index - longArrayOffset - 1
			String longString = new String(charArray,longArrayOffset,index-longArrayOffset-1);
			try {
				return Long.valueOf(longString);
			} catch (Exception e) {
				// despues de todo no era un long valido...
				return null;
			}
		}
		/**
		 * Valida name="EmbeddedResource" o name='EmbeddedResource'.
		 * Si encuentra algo distinto a esto, retorna false
		 * @return si el atributo name era el esperado o no.
		 */
		private boolean processNameAttribute() {
			return checkCharArray(OBJECT_NAME_ATT_DOUBLE_QUOTES_ca) || checkCharArray(OBJECT_NAME_ATT_SINGLE_QUOTES_ca);
		}
		
		/**
		 * Chequea si el array contiene desde su actual index exactamente el arreglo check o no.
		 * Si lo contiene el index queda en el caracter justo posterior. Si no lo contiene porque
		 * hay algun caracter distinto, regresa index al lugar donde se encontraba antes de probar.
		 * Si no lo contiene porque se acaba el array, deja el index pasado el final de array.
		 * @param check el arreglo a revisar en array desde la posicion index
		 * @return si check esta enteramente contenido a partir de donde estaba index o no.
		 */
		private boolean checkCharArray(final char[] check) {
			//almacenamos el indice actual, porque si fallamos en la comparacion, debemos restaurar el index
			int previousIndex = index;
			int i = 0;
			while (index < charArray.length && i < check.length) {
				if (charArray[index] != check[i]) {
					index = previousIndex;
					return false;
				}
				i++;
				index++;
			}
			return (index < charArray.length);
		}
		
		private boolean checkChar(char check) {
			if (charArray[index] != check) {
				return false;
			}
			index++;
			return (index < charArray.length);
		}
//		private boolean checkCharIgnoreEnd(char check) {
//			if (charArray[index] != check) {
//				return false;
//			}
//			index++;
//			return true;
//		}
	}
}
