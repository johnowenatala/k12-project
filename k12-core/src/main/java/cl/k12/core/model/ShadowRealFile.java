/**
 * $Id: ShadowRealFile.java 2462 2010-11-03 21:52:21Z john $
 */
package cl.k12.core.model;

import java.io.File;

import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.model.entities.Resource;

/**
 * @author john
 *
 */
public class ShadowRealFile extends RealFile {

	private RealFile sourceRealFile;
	
	private String prefix;
	
	private File file;
	
	/**
	 * 
	 * @param realFile
	 * @param prefix
	 * @throws IllegalArgumentException Si realfile es nulo o si el prefijo es invalido. Ver {@link #setPrefix(String)}
	 */
	public ShadowRealFile(RealFile realFile, String prefix) throws IllegalArgumentException {
		if (realFile == null) {
			throw new IllegalArgumentException("Must provide the original real file");
		}
		this.sourceRealFile = realFile;
		setPrefix(prefix);
	}
	
	@Override
	public long getId() {
		return sourceRealFile.getId();
	}
	
	@Override
	public String getContentType() {
		return sourceRealFile.getContentType();
	}
	
	@Override
	public Resource getOwner() {
		return sourceRealFile.getOwner();
	}
	
	@Override
	public String getName() {
		return sourceRealFile.getName();
	}

	@Override
	protected String getPrefix() {
		return prefix;
	}

	@Override
	public File getFile() throws FileNotFoundException {
		if (file == null) {
			loadFile();
		}
		return file;
	}

	public void loadFile() {
		uncheckedLoadFile();
	}
	
//	public OutputStream getContentToWrite() throws FileNotFoundException {
//		uncheckedLoadFile();
//		if (getName() != null) {
//			try {
//				return new FileOutputStream(getFile());
//			} catch (java.io.FileNotFoundException e) {
//				throw new FileNotFoundException();
//			}
//		}
//		throw new FileNotFoundException("No such file");
//	}
	
	/**
	 * Setea el prefijo. Este debe ser no nulo, no vacio y comenzar
	 * con una letra.
	 * @throws IllegalArgumentException Si el prefijo es invalido.
	 */
	private void setPrefix(String prefix) throws IllegalArgumentException {
		if (prefix == null || prefix.isEmpty() || !Character.isLetter(prefix.charAt(0))) {
			throw new IllegalArgumentException("Must provide a valid prefix");
		}
		if (!prefix.endsWith("_")) {
			prefix = prefix + "_";
		}
		this.prefix = prefix;
	}
	
	private void uncheckedLoadFile() {
		file = findFile();
	}
	
	public boolean isEquivalent(ShadowRealFile other) {
		try {
			return this == other || (other != null && getFile() != null && other.getFile() != null && getFile().equals(other.getFile()));
		} catch (FileNotFoundException e) {
			return false;
		} 
	}
}
