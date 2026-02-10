package cl.k12.core.ipages;


public interface ErrorPage {

	/**
     * Used to communicate to the page direct message to be reported.
     *
     * @param exception message to override exception message
     */
    void setDetailMessage(String message);
}
