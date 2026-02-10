package cl.k12.docrequest.model;

/***
 * Posibles estados de un DocRequest.
 */
public enum RequestState {
	PENDING("Pending"), PROCESSING("Processing"), RESOLVED("Resolved"), REJECTED("Rejected");
	

	private String camelCaseName;

	private RequestState(String camelCaseName) {
		this.camelCaseName = camelCaseName;
	}

	public String toString() {
		return camelCaseName;
	}
}
