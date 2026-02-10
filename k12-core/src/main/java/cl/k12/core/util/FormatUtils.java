package cl.k12.core.util;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.Format;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class FormatUtils {
	private static final Locale locale = new Locale("es", "CL");

	public static final String DATE_TIME =  "dd-MM-yyyy HH:mm";
	public static final String MINI_DATE =  "dd/MM/y";
	public static final String SIMPLE_DECIMAL =  "0.0";
	
	private static RutFormat rutFormatInstance;
	
	//private static final Format dateTimeFormat = new SimpleDateFormat("d/MMM/y h:mm:ss a");
	//private static final Format longDateTimeFormat = DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.SHORT, locale);
	//private static final Format shortDateTimeFormat = DateFormat.getDateInstance(DateFormat.SHORT, locale);

	public static Format getDateTimeFormat() {
		return new SimpleDateFormat(DATE_TIME);
	}

	public static Format getLongDateTimeFormat() {
		return DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.SHORT, locale);
	}

	public static Format getShortDateFormat() {
		return DateFormat.getDateInstance(DateFormat.SHORT, locale);
	}
	
	public static Format getMiniDateFormat() {
		return new SimpleDateFormat(MINI_DATE);
	}
	
	public static Format getSimpleDecimalFormat() {
		return new DecimalFormat(SIMPLE_DECIMAL);
	}
	
	public static RutFormat getRutFormat() {
		if (rutFormatInstance == null) {
			rutFormatInstance = new RutFormat();
		}
		return rutFormatInstance;
	}
}
