package cl.k12.core.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.Format;

import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.model.entities.Resource;

public abstract class RealFile {
	
	private static String fileLocation;
	
	public static void setFileLocation(String fileLocation) {
		RealFile.fileLocation = fileLocation;
	}

	public abstract long getId();

	public abstract String getContentType();
	
	public abstract Resource getOwner();
	
	public abstract String getName();

	public boolean exists() {
		try {
			File f = getFile();
			return f != null && f.exists(); 
		} catch (FileNotFoundException e) {
			return false;
		}
	}
	
	public long getSize() throws FileNotFoundException {
		if (getName() != null) {
    		return getFile().length();
    	}
    	return 0;
	}

	public void delete() throws FileNotFoundException {
		if (getName() != null) {
			File f = getFile();
			if (f.delete()) {
				f = f.getParentFile();
				while (f != null && f.isDirectory() && f.listFiles().length == 0) {
					f.delete();
					f = f.getParentFile();
				}
			} else {
				f.deleteOnExit();
			}
		}
	}

	public InputStream getContent() throws FileNotFoundException {
		if (getName() != null) {
			try {
				return new FileInputStream(getFile());
			} catch (java.io.FileNotFoundException e) {
				throw new FileNotFoundException();
			}
		}
		throw new FileNotFoundException("No such file");
	}
	
	public abstract File getFile() throws FileNotFoundException;
	
	protected String getPrefix() {
		return "";
	}
	
	protected File findFile() {
		String parentDirectoryFilename = fileLocation + "/" + getReferenceIdDir(getOwner(), getId());
		String fileStart = getPrefix() + getId() + "_";
		File parentDirectory = new File(parentDirectoryFilename);
		File defaultFile = new File(parentDirectoryFilename + "/" + fileStart + getName());
		if (parentDirectory.exists() && !defaultFile.isFile()) {
			String[] filenames = parentDirectory.list();
			for (String localFilename : filenames) {
				if (localFilename.startsWith(fileStart)) {
					return new File(parentDirectoryFilename + "/" + localFilename);
				}
			}
		}
		return defaultFile;
	}

	protected static final Format dir0format = new DecimalFormat("000xxx");
	
	protected static final String orphansDir = "orphans/"; 

	protected static String getReferenceIdDir(Resource owner, long localId) {
		long rid = owner != null ? owner.getId() : 0;
		if (rid != 0) {
			return dir0format.format(rid / 1000) + "/" + rid;
		} else {
			rid = localId;
			return orphansDir + dir0format.format(rid / 1000);
		}
	}
}