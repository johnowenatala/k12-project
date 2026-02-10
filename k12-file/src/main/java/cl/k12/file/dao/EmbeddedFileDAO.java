package cl.k12.file.dao;

import cl.k12.core.model.dao.SitedGenericDAO;
import cl.k12.core.services.FileManager;
import cl.k12.file.entities.EmbeddedFile;

public interface EmbeddedFileDAO extends SitedGenericDAO<EmbeddedFile, Long> {

	public void setFileManager(FileManager fileManager);
}
