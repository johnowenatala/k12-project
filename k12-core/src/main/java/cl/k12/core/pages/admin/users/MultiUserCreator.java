/**
 * $Id: MultiUserCreator.java 2823 2011-03-14 17:51:15Z john $
 */
package cl.k12.core.pages.admin.users;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

import org.apache.poi.ss.format.CellFormat;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.tapestry5.Asset;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.upload.services.UploadedFile;
import org.hibernate.Session;

import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.UserSessionState;
import cl.k12.core.model.entities.MultiUserCreationRegistry;
import cl.k12.core.services.FeedbackMessagesSupport;
import cl.k12.core.services.FileManager;
import cl.k12.core.services.SiteLoader;
import cl.k12.core.services.UserManager;
/**
 * @author john
 *
 */
public class MultiUserCreator {
	
	/*
	 * Por ahora solo hay un verification code, pero
	 * a futuro es posible que haya que tener uno por
	 * cada version conocida, y dependiendo de esto
	 * podria haber que tratarlo de manera distinta.
	 */
	private static final String VERIFICATION_CODE = "MUCF-11-k12-14";
	private static final double MIN_SUPPORTED_VERSION = 1.1; 
	private static final double MAX_SUPPORTED_VERSION = 1.1; 
	private static final String[] FIELDS = {"Nombre", "Apellido", "Rut", "Email", "Perfil", "Usuario", "Clave"};
	
	private static final String ABOUT_SHEET = "about";
	private static final String USERS_SHEET = "usuarios";
	
	@Environmental
	private FeedbackMessagesSupport feedbackMessagesSupport;

	@Inject
	private Messages messages;
	
	@Inject
	private FileManager fileManager;
	
	@Inject
	private Session session;
	
	@Inject
	private UserSessionState sessionState;
	
	@Inject
	private SiteLoader siteLoader;
	
	@Persist(PersistenceConstants.FLASH)
	private String errorMessage;
	
	@Inject
	@Path("carga_usuarios.xlsx")
	private Asset massiveUserCreationFile;
	
	@Property
	private UploadedFile uploadedMassiveUserCreationFile;
	
	private CellStyle okStyle;
	private CellStyle omitedStyle;
	private CellStyle failStyle;
	
	private int success;
	private int exists;
	private int fail;

	public String getMassiveUserCreationFileDownloadURL() {
		return massiveUserCreationFile.toClientURL();
	}
	
	public void onSuccess() {
		try {
			RealFile realFile = saveFile();
			
			File file = realFile.getFile();
			
			Workbook workbook = WorkbookFactory.create(new FileInputStream(file)); //new XSSFWorkbook();
			
			Sheet about = workbook.getSheet(ABOUT_SHEET);
			
			if (!isValidWorkbook(about)) {
				return;
			}
			Sheet theOne = workbook.getSheet(USERS_SHEET);
			if (!isTheOneSheet(theOne)) {
				return;
			}
			//aca podemos procesar la planilla
			success = 0;
			exists = 0;
			fail = 0;
			
			//TODO: procesar la planilla
			
			
			//y finalmente guardamos la planilla
			workbook.write(new FileOutputStream(file));
			//y el registro
			
			session.persist(new MultiUserCreationRegistry(realFile.getId(), success, exists, fail, siteLoader.getThisSite(), sessionState.getCurrentUser()));
			
		} catch (Exception e) {
			err("unknown",e.getMessage());
		}
		
	}
	
	void afterRender() {
		if (errorMessage != null) {
			feedbackMessagesSupport.error(errorMessage);
		}
	}
	
	private RealFile saveFile() throws FileTemporarilyUnavailableException {
		String fileName = uploadedMassiveUserCreationFile.getFileName();
		InputStream stream = uploadedMassiveUserCreationFile.getStream();
		String contentType = uploadedMassiveUserCreationFile.getContentType();
		int size = (int) uploadedMassiveUserCreationFile.getSize();

//		if (logger.isTraceEnabled()) {
//			logger.trace("Nombre del archivo a guardar: " + fileName);
//			logger.trace("Stream del archivo a guardar: " + stream);
//			logger.trace("Content type del archivo a guardar: " + contentType);
//			logger.trace("Tamaño del archivo a guardar: " + size);
//		}

		RealFile realFile = fileManager.createWithNullOwner(fileName, stream, contentType, size);
		
		return realFile;
	}
	
	private boolean isValidWorkbook(Sheet about) {
		if (about == null) {
			err("missing-about",ABOUT_SHEET);
			return false;
		}
		String verificationCode = null;
		double version = -1.0;
		
		Cell keyCell;
		String key;
		Cell valueCell;
		for (Row row : about) {
			keyCell = row.getCell(0);
			valueCell = row.getCell(1);
			key = simpleValue(keyCell).toLowerCase();
			
			if ("version".equals(key)) {
				if (valueCell.getCellType() == Cell.CELL_TYPE_NUMERIC) {
					version = valueCell.getNumericCellValue();
				}
			} else if ("verificationcode".equals(key)) {
				verificationCode = simpleValue(valueCell);
			}
		}
		if (MIN_SUPPORTED_VERSION > version || version > MAX_SUPPORTED_VERSION) {
			err("unsupported-version");
			return false;
		}
		if (!VERIFICATION_CODE.equals(verificationCode)) {
			err("wrong-verificationCode");
			return false;
		}
		return true;
		
	}
	private boolean isTheOneSheet(Sheet sheet) {
		//por ahora obtenemos la primera fila y
		//vemos si tiene los nombres de campos esperados
		if (sheet == null) {
			err("missing-sheet",USERS_SHEET);
			return false;
		}
		Row row = sheet.getRow(0);
		if (row == null) {
			err("wrong-sheet");
			return false;
		}
		Cell cell;
		String cellValue;
		for (int i = 0; i < FIELDS.length; i++) {
			cell = row.getCell(i);
			if (cell == null) {
				err("wrong-sheet");
				return false;
			}
			cellValue = simpleValue(cell);
			if (!FIELDS[i].equalsIgnoreCase(cellValue)) {
				err("wrong-sheet");
				return false;
			}
		}
		return true;
	}
	
	private void processRow(Row dataRow) {
		try {
			//Creamos el usuario

			if (dataRow != null) { //si el usuario ya existia
				exists++;
				for (Cell cell : dataRow) {
					cell.setCellStyle(omitedStyle);
				}
				return;
			} 
			
			success++;
			for (Cell cell : dataRow) {
				cell.setCellStyle(okStyle);
			}
		} catch (Exception e) {
			for (Cell cell : dataRow) {
				cell.setCellStyle(failStyle);
			}
			fail++;
		}
	}

	private void err(String key, Object... args) {
		if (args == null || args.length == 0) {
			errorMessage = messages.get(key);
		} else {
			errorMessage = messages.format(key, args);
		}
	}
	
	private static String simpleValue(Cell cell) {
		if (cell == null) {
			return "";
		}
		switch (cell.getCellType()) {
		case Cell.CELL_TYPE_NUMERIC:
			return String.valueOf(cell.getNumericCellValue());
		case Cell.CELL_TYPE_STRING:
			return cell.getStringCellValue();
		default:
			return "?";
		}
	}
	
	private static String value(Cell cell) {
		return CellFormat.GENERAL_FORMAT.apply(cell).text;
	}
	
}
