package com.fezor.backend.parser;

import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.HTML;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.text.html.parser.ParserDelegator;
import java.io.Reader;
import java.io.StringReader;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;


public class HtmlLinkExtractor {

    public static List<String> extractLinks(String html, String baseUrl){
        List<String> raw = new ArrayList<>();

        try (Reader reader = new StringReader(html)){
            new ParserDelegator().parse(reader, new HTMLEditorKit.ParserCallback() {
                @Override
                public void handleStartTag(HTML.Tag tag, MutableAttributeSet attributeSet, int pos){
                    if(HTML.Tag.A.equals(tag)){
                        Object href = attributeSet.getAttribute(HTML.Attribute.HREF);
                        if(href != null) raw.add(href.toString());
                    }
                }
            }, true);
        } catch (Exception ignored){}

        List<String> resolved = new ArrayList<>();
        try {
            URI base = URI.create(baseUrl);
            for (String h : raw){
                try {
                    URI candidate = base.resolve(h);
                    URI noFragment = new URI(candidate.getScheme(), candidate.getAuthority(), candidate.getPath(), candidate.getQuery(), null);
                    resolved.add(noFragment.toString());
                } catch (Exception ignore) { }
            }
        } catch (Exception e) {
//            fallback attempt simple resolving one by one
            for (String h : raw) {
                try {
                    URI candidate = URI.create(h);
                    URI noFragment = new URI(candidate.getScheme(), candidate.getAuthority(), candidate.getPath(), candidate.getQuery(), null);
                    resolved.add(noFragment.toString());
                } catch (Exception ignore) { }
            }
        }
        return resolved;
    }
}
