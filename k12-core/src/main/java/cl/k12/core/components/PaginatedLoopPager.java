/**
 * $Id: PaginatedLoopPager.java 2293 2010-08-25 16:20:29Z raul $
 */
package cl.k12.core.components;

import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.Link;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.dom.Element;
import org.apache.tapestry5.grid.GridDataSource;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.ClientBehaviorSupport;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.services.internal.CoreConstants;

/**
 * @author raul Generates a series of links used to jump to a particular page
 *         index within the overall data set.
 */
public class PaginatedLoopPager {
	/**
	 * The source of the data displayed by the paginatedLoop (this is used to
	 * determine {@link GridDataSource#getAvailableRows() how many rows are
	 * available}, which in turn determines the page count).
	 */
	@Parameter(required = true)
	private GridDataSource source;

	/**
	 * The number of rows displayed per page.
	 */
	@Parameter(required = true)
	private int rowsPerPage;

	/**
	 * The current page number (indexed from 1).
	 */
	@Parameter(required = true)
	private int currentPage;

	/**
	 * Number of pages before and after the current page in the range. The pager
	 * always displays links for 2 * range + 1 pages, unless that's more than
	 * the total number of available pages.
	 */
	@Parameter("3")
	private int range;

	/**
	 * If not null, then each link is output as a link to update the specified
	 * zone.
	 */
	@Parameter
	private String zone;

	private int maxPages;

	@Inject
	private ComponentResources resources;

	@Inject
	private Messages messages;

	@Environmental
	private ClientBehaviorSupport clientBehaviorSupport;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	void beginRender(MarkupWriter writer) {
		int availableRows = source.getAvailableRows();

		maxPages = ((availableRows - 1) / rowsPerPage) + 1;

		if (maxPages < 2)
			return;

		writer.element("div", "class", "paginatedLoopFoot");
		writer.element("div", "class", "pagination");

		int low = currentPage - range;
		int high = currentPage + range;

		if (low < 1) {
			low = 1;
			high = 2 * range + 1;
		}
		if (high > maxPages) {
			high = maxPages;
			low = Math.max(high - 2 * range, 1);
		}

		writePageLink(writer, 1, messages.get("first-page"), "first");

		writePageLink(writer, currentPage > 1 ? currentPage - 1 : 1, messages.get("previous-page"), null);

		for (int i = low; i <= high; i++)
			writePageLink(writer, i, null, "page");

		writePageLink(writer, currentPage < maxPages ? currentPage + 1 : maxPages, messages.get("next-page"), null);

		writePageLink(writer, maxPages, messages.get("last-page"), "last");

		writer.end();
		writer.end();
	}

	private void writePageLink(MarkupWriter writer, int pageIndex, String label, String cssClass) {
		String newLabel = label == null || label.isEmpty() ? Integer.toString(pageIndex) : label;

		if (pageIndex == currentPage) {
			writer.element("span", "class", label == null || label.isEmpty() ? "current" : cssClass);
			writer.write(newLabel);
			writer.end();
			return;
		}

		Object[] context = zone == null ? new Object[] { pageIndex } : new Object[] { pageIndex, zone };

		Link link = resources.createEventLink(EventConstants.ACTION, context);

		Element element = writer.element("a", "href", link, "title", messages.format("goto-page",
				pageIndex), "class", cssClass);
		writer.write(newLabel);
		writer.end();

		if (zone != null) {
			String id = javaScriptSupport.allocateClientId(resources);

			element.attribute("id", id);

			clientBehaviorSupport.linkZone(id, zone, link);
		}

	}

	/**
	 * Normal, non-Ajax event handler.
	 */
	void onAction(int newPage) {
		//TODO verificar que no se salga de rango. Es dificil pues el source es null en este momento.
		//currentPage = currentPage > maxPages ? maxPages : (currentPage < 1 ? 1 : newPage);  
		currentPage = newPage;  
	}

	/**
	 * Ajax event handler, passing the zone along.
	 */
	boolean onAction(int newPage, String zone) {
		onAction(newPage);

		resources.triggerEvent(CoreConstants.IN_PLACE_UPDATE_EVENT_NAME, new Object[] { zone }, null);

		return true; // abort event
	}
}
