/**
 * $Id: Migration_21.java 2475 2010-11-08 09:11:21Z john $
 */
package cl.k12.migrations;

import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

import org.apache.commons.lang.ArrayUtils;

import cl.k12.migrations.AbstractK12Migration;


/**
 * @author john
 * 
 */
public class Migration_21 extends AbstractK12Migration {
	
	/**
	 * Transformaciones para SimpleTextEmbeddedResourceContainer.text
	 */
	static final String[] replaces = {
		"\"../../../../../../../../../../../core/embeddedresourcepage/" , "\"/icore/embeddedresourcepage/", //1 52
		"\"../../../../../../../../../../core/embeddedresourcepage/" , "\"/icore/embeddedresourcepage/", //2 186
		"\"../../../../../../../../../core/embeddedresourcepage/" , "\"/icore/embeddedresourcepage/", //3 98
		"\"../../../../../../../../core/embeddedresourcepage/" , "\"/icore/embeddedresourcepage/", //4 10
		"amancay.cl/core/embeddedresourcepage/" , "amancay.cl/icore/embeddedresourcepage/", //5 3
		"emmanuel.cl/core/embeddedresourcepage/" , "emanuel.cl/icore/embeddedresourcepage/", //6 6
		"liceoteresaprats.cl/core/embeddedresourcepage/", "liceoteresaprats.cl/icore/embeddedresourcepage/", //7 3 
		"k12.cl/core/embeddedresourcepage/" , "k12.cl/icore/embeddedresourcepage/", //8 200
		"src=\"/core/embeddedresourcepage/" , "src=\"/icore/embeddedresourcepage/", //9 38231
		
		"\"../../../../../../../../../../../core/edit/" , "\"/icore/editcore/",//10 3
		"\"../../../../../../../../../../core/edit/" , "\"/icore/editcore/", //11 14
		"\"../../../../../../../../../core/edit/" , "\"/icore/editcore/", //12 3
		"k12.cl/core/edit/" , "k12.cl/icore/editcore/", //13 6
		"amancay.cl/core/edit/", "amancay.cl/icore/editcore/", //14 3
		
		"\"../../../../../../../../../core/view\"" , "\"/icore/viewcore\"", //15 3 
		"k12.cl/core/view\"" , "k12.cl/icore/viewcore\"", //16 4
		"\"../../../../../../../../../../../core/view/" , "\"/icore/viewcore/", //17 43
		"\"../../../../../../../../../../core/view/" , "\"/icore/viewcore/", //18 101
		"\"../../../../../../../../../core/view/" , "\"/icore/viewcore/", //19 14
		"\"../../../../../../../../core/view/" , "\"/icore/viewcore/", //20 11
		"amancay.cl/core/view/" , "amancay.cl/icore/viewcore/", //21 90
		"\"http://colegioalamiro.cl/core/view/" , "\"http://colegioalamiro.cl/icore/viewcore/", //22 30
		"\"http://emmanuel.cl/core/view/", "\"http://emmanuel.cl/icore/viewcore/", //23 10
		"k12.cl/core/view/" , "k12.cl/icore/viewcore/", //24 3402
		"href=\"/core/view/" , "href=\"/icore/viewcore/", //25 37389
		"\"http://liceoteresaprats.cl/core/view/", "\"http://liceoteresaprats.cl/icore/viewcore/", //26 17
		"\">k12.cl/core/view</a>", "\">k12.cl/icore/viewcore</a>", //27 2
		"http://serrano.k12.cl/core/download/", "http://serrano.k12.cl/icore/downloadcore/", //28  4
		
		".cl/assets/classpath/1.2.4.0/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/", ".cl/assets/1.3.0.0/coreAssets/lib/tiny_mce_3_3_8/plugins/emotions/img/msn/", // 29 18
	};
	
