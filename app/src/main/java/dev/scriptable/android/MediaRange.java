package dev.scriptable.android;

import java.io.File;
import java.io.FileInputStream;
import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;

/** Single HTTP byte range with bounded streaming; no media is copied into memory. */
final class MediaRange {
    final long start, end;
    private MediaRange(long start, long end) { this.start = start; this.end = end; }
    long length() { return end - start + 1; }
    static MediaRange parse(String header, long size) {
        if (size < 0) return null;
        if (header == null) return new MediaRange(0, size - 1);
        if (size == 0 || !header.matches("bytes=([0-9]+-[0-9]*|-[0-9]+)")) return null;
        String[] parts = header.substring(6).split("-", -1);
        try {
            if (parts[0].isEmpty()) {
                long suffix = Long.parseLong(parts[1]);
                return suffix <= 0 ? null : new MediaRange(Math.max(0, size - suffix), size - 1);
            }
            long start = Long.parseLong(parts[0]);
            long end = parts[1].isEmpty() ? size - 1 : Math.min(size - 1, Long.parseLong(parts[1]));
            return start >= size || end < start ? null : new MediaRange(start, end);
        } catch (NumberFormatException error) { return null; }
    }
    InputStream open(File file) throws IOException {
        FileInputStream input = new FileInputStream(file);
        try { input.getChannel().position(start); } catch (IOException error) { input.close(); throw error; }
        return new FilterInputStream(input) {
            private long remaining = length();
            @Override public int read() throws IOException { if (remaining <= 0) return -1; int value = in.read(); if (value >= 0) remaining--; return value; }
            @Override public int read(byte[] b, int off, int len) throws IOException { if (len == 0) return 0; if (remaining <= 0) return -1; int n = in.read(b, off, (int)Math.min(len, remaining)); if (n > 0) remaining -= n; return n; }
            @Override public long skip(long n) throws IOException { long count = in.skip(Math.max(0, Math.min(n, remaining))); remaining -= count; return count; }
            @Override public int available() throws IOException { return (int)Math.min(in.available(), remaining); }
            @Override public boolean markSupported() { return false; }
        };
    }
}
