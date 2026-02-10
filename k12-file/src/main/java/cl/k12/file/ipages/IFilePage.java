package cl.k12.file.ipages;

import cl.k12.file.entities.File;

public interface IFilePage {

	/* (non-Javadoc)
	 * @see cl.k12.document.pages.IDocumentPage#setDocument(cl.k12.document.entities.Document)
	 */
	public abstract void setFile(File file);

}