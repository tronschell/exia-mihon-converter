package exia.js;

import java.nio.charset.StandardCharsets;
import org.teavm.jso.JSBody;
import org.teavm.jso.typedarrays.Int8Array;

public final class Text {
    private Text() {}

    @JSBody(params = { "a", "b", "strength" }, script = "return a.localeCompare(b, undefined, {sensitivity: strength == 0 ? 'base' : strength == 1 ? 'accent' : 'variant', numeric: false});")
    public static native int compare(String a, String b, int strength);

    @JSBody(params = { "a", "b", "tag", "numeric", "strength" }, script = "return a.localeCompare(b, tag, {sensitivity: strength == 0 ? 'base' : strength == 1 ? 'accent' : 'variant', numeric: numeric});")
    public static native int localeCompare(String a, String b, String tag, boolean numeric, int strength);

    @JSBody(params = { "s" }, script = "return s.normalize('NFD');")
    public static native String decompose(String s);

    @JSBody(params = { "s" }, script = "return s.toLowerCase();")
    public static native String lower(String s);

    /** UTF-8 bytes as text, decoded by JavaScriptCore; malformed input goes through Java's decoder as before. */
    public static String utf8(byte[] bytes) {
        String s = utf8(Int8Array.fromJavaArray(bytes));
        return s != null ? s : new String(bytes, StandardCharsets.UTF_8);
    }

    /** Null when the bytes aren't well-formed UTF-8. */
    public static String utf8OrNull(byte[] bytes) {
        return utf8(Int8Array.fromJavaArray(bytes));
    }

    /** String.compareTo's sign, compared natively. */
    @JSBody(params = { "a", "b" }, script = "return a < b ? -1 : a > b ? 1 : 0;")
    public static native int order(String a, String b);

    @JSBody(params = { "a" }, script = "var u = new Uint8Array(a.buffer, a.byteOffset, a.length), s = '';"
            + "for (var i = 0; i < u.length; i += 8192) s += String.fromCharCode.apply(null, u.subarray(i, i + 8192));"
            + "try { return decodeURIComponent(escape(s)); } catch (e) { return null; }")
    private static native String utf8(Int8Array bytes);
}
