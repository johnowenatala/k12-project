package cl.k12.core.services.impl;

import java.awt.Point;
import java.io.IOException;
import java.io.InputStream;

import cl.k12.core.model.ImageInfo;
import cl.k12.core.services.ImageInfoSource;

public class ImageInfoSourceImpl implements ImageInfoSource {

	public Point getImageDimensions(InputStream is) {
		try {
			ImageInfo ii = new ImageInfo();
			ii.setInput(is);
			ii.setDetermineImageNumber(true);
			ii.setCollectComments(false);
			if(ii.check()) {
				
				return new Point(ii.getWidth(),ii.getHeight());
			} else {
				//tirar error
				throw new RuntimeException();
			}
		} finally {
			if (is != null) {
				try {
					is.close();
				} catch (IOException e) {
				}
			}
		}
		
	}

	public int computeHeight(InputStream is, int maxHeight, int maxWidth) {
		Point p = getImageDimensions(is);
		return computeHeight(p, maxHeight, maxWidth);
	}

	public int computeWidth(InputStream is, int maxHeight, int maxWidth) {
		Point p = getImageDimensions(is);
		return computeWidth(p, maxHeight, maxWidth);
	}

	public int computeHeight(Point dimensions, int maxHeight, int maxWidth) {
		return computeHeight(dimensions.y, dimensions.x, maxHeight, maxWidth);
	}

	public int computeWidth(Point dimensions, int maxHeight, int maxWidth) {
		return computeWidth(dimensions.y, dimensions.x, maxHeight, maxWidth);
	}

	/* (non-Javadoc)
	 * @see cl.k12.core.services.ImageInfoSource#computeHeight(int, int, int, int)
	 */
	@Override
	public int computeHeight(int height, int width, int maxHeight, int maxWidth) {
		if(width <= maxWidth && height <= maxHeight) {
			return height;
		}
		if( (double)width/maxWidth > (double)height/maxHeight) {
			return (int)Math.round((double)height*maxWidth/width);
		} else {
			return maxHeight;
		}
	}
	/* (non-Javadoc)
	 * @see cl.k12.core.services.ImageInfoSource#computeWidth(int, int, int, int)
	 */
	@Override
	public int computeWidth(int height, int width, int maxHeight, int maxWidth) {
		if(width <= maxWidth && height <= maxHeight) {
			return (int)width;
		}
		if((double)width/maxWidth > (double)height/maxHeight) {
			return maxWidth;
		} else {
			return (int)Math.round((double)width*maxHeight/height);
		}
	}
	
}
