package cl.k12.news.pages;

import java.text.Format;
import java.util.ArrayList;
import java.util.List;

import org.apache.tapestry5.Asset;
import org.apache.tapestry5.annotations.Path;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.ioc.annotations.Inject;

import cl.k12.core.util.FormatUtils;
import cl.k12.news.entities.News;
import cl.k12.news.entities.NewsPost;
import cl.k12.news.ipages.INewsPage;

public class NewsPage implements INewsPage {
	
	private News news = null;
	
	@SuppressWarnings("unused")
	@Property(write=false)
	private NewsPost currentPost;
	
	@SuppressWarnings("unused")
	@Inject
	@Path("${news.css}/news.css")
	@Property(write=false)
	private Asset newsCss;
	
	@Property
	private boolean atLeastOnePost = false;
	
	public void setCurrentPost(NewsPost currentPost) {
		this.currentPost = currentPost;
		if(!atLeastOnePost && currentPost.isPublished()) {
			atLeastOnePost = true;
		}
	}
	
	public void setNews(News news) {
		this.news = news;
	}
	
	public News getNews() {
		return news;
	}
	
	public List<NewsPost> getNewsPosts() {
		List<NewsPost> posts = new ArrayList<NewsPost>();
		for (NewsPost newsPost : news.getPosts()) {
			if (newsPost.isPublished()) {
				posts.add(newsPost);
			}
		}
		return posts;
	}
	
	public Format getDateFormat() {
		return FormatUtils.getLongDateTimeFormat();
	}
	
}
