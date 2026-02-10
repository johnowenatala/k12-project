package cl.k12.core.model.dao;

import java.util.List;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.SchoolInformation;

public interface SchoolInformationDAO extends GenericDAO<SchoolInformation,Integer> {

	public List<SchoolInformation> find(String search);
}
