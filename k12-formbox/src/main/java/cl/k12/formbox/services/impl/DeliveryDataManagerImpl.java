package cl.k12.formbox.services.impl;

import cl.k12.core.exceptions.CantHandleEmbeddedResourceTypeException;
import cl.k12.core.services.DAOFactory;
import cl.k12.core.services.EmbeddedResourceManager;
import cl.k12.file.entities.EmbeddedFile;
import cl.k12.formbox.dao.DeliveryDataDAO;
import cl.k12.formbox.dao.impl.DeliveryDataHibernateDAO;
import cl.k12.formbox.entities.DeliveryData;
import cl.k12.formbox.services.DeliveryDataManager;

public class DeliveryDataManagerImpl implements DeliveryDataManager {

	private EmbeddedResourceManager embeddedResourceManager;
	private DAOFactory factory;

	private DeliveryDataDAO deliveryDataDAO;

	public DeliveryDataManagerImpl(DAOFactory factory, EmbeddedResourceManager embeddedResourceManager) {
		this.embeddedResourceManager = embeddedResourceManager;
		this.factory = factory;

		this.deliveryDataDAO = factory.getSitedDAO(DeliveryDataHibernateDAO.class);

	}

	@Override
	public void delete(DeliveryData deliveryData) {
		EmbeddedFile embeddedFile = deliveryData.getFile();
		try {
			// Esto puede causar un problema por la restriccion NOT NULL.
			deliveryData.setFile(null);
			factory.flush();
			embeddedResourceManager.delete(embeddedFile);
		} catch (CantHandleEmbeddedResourceTypeException e) {
			deliveryData.setFile(embeddedFile);
			factory.flush();
			return;
		}
		deliveryDataDAO.doDelete(deliveryData);
	}

}
