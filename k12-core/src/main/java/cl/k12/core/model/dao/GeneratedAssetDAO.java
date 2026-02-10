package cl.k12.core.model.dao;

import org.chenillekit.hibernate.daos.GenericDAO;

import cl.k12.core.model.entities.GeneratedAsset;

public interface GeneratedAssetDAO extends GenericDAO<GeneratedAsset, Integer> {

	public GeneratedAsset getByPath(String path);
}

