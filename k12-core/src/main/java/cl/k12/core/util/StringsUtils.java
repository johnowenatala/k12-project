/**
 * $Id: StringsUtils.java 3230 2011-10-26 21:42:52Z raul $
 */
package cl.k12.core.util;

/**
 * @author raul
 *
 */
public class StringsUtils {

	/**
	 * Convierte un valor de una enumeración en el formato en que se usa como identificador (como los nombres de variables y métodos).
	 * Esto sirve, por ejemplo, para clases CSS.
	 * 
	 * @param value
	 * @return
	 */
	public static String enumValueToIdentifier(String value) {
		StringBuilder builder = new StringBuilder(value.length());
		char[] chars = value.toCharArray();
		boolean postUnderscore = false;
		
		for (char ch : chars) {
			if (ch == '_' || ch == '-') {
				postUnderscore = true;
				continue;
			}
			if (postUnderscore) {
				builder.append(Character.toUpperCase(ch));
				postUnderscore = false;
			} else if (Character.isUpperCase(ch)) {
				builder.append(Character.toLowerCase(ch));
			} else {
				builder.append(ch);
			}
		}
		
		return builder.toString();
	}
	
	/**
     * Capitalizes the string, and inserts a space before each upper case character (or sequence of upper case
     * characters). Thus "userId" becomes "User Id", etc. Also, converts underscore into space (and capitalizes the
     * following word), thus "user_id" also becomes "User Id".
     */
    public static String toUserPresentable(String id)
    {
        StringBuilder builder = new StringBuilder(id.length() * 2);

        char[] chars = id.toCharArray();
        boolean postSpace = true;
        boolean upcaseNext = true;

        for (char ch : chars)
        {
            if (upcaseNext)
            {
                builder.append(Character.toUpperCase(ch));
                upcaseNext = false;

                continue;
            }

            if (ch == '_')
            {
                builder.append(' ');
                upcaseNext = true;
                continue;
            }

            boolean upperCase = Character.isUpperCase(ch);

            if (upperCase && !postSpace)
                builder.append(' ');

            builder.append(ch);

            postSpace = upperCase;
        }

        return builder.toString();
    }
}
