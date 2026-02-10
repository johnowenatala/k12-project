/**
 * $Id: Migration_27.java 2696 2011-01-11 18:52:52Z john $
 * Based on Migration_27.java 2695 2011-01-11 18:44:48Z john
 */
package cl.k12.migrations;

import java.io.File;
import java.io.FileNotFoundException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.text.Format;

import cl.k12.migrations.TransactionalK12Migration;

/**
 * Actualiza los campos de las fotos del álbum de fotos (principalmente para añadir nuevos datos)
 * @author raul
 *
 */
public class Migration_27 extends TransactionalK12Migration {

	private static final String TABLE_PHOTO_ALBUM_IMAGE_DATA = "PhotoAlbumImageData";

	@Override
	public void realUp() throws Exception {
		dropColumn("showImage", TABLE_PHOTO_ALBUM_IMAGE_DATA);
		dropColumn("unpublishedDescription", TABLE_PHOTO_ALBUM_IMAGE_DATA);
		addColumn(column("author_id", INTEGER, notnull()), TABLE_PHOTO_ALBUM_IMAGE_DATA);
		addColumn(column("createdAt", TIMESTAMP, notnull()), TABLE_PHOTO_ALBUM_IMAGE_DATA);
		addColumn(column("updatedAt", TIMESTAMP), TABLE_PHOTO_ALBUM_IMAGE_DATA);
		addColumn(column("deleted", BIT, notnull()), TABLE_PHOTO_ALBUM_IMAGE_DATA);
		
		conn().createStatement().executeUpdate("UPDATE PhotoAlbumImageData AS pi SET author_id = ( " +
					"SELECT rp.owner_id " +
					"FROM PhotoAlbum_PhotoAlbumImageData ppi, Resource r, ResourcePermission rp " +
					"WHERE ppi.imagesData_id = pi.id AND ppi.PhotoAlbum_id = r.id AND rp.id = r.permission_id " +
				") " +
				"WHERE author_id = 0");
	}

	@Override
	public void realDown() throws Exception {
		dropColumn("deleted", TABLE_PHOTO_ALBUM_IMAGE_DATA);
		dropColumn("updatedAt", TABLE_PHOTO_ALBUM_IMAGE_DATA);
		dropColumn("createdAt", TABLE_PHOTO_ALBUM_IMAGE_DATA);
		dropColumn("author_id", TABLE_PHOTO_ALBUM_IMAGE_DATA);
		addColumn(column("unpublishedDescription", LONGVARCHAR), TABLE_PHOTO_ALBUM_IMAGE_DATA, "height");
		addColumn(column("showImage", BIT, notnull()), TABLE_PHOTO_ALBUM_IMAGE_DATA, "height");
	}
	
	public static void main(String[] args) {
		
		try {
			new CreationDateObtainer().run();
		} catch (Exception e) {
			e.printStackTrace();
		}
		
	}

}

class CreationDateObtainer {
	
	private Connection conn;

	private static final String sql = "SELECT p.id AS photoId, UNIX_TIMESTAMP(p.createdAt) AS photoDate, rf.owner_id AS resourceId, rf.id AS fileId, rf.filename AS fileName " +
			"FROM PhotoAlbumImageData p, EmbeddedFile ef, RealFile rf " +
			"WHERE p.image_id = ef.id AND ef.fileId = rf.id ";
	
	private static final String updateSql = "UPDATE PhotoAlbumImageData SET createdAt = ? WHERE id = ?";
	
	private static final String updateOthersSql = "UPDATE PhotoAlbumImageData SET createdAt = '2008-11-05 00:00:00' WHERE UNIX_TIMESTAMP(createdAt) = 0";
	
	void run() throws Exception {
		ResultSet r = conn().createStatement().executeQuery(sql);
		PreparedStatement p = conn().prepareStatement(updateSql);
		long photoDate;
		long photoId;
		int okCount = 0;
		int alreadyDated = 0;
		int wtfCount = 0;
		int total = 0;
		while (r.next()) {
			total++;
			photoId = r.getLong("photoId");
			photoDate = r.getLong("photoDate");
			if (photoDate != 0) {
				alreadyDated++;
				continue;
			}
			try {
				p.setTimestamp(1, new Timestamp(findFile(r.getLong("resourceId"), r.getLong("fileId"), r.getString("fileName")).lastModified()));
				p.setLong(2, photoId);
				int q = p.executeUpdate();
				if (q != 1) {
					wtfCount++;
					throw new Exception("Se actualizaron " + q + " tuplas.");
				}
				okCount++;
			} catch (Exception e) {
				System.err.println("ERROR: " + photoId + ". " + e.getMessage());
			}
		}
		try {
			int q = conn().createStatement().executeUpdate(updateOthersSql);
			System.out.println(q + " updated.");
		} catch (Exception e) {
			System.err.println("ERROR: Updating all other dates failed!");
		}
		System.out.println("SUMMARY: " + okCount + "/" + total + "success. " + alreadyDated + " already dated. " + wtfCount + " wtf.");
	}
	
	protected File findFile(long resourceId, long fileId, String fileName) throws FileNotFoundException {
		String parentDirectoryFilename = "/var/k12files/" + getReferenceIdDir(resourceId);
		String fileStart = fileId + "_";
		File parentDirectory = new File(parentDirectoryFilename);
		File defaultFile = new File(parentDirectoryFilename + "/" + fileStart + fileName);
		if (parentDirectory.exists() && !defaultFile.isFile()) {
			String[] filenames = parentDirectory.list();
			for (String localFilename : filenames) {
				if (localFilename.startsWith(fileStart)) {
					return new File(parentDirectoryFilename + "/" + localFilename);
				}
			}
		}
		if (!defaultFile.isFile()) {
			throw new FileNotFoundException("No encontré el archivo:" + defaultFile.getPath());
		}
		return defaultFile;
	}
	
	protected static final Format dir0format = new DecimalFormat("000xxx");
	
	protected static String getReferenceIdDir(long rid) {
		return dir0format.format(rid / 1000) + "/" + rid;
	}
	
	private Connection conn() throws SQLException {
		if (conn == null) {
			conn = DriverManager.getConnection("jdbc:mysql://database:3306/k12bd?user=k12bd&password=arbol&characterEncoding=utf8");
		}
		return conn;
	}
}
