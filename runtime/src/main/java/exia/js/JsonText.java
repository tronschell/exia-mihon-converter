package exia.js;

import java.util.Map;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import org.teavm.jso.JSBody;

/** JsonElement.toString() with the same output, joined and escaped by JavaScriptCore instead of char by char. */
public final class JsonText {
    private JsonText() {}

    public static String write(JsonElement e) {
        if (e instanceof JsonObject) {
            String s = "{";
            boolean first = true;
            for (Map.Entry<String, JsonElement> entry : ((JsonObject) e).entrySet()) {
                s = join(s, first ? "" : ",", quote(entry.getKey()), ":", write(entry.getValue()));
                first = false;
            }
            return join(s, "}", "", "", "");
        }
        if (e instanceof JsonArray) {
            String s = "[";
            boolean first = true;
            for (JsonElement item : (JsonArray) e) {
                s = join(s, first ? "" : ",", write(item), "", "");
                first = false;
            }
            return join(s, "]", "", "", "");
        }
        JsonPrimitive p = (JsonPrimitive) e;
        return p.isString() ? quote(p.getContent()) : p.getContent();
    }

    @JSBody(params = { "a", "b", "c", "d", "e" }, script = "return a + b + c + d + e;")
    private static native String join(String a, String b, String c, String d, String e);

    @JSBody(params = { "s" }, script = "var r = /[\"\\\\\\u0000-\\u001f]/g;"
            + "return '\"' + (r.test(s) ? s.replace(r, function (c) {"
            + "switch (c) { case '\"': return '\\\\\"'; case '\\\\': return '\\\\\\\\'; case '\\t': return '\\\\t';"
            + " case '\\b': return '\\\\b'; case '\\n': return '\\\\n'; case '\\r': return '\\\\r'; case '\\f': return '\\\\f'; }"
            + "return '\\\\u' + ('000' + c.charCodeAt(0).toString(16)).slice(-4); }) : s) + '\"';")
    private static native String quote(String s);
}
