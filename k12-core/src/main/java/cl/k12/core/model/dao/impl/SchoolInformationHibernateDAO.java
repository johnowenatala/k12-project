package cl.k12.core.model.dao.impl;

import java.util.List;

import org.apache.lucene.queryParser.MultiFieldQueryParser;
import org.apache.lucene.search.Query;
import org.apache.lucene.util.Version;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.search.FullTextSession;
import org.hibernate.search.Search;
import org.slf4j.Logger;

import cl.k12.core.model.dao.SchoolInformationDAO;
import cl.k12.core.model.entities.SchoolInformation;

public final class SchoolInformationHibernateDAO extends AbstractHibernateDAO<SchoolInformation, Integer> implements SchoolInformationDAO {

	public SchoolInformationHibernateDAO(Logger logger, Session session) {
		super(logger, session);
	}
	
	@SuppressWarnings("unchecked")
	public void indexAll() {
		org.hibernate.classic.Session s = session.getSessionFactory().openSession();
		FullTextSession fullTextSession = Search.getFullTextSession(s);
		Transaction tx = fullTextSession.beginTransaction();
		List<SchoolInformation> all = s.createQuery("from SchoolInformation").list();

		for (SchoolInformation schoolInformation : all) {
			fullTextSession.index(schoolInformation);
		}

		tx.commit();
	}

	@SuppressWarnings("unchecked")
	public List<SchoolInformation> find(String search) {
		try {
			org.hibernate.classic.Session s = session.getSessionFactory().openSession();
			FullTextSession fullTextSession = Search.getFullTextSession(s);
			Transaction tx = fullTextSession.beginTransaction();
	
			// create native Lucene query
			String[] fields = new String[]{"site.name","code", "type", "detailType"};
			MultiFieldQueryParser parser = new MultiFieldQueryParser(Version.LUCENE_30, fields, fullTextSession.getSearchFactory().getAnalyzer(SchoolInformation.class));
			Query query = parser.parse( search );
	
			// wrap Lucene query in a org.hibernate.Query
			org.hibernate.Query hibQuery = fullTextSession.createFullTextQuery(query, SchoolInformation.class);
	
			// execute search
			List<SchoolInformation> result = hibQuery.list();
			  
			tx.commit();
			s.close();
			return result;
		} catch (Exception e) {
			throw new HibernateException(e);
		}
	}
}
