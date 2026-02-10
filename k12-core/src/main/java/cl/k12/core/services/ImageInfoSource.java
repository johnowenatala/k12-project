package cl.k12.core.services;

import java.awt.Point;
import java.io.InputStream;

public interface ImageInfoSource {
	public Point getImageDimensions(InputStream is);
	public int computeHeight(InputStream is, int maxHeight, int maxWidth);
	public int computeWidth(InputStream is, int maxHeight, int maxWidth);
	public int computeHeight(Point dimensions, int maxHeight, int maxWidth);
	public int computeWidth(Point dimensions, int maxHeight, int maxWidth);
	public int computeHeight(int height, int width, int maxHeight, int maxWidth);
	public int computeWidth(int height, int width, int maxHeight, int maxWidth);
}
