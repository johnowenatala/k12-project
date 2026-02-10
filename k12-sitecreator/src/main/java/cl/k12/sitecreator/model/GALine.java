/**
 * $Id: GALine.java 1953 2010-04-12 22:21:37Z john $
 */
package cl.k12.sitecreator.model;

import org.apache.tapestry5.upload.services.UploadedFile;

import cl.k12.core.model.entities.GeneratedAsset;

public final class GALine {
	private boolean use;
	private GeneratedAsset generatedAsset;
	private String resourceTemplateName;
	private UploadedFile file;
	private int reusedTemplateId;
	public int getReusedTemplateId() {
		return reusedTemplateId;
	}
	public void setReusedTemplateId(int reusedTemplateId) {
		this.reusedTemplateId = reusedTemplateId;
	}
	public void setUse(boolean use) {
		this.use = use;
	}
	public boolean isUse() {
		return use;
	}
	public UploadedFile getFile() {
		return file;
	}
	public GeneratedAsset getGeneratedAsset() {
		return generatedAsset;
	}
	public String getResourceTemplateName() {
		return resourceTemplateName;
	}
	public void setFile(UploadedFile file) {
		this.file = file;
	}
	public void setGeneratedAsset(GeneratedAsset generatedAsset) {
		this.generatedAsset = generatedAsset;
	}
	public void setResourceTemplateName(String resourceTemplateName) {
		this.resourceTemplateName = resourceTemplateName;
	}
}