	@Override
	public void up() {
		try {
			PreparedStatement pst = this.getConfiguration().getConnection().prepareStatement("UPDATE SimpleTextEmbeddedResourceContainer st " +
					" SET st.text = REPLACE(st.text,?,?) " +
					" WHERE st.text LIKE ? ");
			int count;
			for (int i = 0; i < replaces.length; i+=2) {
				pst.setString(1, replaces[i]);
				pst.setString(2, replaces[i+1]);
				pst.setString(3, "%"+replaces[i]+"%");
				count = pst.executeUpdate();
				System.out.println(count+" rows updated ("+(i/2+1)+"/"+(replaces.length/2)+")");
			}
			
			
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
	
	@Override
	public void down() {
		downNotSupported();
	}
	
	public static void main(String[] args) {
		try {
			new RichTextAnalisis().run();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public static class RichTextAnalisis {
		
		private static final String url = "jdbc:mysql://database:3306/k12bd?user=k12bd&password=arbol&characterEncoding=utf8";

		private static final String IGNORE = "$$$IGNORE$$$";
		
		static final String[] ignores = {
			IGNORE, "",
			"\"http://k12.cl/core/notifications/","",
			"aciones.k12.cl/core/resourceadministrator\"","",
			"serrano.k12.cl/core/resourceadministrator\"","",
			"cuelalofranco.k12.cl/assets/classpath/1.2.4.0/org/chenillekit/tapestry/core/components/fckeditor/editor/dialog/PicExportError\"","",
			"ef=\"http://mirador.k12.cl/core/messages/li", "",
			"et=\"_self\">mirador.k12.cl/core/messages/li", "",
			"p://capacitaciones.k12.cl/core/messages/li", "",
			"=\"../../../../../../../../core/messages/li", "",
			">renacimiento.k12.cl/core/resourcebrowser</a></p", "",
			"/renacimiento.k12.cl/core/resourcebrowser\" targe", "",
			"/../../../../../../../../../core/admin/users/", "",
			"//teresaprats.k12.cl/assets/classpath/1.2.2.0/org/chenillekit/tapestry/core/components/fckeditor/editor/dialog/PicExportError\"","",
			"p://teresaprats.k12.cl/assets/classpath/1.2.1/org/chenillekit/tapestry/core/components/fckeditor/editor/dialog/PicExportError\"","",
			".cl/assets/classpath/1.1.11/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
			".cl/assets/classpath/1.1.13/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
			".cl/assets/classpath/1.1.14/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
			".cl/assets/classpath/1.1.6/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
			".cl/assets/classpath/1.1.8/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
			".cl/assets/classpath/1.1.9/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
			".cl/assets/classpath/1.2.1.1/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
			".cl/assets/classpath/1.2.2.0/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
			".cl/assets/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
			"=\"../../../../../../../../../1.1.11/org/chenillekit/tapestry/core/components/fckeditor/editor/images/smiley/msn/","",
		};
		
		static final String[] replacesTest = (String[])ArrayUtils.addAll(replaces, ignores); 
//		{
//			"\"../../../../../../../../../../../core/embeddedresourcepage/" , "\"/icore/embeddedresourcepage/",
//			"\"../../../../../../../../../../core/embeddedresourcepage/" , "\"/icore/embeddedresourcepage/",
//			"\"../../../../../../../../../core/embeddedresourcepage/" , "\"/icore/embeddedresourcepage/",
//			"\"../../../../../../../../core/embeddedresourcepage/" , "\"/icore/embeddedresourcepage/",
//			"amancay.cl/core/embeddedresourcepage/" , "amancay.cl/icore/embeddedresourcepage/",
//			"emmanuel.cl/core/embeddedresourcepage/" , "emanuel.cl/icore/embeddedresourcepage/",
//			"liceoteresaprats.cl/core/embeddedresourcepage/", "liceoteresaprats.cl/icore/embeddedresourcepage/", 
//			"k12.cl/core/embeddedresourcepage/" , "k12.cl/icore/embeddedresourcepage/",
//			"src=\"/core/embeddedresourcepage/" , "src=\"/icore/embeddedresourcepage/",
//			
//			"\"../../../../../../../../../../../core/edit/" , "\"/icore/editcore/",
//			"\"../../../../../../../../../../core/edit/" , "\"/icore/editcore/",
//			"\"../../../../../../../../../core/edit/" , "\"/icore/editcore/",
//			"k12.cl/core/edit/" , "k12.cl/icore/editcore/",
//			"amancay.cl/core/edit/", "amancay.cl/icore/editcore/",
//			
//			"\"../../../../../../../../../core/view\"" , "\"/icore/viewcore\"", 
//			"k12.cl/core/view\"" , "k12.cl/icore/viewcore\"", 
//			"\"../../../../../../../../../../../core/view/" , "\"/icore/viewcore/",
//			"\"../../../../../../../../../../core/view/" , "\"/icore/viewcore/",
//			"\"../../../../../../../../../core/view/" , "\"/icore/viewcore/",
//			"\"../../../../../../../../core/view/" , "\"/icore/viewcore/",
//			"amancay.cl/core/view/" , "amancay.cl/icore/viewcore/",
//			"\"http://colegioalamiro.cl/core/view/" , "\"http://colegioalamiro.cl/icore/viewcore/",
//			"\"http://emmanuel.cl/core/view/", "\"http://emmanuel.cl/icore/viewcore/",
//			"k12.cl/core/view/" , "k12.cl/icore/viewcore/",
//			"href=\"/core/view/" , "href=\"/icore/viewcore/",
//			"\"http://liceoteresaprats.cl/core/view/", "\"http://liceoteresaprats.cl/icore/viewcore/",
//			"\">k12.cl/core/view</a>", "\">k12.cl/icore/viewcore</a>",
//			"http://serrano.k12.cl/core/download/", "http://serrano.k12.cl/icore/downloadcore/",
////			"/core/view/" , "/icore/viewcore/", //DETALLAR!
//			
//			/* estos se descartan por que se ignoraran */
//			IGNORE, "",
//			"\"http://k12.cl/core/notifications/", "\"http://k12.cl/core/notifications/",
//			"aciones.k12.cl/core/resourceadministrator\"", "aciones.k12.cl/core/resourceadministrator\"",
//			"serrano.k12.cl/core/resourceadministrator\"", "serrano.k12.cl/core/resourceadministrator\"",
//			"cuelalofranco.k12.cl/assets/classpath/1.2.4.0/org/chenillekit/tapestry/core/components/fckeditor/editor/dialog/PicExportError\"","cuelalofranco.k12.cl/assets/classpath/1.2.4.0/org/chenillekit/tapestry/core/components/fckeditor/editor/dialog/PicExportError\"",
//			"ef=\"http://mirador.k12.cl/core/messages/li", "ef=\"http://mirador.k12.cl/core/messages/li",
//			"et=\"_self\">mirador.k12.cl/core/messages/li", "et=\"_self\">mirador.k12.cl/core/messages/li",
//			"p://capacitaciones.k12.cl/core/messages/li", "p://capacitaciones.k12.cl/core/messages/li",
//			"=\"../../../../../../../../core/messages/li", "=\"../../../../../../../../core/messages/li",
//			">renacimiento.k12.cl/core/resourcebrowser</a></p", ">renacimiento.k12.cl/core/resourcebrowser</a></p",
//			"/renacimiento.k12.cl/core/resourcebrowser\" targe", "/renacimiento.k12.cl/core/resourcebrowser\" targe",
//			"/../../../../../../../../../core/admin/users/", "/../../../../../../../../../core/admin/users/",
//			
//		};
		

		SortedSet<String> knownCases;
		
		public RichTextAnalisis() {
			knownCases = new TreeSet<String>();
			for (int i = 0; i < replacesTest.length; i+=2) {
				knownCases.add(replacesTest[i]);
			}
		}
		
		public void run() throws Exception {
			Connection conn = DriverManager.getConnection(url);
			ResultSet rs = conn.createStatement().executeQuery(
					"SELECT DISTINCT st.text FROM SimpleTextEmbeddedResourceContainer st WHERE st.text LIKE '%/core/%'"
					);
			TreeMap<String,Integer> prev = new TreeMap<String,Integer>();
			String text;
			String match;
			int matchIndex;
			long count = 0;
			while (rs.next()) {
				text = rs.getString(1);
				matchIndex = text.indexOf("/core/");
				while (matchIndex > 0) {
					count++;
					match = text.substring(Math.max(0, matchIndex - 0), matchIndex+11);
//					int fwCount = 1;
//					while (match.startsWith("/..")) {
//						match = text.substring(Math.max(0, matchIndex - (3*fwCount)), matchIndex+11);
//						fwCount++;
//					}
//					if (match.startsWith("ats.cl")) {
//						match = text.substring(Math.max(0, matchIndex - 27), matchIndex+11);
//					} else if (match.startsWith("cay.cl")) {
//						match = text.substring(Math.max(0, matchIndex - 18), matchIndex+11);
//					} else if (match.startsWith("iro.cl")) {
//						match = text.substring(Math.max(0, matchIndex - 25), matchIndex+11);
//					} else if (match.startsWith("uel.cl")) {
//						match = text.substring(Math.max(0, matchIndex - 19), matchIndex+11);
//					}
					
					if (match.endsWith("/compo")) {
//						match = IGNORE;
						
						match = text.substring(Math.max(0,matchIndex-39), matchIndex+52);
						if (match.endsWith("PicExportEr")) {
							match = text.substring(Math.max(0,matchIndex-70), matchIndex+56);
						} else {
							int prefix = 10;
							while (!match.startsWith(".cl") && matchIndex - prefix > 0 && !match.startsWith("\"")) {
								match = text.substring(Math.max(0,matchIndex-prefix), matchIndex+62);
								if (match.startsWith(".cl")) {
									break;
								}
								prefix++;
							}
							int sufix = 20;
							while (!match.endsWith("msn/")) {
								match = text.substring(Math.max(0,matchIndex-prefix), matchIndex+sufix);
								sufix++;
							}
						}
					} else if (match.endsWith("/edit/")) {
						match = text.substring(Math.max(0,matchIndex-3), matchIndex+11);
						int fwCount = 2;
						while (match.startsWith("/..")) {
							match = text.substring(Math.max(0, matchIndex - (3*fwCount)), matchIndex+11);
							fwCount++;
						}
						if (match.startsWith(".cl")) {
							match = text.substring(Math.max(0,matchIndex-6), matchIndex+11);
						}
						if (match.startsWith("cay.cl")) {
							match = text.substring(Math.max(0,matchIndex-10), matchIndex+11);
						}
					} else if (match.endsWith("/embed")) {
						match = text.substring(Math.max(0,matchIndex-5), matchIndex+27);
						if (match.startsWith("src=")) {
							//do nothing
						} else if (match.startsWith("../")) {
							match = text.substring(Math.max(0,matchIndex-3), matchIndex+27);
							int fwCount = 2;
							while (match.startsWith("/..")) {
								match = text.substring(Math.max(0, matchIndex - (3*fwCount)), matchIndex+27);
								fwCount++;
							}
						} else {
							match = text.substring(Math.max(0,matchIndex - 6), matchIndex + 27);
							if (match.startsWith("cay.cl")) {
								match = text.substring(Math.max(0, matchIndex - 10), matchIndex+27);
							} else if (match.startsWith("uel.cl")) {
								match = text.substring(Math.max(0, matchIndex - 11), matchIndex+27);
							} else if (match.startsWith("ats.cl")) {
								match = text.substring(Math.max(0, matchIndex - 19), matchIndex+27);
							}
						}
					} else if (match.endsWith("/notif")) {
						match = text.substring(Math.max(0,matchIndex-14), matchIndex+20);
					} else if (match.endsWith("/resou")) {
						match = text.substring(Math.max(0,matchIndex-14), matchIndex+28);
						if (match.startsWith("imiento")) {
							match = text.substring(Math.max(0,matchIndex-20), matchIndex+28);
						}
					} else if (match.endsWith("/view\"")) {
						match = text.substring(Math.max(0, matchIndex - 6), matchIndex+11);
						if (match.startsWith("/../")) {
							match = text.substring(Math.max(0, matchIndex - 27), matchIndex+11);
						}
					} else if (match.endsWith("/view/")) {
						match = text.substring(Math.max(0, matchIndex - 6), matchIndex+11);
						int fwCount = 1;
						while (match.startsWith("/..")) {
							match = text.substring(Math.max(0, matchIndex - (3*fwCount)), matchIndex+11);
							fwCount++;
						}
						if (match.startsWith("ats.cl")) {
							match = text.substring(Math.max(0, matchIndex - 27), matchIndex+11);
						} else if (match.startsWith("cay.cl")) {
							match = text.substring(Math.max(0, matchIndex - 10), matchIndex+11);
						} else if (match.startsWith("iro.cl")) {
							match = text.substring(Math.max(0, matchIndex - 25), matchIndex+11);
						} else if (match.startsWith("uel.cl")) {
							match = text.substring(Math.max(0, matchIndex - 19), matchIndex+11);
						}
					} else if (match.endsWith("/view<")) {
						match = text.substring(Math.max(0, matchIndex - 8), matchIndex+14);
					} else if (match.endsWith("/admin")) {
						match = text.substring(Math.max(0, matchIndex - 27), matchIndex+18);
					} else if (match.endsWith("/messa")) {
						match = text.substring(Math.max(0, matchIndex - 25), matchIndex+17);
					} else if (match.endsWith("/downl")) {
						match = text.substring(Math.max(0, matchIndex - 21), matchIndex+15);
					}
					
					if (!knownCases.contains(match)) {
						if (!prev.containsKey(match)) {
							prev.put(match, 0);
						}
						prev.put(match,prev.get(match)+1);
					}
					matchIndex = text.indexOf("/core/",matchIndex+1);
				}
			}
			PrintWriter out = new PrintWriter("out.txt");
			for (Map.Entry<String, Integer> entry : prev.entrySet()) {
				out.println(entry.getKey()+" ("+entry.getValue()+")");
			}
			out.close();
			System.out.println(prev.size()+" records found (de "+count+" en total)");
		}
	}

	
}
