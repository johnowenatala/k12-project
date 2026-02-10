package cl.k12.formbox.services;

import org.apache.tapestry5.hibernate.annotations.CommitAfter;

import cl.k12.formbox.entities.DeliveryData;

public interface DeliveryDataManager {

	@CommitAfter
	void delete(DeliveryData deliveryData);

}
