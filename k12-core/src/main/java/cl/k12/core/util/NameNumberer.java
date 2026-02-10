package cl.k12.core.util;

public final class NameNumberer {
	
	public static String nextName(String name) {
		if (name == null || name.isEmpty()) {
			name = "sin nombre";
		}
		String stringVersion = "";
		char[] nameCharArray = name.toCharArray();
		for (int i = nameCharArray.length-1; i >=0 ; i--) {
			if (Character.isDigit(nameCharArray[i])) {
				stringVersion = nameCharArray[i]+stringVersion;
			} else if (nameCharArray[i] == ' ') {
				break;
			} else {
				stringVersion = "";
				break;
			}
		}
		int version = 0;
		if (stringVersion.length()>0) {
			if (stringVersion.length()<name.length()) {
				version = Integer.parseInt(stringVersion);
				stringVersion+=" ";
			} else {
				stringVersion = "";
			}
		}
		version++;
		name = name.substring(0,name.length()-stringVersion.length());

		return name + " " + version;
	}
	
	public static String nextNoSpacesName(String name) {
		String nextName = nextName(name);
		nextName = nextName.replace(" ", "");
		return nextName;
	}
}
