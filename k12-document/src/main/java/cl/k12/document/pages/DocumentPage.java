package cl.k12.document.pages;

import cl.k12.document.entities.Document;
import cl.k12.document.entities.VersionedDocumentData;
import cl.k12.document.ipages.IDocumentPage;

public class DocumentPage implements IDocumentPage {
	
	private Document document = null;
	private VersionedDocumentData versionedDocumentData = null;
	
	/* (non-Javadoc)
	 * @see cl.k12.document.pages.IDocumentPage#setDocument(cl.k12.document.entities.Document)
	 */
	public void setDocument(Document document) {
		this.document = document;
		versionedDocumentData = (VersionedDocumentData)document.getVersionedResourceData();
	}
	
	public Document getDocument() {
		return document;
	}
	
	public VersionedDocumentData getVersionedDocumentData() {
		return versionedDocumentData;
	}
}
