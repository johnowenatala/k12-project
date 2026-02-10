/**
 * $Id: DecoratedRenderComponentEventResultProcessor.java 3246 2011-11-02 22:30:47Z raul $
 */
package cl.k12.core.resultprocessors;

import java.io.IOException;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.tapestry5.MarkupWriter;
import org.apache.tapestry5.internal.services.PageRenderQueue;
import org.apache.tapestry5.json.JSONObject;
import org.apache.tapestry5.runtime.RenderCommand;
import org.apache.tapestry5.runtime.RenderQueue;
import org.apache.tapestry5.services.Ajax;
import org.apache.tapestry5.services.ComponentEventResultProcessor;
import org.apache.tapestry5.services.PartialMarkupRenderer;
import org.apache.tapestry5.services.PartialMarkupRendererFilter;
import org.apache.tapestry5.services.javascript.JavaScriptSupport;

import cl.k12.core.model.FeedbackMessage;
import cl.k12.core.services.FeedbackMessagesSupport;

/**
 * 
 */
public class DecoratedRenderComponentEventResultProcessor implements ComponentEventResultProcessor<RenderDecorator> {

	private PageRenderQueue queue;

	@SuppressWarnings("rawtypes")
	private final ComponentEventResultProcessor masterProcessor;

	private final JavaScriptSupport javaScriptSupport;
	
	private final FeedbackMessagesSupport feedbackMessagesSupport;

	public DecoratedRenderComponentEventResultProcessor(PageRenderQueue queue, @SuppressWarnings("rawtypes") @Ajax ComponentEventResultProcessor masterProcessor, JavaScriptSupport javaScriptSupport, FeedbackMessagesSupport feedbackMessagesSupport) {
		this.queue = queue;
		this.masterProcessor = masterProcessor;
		this.javaScriptSupport = javaScriptSupport;
		this.feedbackMessagesSupport = feedbackMessagesSupport;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void processResultValue(final RenderDecorator value) throws IOException {
		// There has to be at least a single command in the queue to force a
		// render.
		queue.initializeForPartialPageRender(new RenderCommand() {
			public void render(MarkupWriter writer, RenderQueue queue) {
			}
		});

		// agregamos un filtro al rendering para que, luego de renderear todo, agregue los scripts necesarios
		queue.addPartialMarkupRendererFilter(new PartialMarkupRendererFilter() {
			
			@Override
			public void renderMarkup(MarkupWriter writer, JSONObject reply, PartialMarkupRenderer renderer) {
				renderer.renderMarkup(writer, reply);
				for (FeedbackMessage message : value.getFeedbackMessages()) {
					feedbackMessagesSupport.send(message);
				}
				// TODO: soportar agregar scriptLinks
				javaScriptSupport.addScript(value.getScript().toString());
				
				Set<Entry<String, String>> entries = value.getCustomValues();
				if (!entries.isEmpty()) {
					JSONObject customs = new JSONObject();
					reply.put("customValues", customs);
					for (Entry<String, String> entry : entries) {
						customs.put(entry.getKey(), entry.getValue());
					}
				}
			}
		});
		
		// finalmente, dejamos que el procesamiento se haga con el processor asociado al objeto principal a renderear
		Object renderingObject = value.getRenderingObject();
		if (renderingObject != null) {
			masterProcessor.processResultValue(renderingObject);
		}
	}

}