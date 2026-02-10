package cl.k12.core.model.entities;

import javax.persistence.Basic;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import javax.persistence.Transient;

import org.apache.solr.analysis.ISOLatin1AccentFilterFactory;
import org.apache.solr.analysis.LowerCaseFilterFactory;
import org.apache.solr.analysis.SnowballPorterFilterFactory;
import org.apache.solr.analysis.StandardTokenizerFactory;
import org.apache.solr.analysis.WordDelimiterFilterFactory;
import org.apache.tapestry5.beaneditor.NonVisual;
import org.hibernate.search.annotations.Analyzer;
import org.hibernate.search.annotations.AnalyzerDef;
import org.hibernate.search.annotations.DocumentId;
import org.hibernate.search.annotations.Field;
import org.hibernate.search.annotations.Indexed;
import org.hibernate.search.annotations.IndexedEmbedded;
import org.hibernate.search.annotations.Parameter;
import org.hibernate.search.annotations.TokenFilterDef;
import org.hibernate.search.annotations.TokenizerDef;

import cl.k12.core.model.EducationTypeDeleteMe;

@Entity
@Indexed
@AnalyzerDef(name="customanalyzer",
        tokenizer = @TokenizerDef(factory = StandardTokenizerFactory.class),
        filters = {
                @TokenFilterDef(factory = ISOLatin1AccentFilterFactory.class),
                @TokenFilterDef(factory = LowerCaseFilterFactory.class),
                @TokenFilterDef(factory = WordDelimiterFilterFactory.class),
                @TokenFilterDef(factory = SnowballPorterFilterFactory.class, params = {
                    @Parameter(name="language", value= "Spanish" )
                })
})
@Analyzer(definition="customanalyzer")
@Deprecated
public final class SchoolInformation {

	@Id
	@GeneratedValue
	@NonVisual
	@DocumentId
	private int id;
	
	@OneToOne
	@NonVisual
	@IndexedEmbedded
	private Site site;
	
	@Column(length=7)
	@Field
	private String code;
	
	@Enumerated(EnumType.STRING)
	@Field
	private EducationTypeDeleteMe type;
	
	@Basic
	@Field
	private String detailType;

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public Site getSite() {
		return site;
	}

	public void setSite(Site site) {
		this.site = site;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public EducationTypeDeleteMe getType() {
		return type;
	}

	public void setType(EducationTypeDeleteMe type) {
		this.type = type;
	}

	public String getDetailType() {
		return detailType;
	}

	public void setDetailType(String detailType) {
		this.detailType = detailType;
	}
	
	@Transient
	public String getName() {
		return this.site.getName();
	}
		
}
