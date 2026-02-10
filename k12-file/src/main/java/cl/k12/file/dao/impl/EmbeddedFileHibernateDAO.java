package cl.k12.file.dao.impl;

import org.hibernate.Session;
import org.slf4j.Logger;

import cl.k12.core.exceptions.FileNotFoundException;
import cl.k12.core.exceptions.FileTemporarilyUnavailableException;
import cl.k12.core.exceptions.K12RuntimeException;
import cl.k12.core.exceptions.internal.AccessNotAllowedException;
import cl.k12.core.model.dao.impl.AbstractHibernateSitedDAO;
import cl.k12.core.services.FileManager;
import cl.k12.file.dao.EmbeddedFileDAO;
import cl.k12.file.entities.EmbeddedFile;

public class EmbeddedFileHibernateDAO extends AbstractHibernateSitedDAO<EmbeddedFile, Long> implements EmbeddedFileDAO {

	public EmbeddedFileHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}

	private FileManager fileManager;
	
	public void setFileManager(FileManager fileManager) {
		this.fileManager = fileManager;
	}
	
	@Override
	public EmbeddedFile doSave(EmbeddedFile entity) {
		if (entity.getFileId() == 0 && entity.getSourceFileId() != 0) {
			try {
				entity.setFileId(fileManager.copy(entity.getResource(), entity.getSourceFileId()));
			} catch (AccessNotAllowedException e) {
				throw new K12RuntimeException(e);
			} catch (FileTemporarilyUnavailableException e) {
				throw new K12RuntimeException(e);
			} catch (FileNotFoundException e) {
				throw new K12RuntimeException(e);
			}
		}
		return super.doSave(entity);
	}
}
