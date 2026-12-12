package com.duas100.app;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A small JSON reader: objects, arrays, strings (including \\u escapes and
 * surrogate pairs), numbers, true/false/null.
 *
 * It is written by hand for two reasons. It has no dependency at all, so the
 * exact same class runs on the phone and in the desktop test that checks the
 * book file; and it keeps object key order, which the test uses to walk the
 * book in the order the file prints it.
 *
 * It is strict on purpose: trailing data, an unterminated string or a stray
 * character is an error, never silently skipped. A book that cannot be read
 * exactly must fail loudly rather than show something invented.
 */
public final class Json {

    /** Thrown for any malformed input; the message names the offset. */
    public static final class Bad extends RuntimeException {
        Bad(String message) { super(message); }
    }

    private final String src;
    private int at;

    private Json(String src) { this.src = src; }

    public static Object parse(String text) {
        if (text == null) throw new Bad("no input");
        Json p = new Json(text);
        p.skipSpace();
        Object value = p.value();
        p.skipSpace();
        if (p.at != text.length()) throw new Bad("trailing data at offset " + p.at);
        return value;
    }

    private void skipSpace() {
        while (at < src.length()) {
            char c = src.charAt(at);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') at++;
            else return;
        }
    }

    private Object value() {
        if (at >= src.length()) throw new Bad("unexpected end of input");
        char c = src.charAt(at);
        if (c == '{') return object();
        if (c == '[') return array();
        if (c == '"') return string();
        if (c == 't') { literal("true"); return Boolean.TRUE; }
        if (c == 'f') { literal("false"); return Boolean.FALSE; }
        if (c == 'n') { literal("null"); return null; }
        return number();
    }

    private void literal(String word) {
        if (!src.startsWith(word, at)) throw new Bad("expected " + word + " at offset " + at);
        at += word.length();
    }

    private Map<String, Object> object() {
        Map<String, Object> out = new LinkedHashMap<String, Object>();
        at++; // {
        skipSpace();
        if (at < src.length() && src.charAt(at) == '}') { at++; return out; }
        while (true) {
            skipSpace();
            if (at >= src.length() || src.charAt(at) != '"') throw new Bad("expected a key at offset " + at);
            String key = string();
            skipSpace();
            if (at >= src.length() || src.charAt(at) != ':') throw new Bad("expected ':' at offset " + at);
            at++;
            skipSpace();
            out.put(key, value());
            skipSpace();
            if (at >= src.length()) throw new Bad("unterminated object");
            char c = src.charAt(at);
            if (c == ',') { at++; continue; }
            if (c == '}') { at++; return out; }
            throw new Bad("expected ',' or '}' at offset " + at);
        }
    }

    private List<Object> array() {
        List<Object> out = new ArrayList<Object>();
        at++; // [
        skipSpace();
        if (at < src.length() && src.charAt(at) == ']') { at++; return out; }
        while (true) {
            skipSpace();
            out.add(value());
            skipSpace();
            if (at >= src.length()) throw new Bad("unterminated array");
            char c = src.charAt(at);
            if (c == ',') { at++; continue; }
            if (c == ']') { at++; return out; }
            throw new Bad("expected ',' or ']' at offset " + at);
        }
    }

    private String string() {
        at++; // opening quote
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (at >= src.length()) throw new Bad("unterminated string");
            char c = src.charAt(at++);
            if (c == '"') return sb.toString();
            if (c != '\\') { sb.append(c); continue; }
            if (at >= src.length()) throw new Bad("unterminated escape");
            char e = src.charAt(at++);
            switch (e) {
                case '"': sb.append('"'); break;
                case '\\': sb.append('\\'); break;
                case '/': sb.append('/'); break;
                case 'b': sb.append('\b'); break;
                case 'f': sb.append('\f'); break;
                case 'n': sb.append('\n'); break;
                case 'r': sb.append('\r'); break;
                case 't': sb.append('\t'); break;
                case 'u':
                    if (at + 4 > src.length()) throw new Bad("short \\u escape at offset " + at);
                    int code = 0;
                    for (int k = 0; k < 4; k++) {
                        int digit = Character.digit(src.charAt(at + k), 16);
                        if (digit < 0) throw new Bad("bad \\u escape at offset " + at);
                        code = code * 16 + digit;
                    }
                    at += 4;
                    sb.append((char) code);
                    break;
                default: throw new Bad("unknown escape \\" + e + " at offset " + (at - 1));
            }
        }
    }

    private Double number() {
        int start = at;
        if (at < src.length() && (src.charAt(at) == '-' || src.charAt(at) == '+')) at++;
        while (at < src.length()) {
            char c = src.charAt(at);
            if ((c >= '0' && c <= '9') || c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') at++;
            else break;
        }
        if (at == start) throw new Bad("unexpected character at offset " + at);
        try {
            return Double.valueOf(src.substring(start, at));
        } catch (NumberFormatException bad) {
            throw new Bad("bad number at offset " + start);
        }
    }
}
