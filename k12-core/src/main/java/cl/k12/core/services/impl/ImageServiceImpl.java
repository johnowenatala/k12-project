/**
 * $Id: ImageServiceImpl.java 2470 2010-11-05 20:44:23Z john $
 */
package cl.k12.core.services.impl;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.metadata.IIOMetadata;
import javax.imageio.plugins.jpeg.JPEGImageWriteParam;

import org.apache.commons.io.FileUtils;

import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.model.RealFile;
import cl.k12.core.model.RealFileImageOutputStream;
import cl.k12.core.model.ShadowRealFile;
import cl.k12.core.model.entities.RealFileImpl;
import cl.k12.core.services.ImageInfoSource;
import cl.k12.core.services.ImageService;

/**
 * @author john
 * 
 */
public class ImageServiceImpl implements ImageService {

	private float quality = 0.9f;

	private ImageInfoSource imageInfoSource;

	public ImageServiceImpl(ImageInfoSource imageInfoSource) {
		this.imageInfoSource = imageInfoSource;
	}

	@Override
	public boolean isGIFContentType(String contentType) {
		return "image/gif".equalsIgnoreCase(contentType);
	}
	
	@Override
	public boolean isPNGContentType(String contentType) {
		return "image/png".equalsIgnoreCase(contentType)
				|| "image/x-png".equalsIgnoreCase(contentType);
	}
	
	@Override
	public boolean isJPGContentType(String contentType) {
		return "image/jpeg".equalsIgnoreCase(contentType)
		|| "image/pjpeg".equalsIgnoreCase(contentType);
	}
	
	@Override
	public void scaleImage(RealFile source, RealFile output, int maxWidth, int maxHeight) throws FileNotFoundException, IOException {
		BufferedImage sourceImage = ImageIO.read(source.getContent());

		int width = sourceImage.getWidth(null);
		int height = sourceImage.getHeight(null);

		if (width <= maxWidth && height <= maxHeight) {
			// el mismo archivo
			sameFile(source, output);
			return;
		}

		int imageType;
		String encoderName;
		if (sourceImage.getTransparency() == Transparency.OPAQUE) {
			imageType = BufferedImage.TYPE_INT_RGB;
		} else {
			//hay alpha!
			imageType = BufferedImage.TYPE_INT_ARGB;			
		}
		if (isPNGContentType(source.getContentType())) {
			encoderName = "PNG";
		} else if (isGIFContentType(source.getContentType())) {
			encoderName = "GIF";
		} else {
			encoderName = "JPEG";
		}
		
		// calculemos el tamanio a lograr
		int desiredHeight = imageInfoSource.computeHeight(height, width, maxHeight, maxWidth);

		// ahora el resize
		double imageRatio = (double) width / height;

		BufferedImage thumbImage = sourceImage;
		Graphics2D graphics2D;

		while (height != desiredHeight) {

			height = Math.max(height / 2, desiredHeight);
			width = (int) (height * imageRatio);

			thumbImage = new BufferedImage(width, height, imageType);
			graphics2D = thumbImage.createGraphics();
			graphics2D.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			graphics2D.drawImage(sourceImage, 0, 0, width, height, null);
			graphics2D.dispose();

			sourceImage = thumbImage;
		}

		// finalmente la calidad deseada

		ImageWriter encoder = (ImageWriter) ImageIO.getImageWritersByFormatName(encoderName).next();

		JPEGImageWriteParam param = new JPEGImageWriteParam(null);
		param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
		param.setCompressionQuality(quality);
		

		encoder.setOutput(new RealFileImageOutputStream(output));
		try {
			encoder.write((IIOMetadata) null, new IIOImage(thumbImage, null, null), param);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}

	}

	/**
	 * Maneja el caso especial de que el thumb sea exactamente el mismo archivo.
	 * 
	 * @param source
	 * @param destiny
	 * @throws FileNotFoundException
	 *             si no existe el archivo de origen
	 * @throws IOException
	 */
	private void sameFile(RealFile source, RealFile destiny) throws FileNotFoundException, IOException {
		File sourceFile = null, destinyFile = null;

		if (source instanceof RealFileImpl) {
			sourceFile = ((RealFileImpl) source).getFile();
		} else if (source instanceof ShadowRealFile) {
			sourceFile = ((ShadowRealFile) source).getFile();
		}
		if (destiny instanceof RealFileImpl) {
			destinyFile = ((RealFileImpl) destiny).getFile();
		} else if (destiny instanceof ShadowRealFile) {
			destinyFile = ((ShadowRealFile) destiny).getFile();
		}

		// copiamos
		FileUtils.copyFile(sourceFile, destinyFile);
	}
}
