package cl.k12.core.model.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Basic;
import javax.persistence.Entity;
import javax.persistence.Lob;
import javax.persistence.OrderColumn;

import org.hibernate.annotations.CollectionOfElements;

import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.exceptions.DatabaseException;
import cl.k12.core.exceptions.UnhandleableException;
import cl.k12.core.model.EmbeddedResourceLanguageData;
import cl.k12.core.services.EmbeddedResourceManager;

@Deprecated
@Entity
public class TextEmbeddedResourceContainer extends EmbeddedResourceContainer implements Cloneable {

	@Lob
	@Basic
	private String ERLStringData;
	
	@Lob
	@CollectionOfElements
	@OrderColumn(name="textDataIndex",nullable=false)
	private List<String> textData = new ArrayList<String>();
	
	@Lob
	@Basic(optional=false)
	private String endTextData;

	public TextEmbeddedResourceContainer() {
		ERLStringData = "";
		endTextData = "";
	}
	
	public String getERLStringData() {
		return ERLStringData;
	}

	public void setERLStringData(String ERLStringData) {
		this.ERLStringData = ERLStringData;
	}
	
	public List<String> getTextData() {
		return textData;
	}
	
	public String getEndTextData() {
		return endTextData;
	}
	
	public void parse(EmbeddedResourceManager manager) throws CantHandleEmbeddedResourceTypeException, UnhandleableException, DatabaseException {
		List<EmbeddedResourceLanguageData> parsedData = EmbeddedResourceLanguageData.parse(ERLStringData);
		StringBuilder newERLStringData = new StringBuilder();
		List<EmbeddedResource> embeddedResources = new ArrayList<EmbeddedResource>();
		List<String> newTextData = new ArrayList<String>();
		String newEndTextData = "";
		EmbeddedResource embeddedResource;
		int index = 0;
		//aca cuento con que todos tendran ER salvo el ultimo
		for (EmbeddedResourceLanguageData embeddedResourceLanguageData : parsedData) {
			if (embeddedResourceLanguageData.hasEmbeddedResource()) {
				embeddedResource = manager.get(embeddedResourceLanguageData.getEmbeddedResourceId());
				embeddedResource.setEmbeddedResourceContainer(this);
				embeddedResource.setEmbeddedResourceIndex(index);
				embeddedResources.set(index,embeddedResource);
				newTextData.set(index, embeddedResourceLanguageData.getTextData());
			} else {
				newEndTextData = embeddedResourceLanguageData.getTextData();
			}
			newERLStringData.append(embeddedResourceLanguageData.getERLString());
			index++;
		}
		/*
		 * TODO: revisar el tema del borrado. La mejor solucion actualmente es:
		 * -cuando cree un ER, este se crea con una fecha de vencimiento.
		 * -al guardar un R,VRD, los ERs que de verdad se ocupan se marcan con fecha
		 * de vencimiento = null. Los ERs que no se ocupan, se eliminan con este metodo.
		 * -luego, el recolector de basura pasara eliminando todos los ERs vencidos.
		 */
		//ahora elimino los ER creados que no esten en esta lista
		//manager.deleteOrphans(this, embeddedResources);
		
		// OJO: aca podria faltar sincronizacion!
		setEmbeddedResources(embeddedResources);
		textData = newTextData;
		endTextData = newEndTextData;
		ERLStringData = newERLStringData.toString();
	}
	
	
}
