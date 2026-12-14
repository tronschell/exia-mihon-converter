// jsoup 1.22.2 Normalizer (MIT License, Copyright (c) 2009-2025 Jonathan Hedley), lower-casing in JavaScriptCore:
// TeaVM's toLowerCase(Locale.ROOT) built the locale tag char by char on every tag and attribute name.
package org.jsoup.internal;

import org.jsoup.nodes.Attribute;
import org.jsoup.nodes.Document;

public final class Normalizer {

    public static String lowerCase(final String input) {
        return input != null ? exia.js.Text.lower(input) : "";
    }

    public static String normalize(final String input) {
        return lowerCase(input).trim();
    }

    @Deprecated
    public static String normalize(final String input, boolean isStringLiteral) {
        return isStringLiteral ? lowerCase(input) : normalize(input);
    }

    public static String xmlSafeTagName(final String tagname) {
        return Attribute.getValidKey(tagname, Document.OutputSettings.Syntax.xml);
    }
}
