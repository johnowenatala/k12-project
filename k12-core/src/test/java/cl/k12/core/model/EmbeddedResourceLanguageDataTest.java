package cl.k12.core.model;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringWriter;
import java.util.List;
import java.util.Scanner;

import cl.k12.core.model.EmbeddedResourceLanguageData.Parameter;

public class EmbeddedResourceLanguageDataTest {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		try {
			InputStream testFile = EmbeddedResourceLanguageData.class.getResourceAsStream("/ERLTest.txt");
			InputStreamReader reader = new InputStreamReader(testFile); 
			StringWriter writer = new StringWriter();
			int c;
			while ((c = reader.read()) != -1) {
				writer.write(c);
			}
			reader.close();
			String content = writer.toString();
			
			List<EmbeddedResourceLanguageData> list = EmbeddedResourceLanguageData.parse(content);
			Scanner scanner;
			for (EmbeddedResourceLanguageData embeddedResourceLanguageData : list) {
				scanner = new Scanner(embeddedResourceLanguageData.getTextData());
				while (scanner.hasNext()) {
					System.out.println(">" + scanner.nextLine());
				}
				if (embeddedResourceLanguageData.hasEmbeddedResource()) {
					System.out.println("id: " + embeddedResourceLanguageData.getEmbeddedResourceId());
					for (Parameter param : embeddedResourceLanguageData.getEmbeddedResourceParameters()) {
						System.out.println("\tid:" + param.getId());
						System.out.println("\tname:" + param.getName());
						System.out.println("\tvalue:" + param.getValue());
					}
					scanner = new Scanner(embeddedResourceLanguageData.getEmbeddedResourceRawString());
					while (scanner.hasNext()) {
						System.out.println("\t>>" + scanner.nextLine());
					}
				}
				System.out.println("-----------------------------------------");
			}
			
		} catch (Exception e) {
			e.printStackTrace();
		}

	}

}
