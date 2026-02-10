/**
 * $Id: RutFormat.java 2758 2011-01-31 16:43:06Z john $
 */
package cl.k12.core.util;

/**
 * @author john
 *
 */
public final class RutFormat {
	
	RutFormat() {
	}
	
	public boolean isValid(String value) {
		return value.matches("^\\d{1,3}\\.\\d{3}\\.\\d{3}-[\\dkK]$") && isValidNumber(cleanRutNumber(value));
	}
	
	public boolean looksLikeRut(String value) {
		if (value.length() < 8) {
			return false;
		}
		for (int i = 0; i < value.length(); i++) {
			if (i == 13) {
				return false;
			}
			char c = value.charAt(i);
			if ( (c < '0' || c > '9') && c != 'k' && c != 'K' && c != '.' && c != '-' ) {
				return false;
			}
		}
		return true;
		//equivalente a:
//		return value.length() >= 8 && value.length() <= 13 && value.matches("^[\\dkK\\.-]+$");
	}
	public String format(final String rut) {
		StringBuilder sb = new StringBuilder(13);
		int count = -1;
		for (int i = rut.length() -1; i >= 0; i--) {
			char c = rut.charAt(i);
			switch (c) {
			case 'k':
				c = 'K';
			case 'K':
			case '0':
			case '1':
			case '2':
			case '3':
			case '4':
			case '5':
			case '6':
			case '7':
			case '8':
			case '9':
				sb.append(c);
				if (count == -1) {
					sb.append('-');
				} else if (count == 2) {
					sb.append('.');
					count = -1;
				}
				count++;
			default:
				break;
			}
		}
		sb.reverse();
		if (sb.charAt(0) == '.') {
			sb.deleteCharAt(0);
		}
		return sb.toString();
	}
	

	private String cleanRutNumber(String rut) {
		String val = rut.substring(0, rut.length()).replaceAll("[^\\dkK]", "").toUpperCase();
		return val;
	}

	private boolean isValidNumber(String rut) {
		int M = 0, S = 1, T = Integer.parseInt(rut.substring(0, rut.length() - 1));
		try {
			for (; T != 0; T /= 10) {
				S = (S + T % 10 * (9 - M++ % 6)) % 11;
			}
			if (rut.charAt(rut.length() - 1) == (S != 0 ? S + 47 : 75)) {
				return true;
			}
		} catch (Exception e) {
			return false;
		}
		return false;
	}
}
