package cl.k12.core.services.impl;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.services.AssetSource;

import cl.k12.core.services.ImageAssetSource;

public final class ImageAssetSourceImpl implements ImageAssetSource {

	private AssetSource assetSource;
	
	public ImageAssetSourceImpl(AssetSource assetSource) {
		this.assetSource = assetSource;
	}

	public Asset getImage(String classPathURL) {
		return getImage(classPathURL,WellKnownImage.notFound128x128);
	}

	public Asset getImage(String classPathURL, WellKnownImage notFoundImageSize) {
		try {
			return assetSource.getClasspathAsset(classPathURL);
		} catch (RuntimeException e) {
			if (notFoundImageSize == null) {
				notFoundImageSize = WellKnownImage.notFound128x128;
			}
			return assetSource.getClasspathAsset(notFoundImageSize.getFileName());
		}
	}

}
