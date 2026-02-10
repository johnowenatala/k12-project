package cl.k12.core.ipages;

public interface IEmbeddedResourcePage {

	String getViewURI(long resourceId,long embeddedResourceId, Object... params);
	
	String getCreateURI(long resourceId,String adapterName,String embeddedResourceTypeName,short embeddedResourceTypeVersion);
}
