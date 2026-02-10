package cl.k12.core.services;

import org.apache.tapestry5.Asset;

public interface ImageAssetSource {

	static enum WellKnownImage {
		notFound16x16, 
		notFound32x32,
		notFound48x48, 
		notFound128x128;
		
		public String getFileName() {
			return "${core.images}/"+name()+".png";
		}
	}
	
	Asset getImage(String classPathURL);
	
	Asset getImage(String classPathURL, WellKnownImage notFoundImageSize);
}
