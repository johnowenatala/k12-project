package cl.k12.news.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;
import javax.persistence.OrderBy;

import cl.k12.core.model.entities.Resource;

@Entity
public class News extends Resource {
	
	private String title;
	
	private String description;
	
	private boolean supportComments = true;
	
	private boolean supportAnonymousComments = false;
	
	@OneToMany(fetch=FetchType.LAZY,mappedBy="newsParent")
	@OrderBy("publishedDate DESC")
	private List<NewsPost> posts = new ArrayList<NewsPost>();

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<NewsPost> getPosts() {
		return posts;
	}

	public void setPosts(List<NewsPost> posts) {
		this.posts = posts;
	}

	@Override
	public boolean isVersioned() {
		return false;
	}
	
	@Override
	public Object clone() throws CloneNotSupportedException {
		return super.clone();
	}

	public void setSupportComments(boolean supportComments) {
		this.supportComments = supportComments;
	}

	public boolean isSupportComments() {
		return supportComments;
	}

	public void setSupportAnonymousComments(boolean supportAnonymousComments) {
		this.supportAnonymousComments = supportAnonymousComments;
	}

	public boolean isSupportAnonymousComments() {
		return supportAnonymousComments;
	}
}
