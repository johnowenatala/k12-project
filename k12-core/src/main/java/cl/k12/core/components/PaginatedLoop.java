package cl.k12.core.components;

import java.io.IOException;
import java.util.List;

import org.apache.tapestry5.BindingConstants;
import org.apache.tapestry5.Block;
import org.apache.tapestry5.ComponentAction;
import org.apache.tapestry5.ComponentResources;
import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Environmental;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Parameter;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SupportsInformalParameters;
import org.apache.tapestry5.corelib.components.Any;
import org.apache.tapestry5.grid.GridDataSource;
import org.apache.tapestry5.grid.SortConstraint;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.ClientBehaviorSupport;
import org.apache.tapestry5.services.ComponentEventResultProcessor;
import org.apache.tapestry5.services.FormSupport;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.services.internal.CoreConstants;

@SupportsInformalParameters
public class PaginatedLoop {

	/**
	 * The source of data for the {@link PaginatedLoop} to display. This will usually be a List
	 * or array but can also be an explicit {@link GridDataSource}. For Lists
	 * and object arrays, a GridDataSource is created automatically as a wrapper
	 * around the underlying List.
	 */
	@Parameter(required = true, autoconnect = true)
	private GridDataSource source;

	/**
	 * A wrapper around the provided GridDataSource that caches access to the
	 * availableRows property. This is the source provided to sub-components.
	 */
	private GridDataSource cachingSource;

	/**
	 * The number of rows of data displayed on each page. If there are more rows
	 * than will fit, the {@link PaginatedLoop} will divide up the rows into "pages" and
	 * (normally) provide a pager to allow the user to navigate within the
	 * overall result set.
	 */
	@Parameter("20")
	private int rowsPerPage;

	/**
	 * Used to store the current object being rendered (for the current row).
	 * This is used when parameter blocks are provided to override the default
	 * cell renderer for a particular column ... the components within the block
	 * can use the property bound to the row parameter to know what they should
	 * render.
	 */
	@Parameter(principal = true)
	private Object row;

	/**
	 * A Block to render instead of the elements (and pager, etc.) when the source
	 * is empty. The default is simply the text "There is no data to display".
	 * This parameter is used to customize that message, possibly including
	 * components to allow the user to create new objects.
	 */
	@Parameter(value = "block:empty", defaultPrefix = BindingConstants.LITERAL)
	private Block empty;

	/**
	 * If true, then the {@link PaginatedLoop} will be wrapped in an element that acts like a
	 * {@link org.apache.tapestry5.corelib.components.Zone}; all the paging
	 * links will refresh the zone, repainting the entire paginatedLoop within
	 * it, but leaving the rest of the page (outside the zone) unchanged.
	 */
	@Parameter(value = "true")
	private boolean inPlace;

	/**
	 * The name of the psuedo-zone that encloses the {@link PaginatedLoop}.
	 */
	@Property(write = false)
	private String zone;

	private boolean didRenderZoneDiv;

	@Persist(PersistenceConstants.CLIENT)
	private Integer currentPage;
	
	private boolean showLastPage = false;

	@Inject
	private ComponentResources componentResources;

	@Environmental
	private ClientBehaviorSupport clientBehaviorSupport;

	@SuppressWarnings("unused")
	@Component(parameters = "element=prop:element")
	private Any paginatedLoopBody;

	@Environmental(false)
	private FormSupport formSupport;

	@Environmental
	private JavaScriptSupport javaScriptSupport;

	/**
	 * Set up via the traditional or Ajax component event request handler
	 */
	@SuppressWarnings("rawtypes")
	@Environmental
	private ComponentEventResultProcessor componentEventResultProcessor;

	private int endIndex;

	private int startIndex;

	private int currentIndex;

	/**
	 * A version of GridDataSource that caches the availableRows property.
	 */
	static class CachingDataSource implements GridDataSource {
		private final GridDataSource delegate;

		private boolean availableRowsCached;

		private int availableRows;

		CachingDataSource(GridDataSource delegate) {
			this.delegate = delegate;
		}

		public int getAvailableRows() {
			if (!availableRowsCached) {
				availableRows = delegate.getAvailableRows();
				availableRowsCached = true;
			}

			return availableRows;
		}

		public void prepare(int startIndex, int endIndex, List<SortConstraint> sortConstraints) {
			delegate.prepare(startIndex, endIndex, sortConstraints);
		}

