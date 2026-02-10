/**
 * 
 */
package cl.k12.docrequest.model;

import cl.k12.docrequest.model.entities.DocRequestType;


public class SelectableDocumentType{
	private Long documentTypeId;
	private String documentTypeName;
	private boolean checked;
	private String comment;
	
	public static final SelectableDocumentType DUMMY = new SelectableDocumentType(){
		@Override
		public boolean isChecked() {
			return false;
		}
	};
	
	private SelectableDocumentType(){}

	public SelectableDocumentType(DocRequestType documentType) {
		this.documentTypeName = documentType.getName();
		this.documentTypeId = documentType.getId();
		this.checked = false;
		this.comment = "";
	}

	public boolean isChecked() {
		return checked;
	}

	public void setChecked(boolean checked) {
		this.checked = checked;
	}

	public void setDocumentType(DocRequestType documentType) {
		this.documentTypeName = documentType.getName();
		this.documentTypeId = documentType.getId();
	}

	public String getDocumentTypeName() {
		return documentTypeName;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public String getComment() {
		return comment;
	}


	public Long getDocumentTypeId() {
		return documentTypeId;
	}
}