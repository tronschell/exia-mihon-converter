// kotlinx-serialization-json-okio 1.11.0 OkioStreams.kt (Apache License 2.0, Copyright 2017-2023 JetBrains s.r.o.),
// decoding from a string: reading one code point at a time from okio cost seconds on big replies without JIT.
package kotlinx.serialization.json.okio;

import kotlin.sequences.Sequence;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.json.DecodeSequenceMode;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.internal.JsonStreamsKt;
import kotlinx.serialization.json.okio.internal.JsonToOkioStreamWriter;
import kotlinx.serialization.json.okio.internal.OkioSerialReader;
import okio.BufferedSink;
import okio.BufferedSource;

public final class OkioStreamsKt {
    private OkioStreamsKt() {}

    public static <T> void encodeToBufferedSink(Json json, SerializationStrategy<? super T> serializer, T value, BufferedSink sink) {
        JsonToOkioStreamWriter writer = new JsonToOkioStreamWriter(sink);
        try {
            JsonStreamsKt.encodeByWriter(json, writer, serializer, value);
        } finally {
            writer.release();
        }
    }

    public static <T> void encodeToBufferedSink(Json json, T value, BufferedSink sink) {
        throw new UnsupportedOperationException("This function has a reified type parameter and thus can only be inlined at compilation time, not called directly.");
    }

    public static <T> T decodeFromBufferedSource(Json json, DeserializationStrategy<? extends T> deserializer, BufferedSource source) throws java.io.IOException {
        return json.decodeFromString(deserializer, exia.js.Text.utf8(source.readByteArray()));
    }

    public static <T> T decodeFromBufferedSource(Json json, BufferedSource source) {
        throw new UnsupportedOperationException("This function has a reified type parameter and thus can only be inlined at compilation time, not called directly.");
    }

    public static <T> Sequence<T> decodeBufferedSourceToSequence(Json json, BufferedSource source, DeserializationStrategy<? extends T> deserializer, DecodeSequenceMode format) {
        return JsonStreamsKt.decodeToSequenceByReader(json, new OkioSerialReader(source), deserializer, format);
    }

    public static Sequence decodeBufferedSourceToSequence$default(Json json, BufferedSource source, DeserializationStrategy deserializer, DecodeSequenceMode format, int mask, Object marker) {
        if ((mask & 4) != 0) format = DecodeSequenceMode.AUTO_DETECT;
        return decodeBufferedSourceToSequence(json, source, deserializer, format);
    }

    public static <T> Sequence<T> decodeBufferedSourceToSequence(Json json, BufferedSource source, DecodeSequenceMode format) {
        throw new UnsupportedOperationException("This function has a reified type parameter and thus can only be inlined at compilation time, not called directly.");
    }

    public static Sequence decodeBufferedSourceToSequence$default(Json json, BufferedSource source, DecodeSequenceMode format, int mask, Object marker) {
        throw new UnsupportedOperationException("This function has a reified type parameter and thus can only be inlined at compilation time, not called directly.");
    }
}
