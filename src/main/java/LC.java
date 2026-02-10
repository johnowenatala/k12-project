import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.ResultSet;

/**
 * $Id: LC.java 2387 2010-10-07 21:59:47Z john $
 */

/**
 * @author john
 *
 */
public class LC {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		try {
			Process p; // = new ProcessBuilder().command("ls","-alh").start();
//			BufferedReader inx = new BufferedReader(new InputStreamReader(p.getInputStream()));
//			String line;
//			while ((line = inx.readLine()) != null) {
//				System.out.println(line);
//			}
			long count = 0;
			String[] ext = {".java",".css",".tml",".js"};
			for (int i = 0; i < ext.length; i++) {				
				String filename;
				p = new ProcessBuilder().command("find","-name","*"+ext[i]).start();
				BufferedReader in = new BufferedReader(new InputStreamReader(p.getInputStream()));
				while ((filename = in.readLine()) != null) {
					if (filename.contains("/lib/") || 
							filename.contains("/fckeditor/") || 
							filename.contains("/target/")) {
						continue;
					}
					System.out.println(filename);
					BufferedReader file = new BufferedReader(new FileReader(filename));
					while (file.readLine() != null) {
						count++;
					}
					file.close();
				}
				in.close();
			}
			System.out.println(count +" total java lines");
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}

}
