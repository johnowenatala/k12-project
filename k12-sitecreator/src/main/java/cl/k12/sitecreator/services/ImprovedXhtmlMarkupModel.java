package cl.k12.sitecreator.services;

import static org.apache.tapestry5.ioc.internal.util.CollectionFactory.newSet;

import java.util.Set;

import org.apache.tapestry5.dom.DefaultMarkupModel;
import org.apache.tapestry5.dom.EndTagStyle;

public class ImprovedXhtmlMarkupModel extends DefaultMarkupModel {

	private static final Set<String> DONT_ABRV = newSet("script", "div", "span", "p","select","textarea");

    @Override
    public EndTagStyle getEndTagStyle(String element) {
        boolean isDontAbr = DONT_ABRV.contains(element);
        return isDontAbr ? EndTagStyle.REQUIRE : EndTagStyle.ABBREVIATE;
    }
    @Override
    public boolean isXML() {
        return true;
    }

}
