// jsoup 1.22.2 SimpleStreamReader (MIT License, Copyright (c) 2009-2025 Jonathan Hedley), with UTF-8 decoded by
// JavaScriptCore in one go: TeaVM's CharsetDecoder went byte by byte. Malformed input takes jsoup's own path as before.
package org.jsoup.internal;

import org.jsoup.helper.Validate;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;

import static org.jsoup.internal.SimpleBufferedInput.BufferPool;

/**
 A simple decoding InputStreamReader that recycles internal buffers.
 */
public class SimpleStreamReader extends Reader {
    private final InputStream source;
    private InputStream in;
    private final boolean utf8;
    private boolean slurped;
    private String text;
    private int textPos;
    private final CharsetDecoder decoder;
    private ByteBuffer byteBuf; // null after close

    public SimpleStreamReader(InputStream in, Charset charset) {
        this.source = in;
        this.in = in;
        this.utf8 = java.nio.charset.StandardCharsets.UTF_8.equals(charset);
        this.decoder = charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPLACE)
            .onUnmappableCharacter(CodingErrorAction.REPLACE);
        byte[] buf = BufferPool.borrow(); // shared w/ SimpleBufferedInput, ControllableInput
        byteBuf = ByteBuffer.wrap(buf);
        byteBuf.flip(); // limit(0)
    }

    @Override
    public int read(char[] charArray, int off, int len) throws IOException {
        Validate.notNull(byteBuf); // can't read after close
        if (utf8 && !slurped) slurp();
        if (text != null) {
            if (textPos >= text.length()) return len == 0 ? 0 : -1;
            int n = Math.min(len, text.length() - textPos);
            text.getChars(textPos, textPos + n, charArray, off);
            textPos += n;
            return n;
        }
        CharBuffer charBuf = CharBuffer.wrap(charArray, off, len);
        if (charBuf.position() != 0) charBuf = charBuf.slice();

        boolean readFully = false;
        while (true) {
            CoderResult result = decoder.decode(byteBuf, charBuf, readFully);
            if (result.isUnderflow()) {
                if (readFully || !charBuf.hasRemaining() || (charBuf.position() > 0) && !hasAvailableBytes())
                    break;
                int read = bufferUp();
                if (read < 0) {
                    readFully = true;
                    if ((charBuf.position() == 0) && (!byteBuf.hasRemaining()))
                        break;
                }
                continue;
            }
            if (result.isOverflow()) break;
            result.throwException();
        }

        if (readFully) decoder.reset();
        if (charBuf.position() == 0) {
            return readFully ? -1 : 0; // 0 if there was a surrogate and reader tried to read only 1.
        }
        return charBuf.position();
    }

    private void slurp() throws IOException {
        slurped = true;
        if (byteBuf.hasRemaining()) return;
        java.io.ByteArrayOutputStream all = new java.io.ByteArrayOutputStream();
        byte[] chunk = byteBuf.array();
        int read;
        while ((read = in.read(chunk, 0, chunk.length)) >= 0) {
            if (read == 0) throw new IOException("Underlying input stream returned zero bytes");
            all.write(chunk, 0, read);
        }
        byte[] bytes = all.toByteArray();
        text = exia.js.Text.utf8OrNull(bytes);
        if (text == null) in = new java.io.ByteArrayInputStream(bytes);
    }

    private boolean hasAvailableBytes() {
        try {
            return in.available() > 0;
        } catch (IOException e) {
            return false; // available() is advisory; a real read can still consume buffered bytes or reach EOF
        }
    }

    private int bufferUp() throws IOException {
        assert byteBuf != null; // already validated ^
        byteBuf.compact();
        try {
            int pos = byteBuf.position();
            int remaining = (byteBuf.limit() - pos);
            int read = in.read(byteBuf.array(), byteBuf.arrayOffset() + pos, remaining);
            if (read < 0) return read;
            if (read == 0) throw new IOException("Underlying input stream returned zero bytes");
            byteBuf.position(pos + read);
        } finally {
            byteBuf.flip();
        }
        return byteBuf.remaining();
    }

    @Override
    public void close() throws IOException {
        if (byteBuf == null) return;
        BufferPool.release(byteBuf.array());
        byteBuf = null;
        source.close();
    }
}
