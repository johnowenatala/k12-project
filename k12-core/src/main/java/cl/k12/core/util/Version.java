package cl.k12.core.util;

public final class Version {

	private static final int BINARY_DIGITS = 10;
	private static final int MAX = ((1 << BINARY_DIGITS) - 1);

	public static int encodeVersion(short version, short subversion,
			short revision) {
		return ((((version & MAX) << BINARY_DIGITS) | (subversion & MAX)) << BINARY_DIGITS)	| (revision & MAX);
	}

	public static short[] decodeVersion(int encodedVersion) {
		short[] ret = new short[3];
		ret[2] = (short) (encodedVersion & MAX);
		ret[1] = (short) ((encodedVersion & (MAX << BINARY_DIGITS)) >> BINARY_DIGITS);
		ret[0] = (short) ((encodedVersion & (MAX << (BINARY_DIGITS * 2))) >> (BINARY_DIGITS * 2));
		return ret;
	}

	public static String decodeVersionToString(int encodedVersion) {
		return ((encodedVersion & (MAX << (BINARY_DIGITS * 2))) >> (BINARY_DIGITS * 2))
				+ "."
				+ ((encodedVersion & (MAX << BINARY_DIGITS)) >> BINARY_DIGITS)
				+ "." 
				+ (encodedVersion & MAX);
	}
}
