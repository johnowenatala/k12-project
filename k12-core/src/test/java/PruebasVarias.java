

public class PruebasVarias {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		//System.out.println(Version.encodeVersion((short)1, (short)0, (short)1));
//		System.out.println(Encrypter.SHA256("Ts5.1csk"));
		String[][] establecimientos = new String[][]{
			{"A-0","Instituto Nacional “Jose Miguel Carrera”","institutonacional.k12.cl"},
			{"A-1","Javiera Carrera","liceo1.k12.cl"},
			{"A-2","Liceo Miguel Luis Amunátegui","amunategui.k12.cl"},
			{"A-4","Liceo Isaura Dinator de Guzmán","isauradinator.k12.cl"},
			{"A-7","Liceo Teresa Prats de Sarratea","teresaprats.k12.cl"},
			{"A-9","Liceo de Aplicación","liceodeaplicacion.k12.cl"},
			{"A-10","Liceo Manuel Barros Borgoño","mbb.k12.cl"},
			{"A-13","Liceo Confederacion Suiza","confederacionsuiza.k12.cl"},
			{"A-14","Liceo José de San Martín","josedesanmartin.k12.cl"},
			{"A-16","Liceo Dario Salas","liceodariosalas.k12.cl"},
			{"A-17","Liceo Internado Nacional Barros Arana","barrosarana.k12.cl"},
			{"A-18","Liceo Miguel de Cervantes y Saavedra","liceocervantes.k12.cl"},
			{"A-20","Liceo Industrial Eliodoro García Zegers","a20.k12.cl"},
			{"A-24","Liceo Comercial Gabriel González Videla","comerciala24.k12.cl"},
			{"A-26","Liceo Comercial Instituto Superior de Comercio Eduardo Frei Montalva","insuco.k12.cl"},
			{"D-11","Escuela República del Uruguay","ruruguay.k12.cl"},
			{"D-18","Liceo Miguel de Cervantes y Saavedra","cervantesbasica.k12.cl"},
			{"D-45","Provincia de Chiloé","provinciadechiloe.k12.cl"},
			{"D-63","República de Colombia","republicadecolombia.k12.cl"},
			{"D-67","Luis Calvo Mackenna","luiscalvomackenna.k12.cl"},
			{"D-69","República de Panamá","republicadepanama.k12.cl"},
			{"D-73","Fernando Alessandrí Rodriguez","fernandoalessandri.k12.cl"},
			{"D-84","Escuela Centro de Capacitación Laboral de Santiago","centrolaboral.k12.cl"},
			{"D-88","Salvador Sanfuentes","salvadorsanfuentes.k12.cl"},
			{"D-101","Liceo Metropolitano de Adultos","metropolitano.k12.cl"},
			{"E-10","Escuela Cadete Arturo Prat","e10cadeteprat.k12.cl"},
			{"E-12","Escuela Irene Frei Cid","irenefreicid.k12.cl"},
			{"E-17","Escuela Libertadores de Chile","libertadoresdechile.k12.cl"},
			{"E-19","Escuela República El Líbano","republicalibano.k12.cl"},
			{"E-25","Benjamin Vicuña Mackenna","bvm.k12.cl"},
			{"E-50","República de Israel","republicadeisrael.k12.cl"},
			{"E-66","República de Alemania","escuelaalemania.k12.cl"},
			{"E-70","Ciudad Santiago de Chile","e70.k12.cl"},
			{"E-71","República de México","mexico71.k12.cl"},
			{"E-78","Edmundo de Amicis","edmundodeamicis.k12.cl"},
			{"E-87","República del Ecuador","republicadelecuador.k12.cl"},
			{"E-106","Escuela Especial Hogar de Menores","abriendocamino.k12.cl"},
			{"E-2038","Escuela de Párvulos Parque O'Higgins","parvulosparqueohiggins.k12.cl"},
			{"F-38","Escuela República de Haití","republicadehaiti.k12.cl"},
			{"F-42","Liceo República de Brasil","rbrasil.k12.cl"},
			{"F-46","Reyes Católicos","reyescatolicos.k12.cl"},
			{"F-64","Piloto Pardo","pilotopardo.k12.cl"},
			{"F-81","Escuela Básica Especial Santiago Apostol","santiagoapostol.k12.cl"},
			{"F-86","Diferencial Juan Sandoval Carrasco","juansandoval.k12.cl"},
			{"F-91","Liceo de Adultos Herbert Vargas Wallis","herbertvargas.k12.cl"}
		};
		for (String[] establecimiento : establecimientos) {
//			System.out.print(establecimiento[0] + " - " + establecimiento[1]); //nombre
//			System.out.print("\t");
//			System.out.print("http://"+establecimiento[2]); //url
//			String password = Encrypter.SHA256(establecimiento[0] + establecimiento [1]);
//			int init = 0;
//			for (int i = 0; i < password.length(); i++) {
//				if (Character.isLetter(password.charAt(i))) {
//					init = i;
//					break;
//				}
//			}
//			password = password.substring(init, init + 6);
//			System.out.print("\t");
//			System.out.print(password); //contrasenia
//			System.out.print("\t");
			System.out.print("UPDATE User SET password = '" +
					//Encrypter.SHA256(password) +
					"no' WHERE username = 'administrador' and site_id = (SELECT Site_id FROM SiteHostname WHERE hostname = '" +
					establecimiento[2] +
					"');"); //SQL
			System.out.println();
			
		}
	}

}
