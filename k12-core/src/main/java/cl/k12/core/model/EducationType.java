package cl.k12.core.model;

/**
 * 
 * @author john
 * 
 */
public enum EducationType {

	ET10(10), // Educación  Parvularia 
	ET110(110), // Educación  General Básica 
	ET160(160), // Educación  Básica Común Adultos (Decreto 77/1982) 
	ET163(163), // Escuelas Cárceles (Básica adultos) 
	ET211(211), // Educación  Especial Deficiencia Auditiva 
	ET212(212), // Educación  Especial Deficiencia Mental 
	ET213(213), // Educación  Especial Deficiencia Visual 
	ET214(214), // Educación  Especial Alteraciones del Lenguaje 
	ET215(215), // Educación  Especial Trastornos Motores 
	ET216(216), // Educación  Especial Autismo 
	ET310(310), // Educación  Media H/C niños y jóvenes 
	ET360(360), // Educación  Media H/C adultos vespertino y nocturno (Decreto 190/1975) 
	ET361(361), // Educación  Media H/C adultos (Decreto Nº 12/1987) 
	ET362(362), // Escuelas Cárceles (Enseñanza Media) 
	ET410(410), // Educación  Media T/P Comercial Niños y jóvenes 
	ET460(460), // Educación  Media T/P Comercial Adultos (Decreto Nº ¿?)  (4 años) 
	ET461(461), // Educación  Media T/P Comercial Adultos (Decreto 152/1989) 
	ET510(510), // Educación  Media T/P Industrial Niños y jóvenes 
	ET560(560), // Educación  Media T/P Industrial Adultos (Decreto Nº ¿?) (4 años) 
	ET561(561), // Educación  Media T/P Industrial Adultos (Decreto 152/1989) 
	ET610(610), // Educación  Media T/P Técnica Niños y jóvenes 
	ET660(660), // Educación  Media T/P Técnica Adultos (Decreto 152/1989) (4 años) 
	ET661(661), // Educación  Media T/P Técnica Adultos (Decreto Nº ¿?) 
	ET710(710), // Educación  Media T/P Agrícola Niños y jóvenes 
	ET760(760), // Educación  Media T/P Agrícola Adultos (Decreto Nº ¿?) (4 años) 
	ET761(761), // Educación  Media T/P Agrícola Adultos (Decreto 152/1989) 
	ET810(810), // Educación  Media T/P Marítima Niños y jóvenes 
	ET860(860), // Educación  Media T/P Marítima Adultos (Decreto Nº ¿?) (4 años) 
	ET861(861), // Educación  Media T/P Marítima Adultos (Decreto 152/1989) 

	;
	
	public final int code;
	
	private EducationType(int educationCode) {
		this.code = educationCode;
	}

	public int getCode() {
		return code;
	}
	
	public static EducationType valueOf(int code) throws IllegalArgumentException {
		for (EducationType e : EducationType.values()) {
			if (e.code == code) {
				return e;
			}
		}
		throw new IllegalArgumentException("No enum code "+code+" for class "+EducationType.class.getName());
	}
	
	/*
	 *  .properties de esta enum en español
ET10=Educación  Parvularia 
ET110=Educación  General Básica 
ET160=Educación  Básica Común Adultos (Decreto 77/1982) 
ET163=Escuelas Cárceles (Básica adultos) 
ET211=Educación  Especial Deficiencia Auditiva 
ET212=Educación  Especial Deficiencia Mental 
ET213=Educación  Especial Deficiencia Visual 
ET214=Educación  Especial Alteraciones del Lenguaje 
ET215=Educación  Especial Trastornos Motores 
ET216=Educación  Especial Autismo 
ET310=Educación  Media H/C niños y jóvenes 
ET360=Educación  Media H/C adultos vespertino y nocturno (Decreto 190/1975) 
ET361=Educación  Media H/C adultos (Decreto Nº 12/1987) 
ET362=Escuelas Cárceles (Enseñanza Media) 
ET410=Educación  Media T/P Comercial Niños y jóvenes 
ET460=Educación  Media T/P Comercial Adultos (Decreto Nº ¿?)  (4 años) 
ET461=Educación  Media T/P Comercial Adultos (Decreto 152/1989) 
ET510=Educación  Media T/P Industrial Niños y jóvenes 
ET560=Educación  Media T/P Industrial Adultos (Decreto Nº ¿?) (4 años) 
ET561=Educación  Media T/P Industrial Adultos (Decreto 152/1989) 
ET610=Educación  Media T/P Técnica Niños y jóvenes 
ET660=Educación  Media T/P Técnica Adultos (Decreto 152/1989) (4 años) 
ET661=Educación  Media T/P Técnica Adultos (Decreto Nº ¿?) 
ET710=Educación  Media T/P Agrícola Niños y jóvenes 
ET760=Educación  Media T/P Agrícola Adultos (Decreto Nº ¿?) (4 años) 
ET761=Educación  Media T/P Agrícola Adultos (Decreto 152/1989) 
ET810=Educación  Media T/P Marítima Niños y jóvenes 
ET860=Educación  Media T/P Marítima Adultos (Decreto Nº ¿?) (4 años) 
ET861=Educación  Media T/P Marítima Adultos (Decreto 152/1989) 

	 */
}
