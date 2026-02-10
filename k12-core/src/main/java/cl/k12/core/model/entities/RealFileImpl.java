package cl.k12.core.model.entities;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.model.RealFile;

@Entity
@Table(name="RealFile")
public final class RealFileImpl extends RealFile {
	@Transient
	private static Logger log = LoggerFactory.getLogger(RealFileImpl.class);
	
	@Id
	@GeneratedValue
    private long id;

	@ManyToOne(optional=true)
    private Resource owner;

    @Column(nullable=false)
    private String contentType;
    
    @Basic(optional=true)
    private String filename = null;
    
	@Transient
	private File file = null;
    
    public RealFileImpl() {
    }

	@Override
    public long getId () {
	    return id;
	}

	@Override
    public String getContentType () {
        return contentType;
    }

	public void setContentType(String contentType) {
		this.contentType = contentType;
	}

	@Override
	public Resource getOwner () {
        return owner;
    }
	
	public void setOwner(Resource owner) {
		this.owner = owner;
	}

	@Override
	public String getName () {
		return filename;
	}
	
	public void setName (String newName) throws FileNotFoundException {
		if (filename == null) {
			filename = newName;
			return;
		}
		File original = getFile();
		filename = newName;
		loadFile();
		original.renameTo(getFile());
	}
	
	@Transient
	@Override
	public File getFile() throws FileNotFoundException {
		if (file == null) {
			loadFile();
		}
		if (!file.isFile()) {
			log.warn("No se encontro el archivo "+getId()+": "+file.getAbsolutePath());
			throw new FileNotFoundException(file.getAbsolutePath());
		}
		return file;
	}
	
	@Transient
	private File getFileNotChecked() {
		if (file == null) {
			loadFile();
		}
		return file;
	}
	
	private void loadFile() {
		file = findFile();// new File(getFullFileName());
	}
	
	public boolean setContent(InputStream input, int size) {
		InputStream in = input;
		OutputStream out = null;
		try {
			getFileNotChecked().getParentFile().mkdirs();
			out = new FileOutputStream(getFileNotChecked());
			byte[] buffer = new byte[1024];
			int length;
			while ((length = in.read(buffer)) != -1) {
				out.write(buffer,0,length);
			}
		} catch(IOException io) {
			return false;
		} finally {
			if (in != null) {
				try { 
					in.close(); 
				} catch (IOException whoCares) {
				}
			}
			if (out != null) {
				try { 
					out.close(); 
				} catch (IOException whoCares) {
				}
			}
		}
	    return true;
	}


	@Override
    public String toString() {
    	String a = "(";
    	a+= getId();
    	a+= ")";
    	a+= getContentType();
    	a+= ":";
    	a+= "(";
    	a+= getName() != null ? getFileNotChecked().getPath() : "null";
    	a+= ")";
    	a+= getName();
    	return a;
    }
}

