package com.fulllock.probe.diagnostics;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/** A user-selected UTF-8 document, independent of any runtime reader. */
public final class DiagnosticLogDocument {
    public static final int MAX_BYTES = 32768;
    public final String text, sha256;
    private DiagnosticLogDocument(String text, String sha256) { this.text = text; this.sha256 = sha256; }
    public static DiagnosticLogDocument decode(byte[] bytes) throws IOException {
        if (bytes.length == 0 || bytes.length > MAX_BYTES) throw new IOException("ไฟล์ต้องมีข้อมูลและไม่เกิน 32 KB");
        String text = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
        if (text.length() > 8192) throw new IOException("ไฟล์เกิน 8,192 ตัวอักษร โปรดแบ่งไฟล์ก่อนนำเข้า");
        if (text.indexOf('\0') >= 0) throw new IOException("รองรับเฉพาะไฟล์ข้อความ UTF-8");
        try {
            StringBuilder digest = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(bytes)) digest.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
            return new DiagnosticLogDocument(text, digest.toString());
        } catch (java.security.NoSuchAlgorithmException unavailable) { throw new IOException(unavailable); }
    }
}