		public Object getRowValue(int index) {
			return delegate.getRowValue(index);
		}

		@SuppressWarnings("rawtypes")
		public Class getRowType() {
			return delegate.getRowType();
		}
	}

	static final ComponentAction<PaginatedLoop> SETUP_DATA_SOURCE = new ComponentAction<PaginatedLoop>() {
		private static final long serialVersionUID = 5200597219809319207L;

		public void execute(PaginatedLoop component) {
			component.setupDataSource();
		}

		@Override
		public String toString() {
			return "PaginatedLoop.SetupDataSource";
		}
	};

	Object setupRender() {
		if (formSupport != null)
			formSupport.store(this, SETUP_DATA_SOURCE);

		setupDataSource();

		// If there's no rows, display the empty block placeholder.
		
		return cachingSource.getAvailableRows() == 0 ? empty : null;
	}

	void setupDataSource() {

		cachingSource = new CachingDataSource(source);

		int availableRows = cachingSource.getAvailableRows();

		if (availableRows == 0)
			return;

		int maxPage = ((availableRows - 1) / rowsPerPage) + 1;

		// This captures when the number of rows has decreased, typically due to
		// deletions.

		int effectiveCurrentPage = showLastPage ? maxPage : getCurrentPage();

		if (effectiveCurrentPage > maxPage)
			effectiveCurrentPage = maxPage;
		
		currentPage = effectiveCurrentPage;

		startIndex = (effectiveCurrentPage - 1) * rowsPerPage;
		currentIndex = startIndex;
		endIndex = Math.min(startIndex + rowsPerPage - 1, availableRows - 1);

		cachingSource.prepare(startIndex, endIndex, null);
	}

	Object beginRender(MarkupWriter writer) {
		// Skip rendering of component (template, body, etc.) when there's
		// nothing to display.
		// The empty placeholder will already have rendered.

		if (cachingSource.getAvailableRows() == 0)
			return false;

		if (inPlace && zone == null) {
			zone = javaScriptSupport.allocateClientId(componentResources);
			writer.element("div", "id", zone);

			clientBehaviorSupport.addZone(zone, null, "show");

			didRenderZoneDiv = true;
		}
		writer.element("div");
		componentResources.renderInformalParameters(writer);

		return null;
	}

	boolean beforeRenderBody() {

		row = getDataSource().getRowValue(currentIndex);

		return row != null;
	}

	boolean afterRenderBody() {
		currentIndex++;
		return row == null || currentIndex > endIndex;
	}

	void afterRender(MarkupWriter writer) {
		if (cachingSource.getAvailableRows() == 0)
			return;
		writer.end();
		if (didRenderZoneDiv) {
			writer.end(); // div
			didRenderZoneDiv = false;
		}
	}

	public String getElement() {
		return componentResources.getElementName();
	}

	public GridDataSource getDataSource() {
		return cachingSource;
	}

	public int getCurrentPage() {
		return currentPage == null ? 1 : currentPage;
	}

	public void setCurrentPage(int currentPage) {
		this.currentPage = currentPage;
	}
	
	public void setCurrentPageToLast() {
		this.showLastPage = true;
	}

	public int getRowsPerPage() {
		return rowsPerPage;
	}

	public Object getRow() {
		return row;
	}

	public void setRow(Object row) {
		this.row = row;
	}

	/**
	 * Resets the {@link PaginatedLoop} to inital settings; this sets the current page to one.
	 */
	public void reset() {
		setCurrentPage(1);
	}

	/**
	 * Event handler for inplaceupdate event triggered from nested components
	 * when an Ajax update occurs. The event context will carry the zone, which
	 * is recorded here, to allow the {@link PaginatedLoop} and its sub-components to properly
	 * re-render themselves. Invokes
	 * {@link org.apache.tapestry5.services.ComponentEventResultProcessor#processResultValue(Object)}
	 * passing this (the {@link PaginatedLoop} component) as the content provider for the update.
	 */
	@SuppressWarnings("unchecked")
	@OnEvent(value=CoreConstants.IN_PLACE_UPDATE_EVENT_NAME)
	void onInPlaceUpdate(String zone) throws IOException {
		this.zone = zone;

		componentEventResultProcessor.processResultValue(this);
	}
}
