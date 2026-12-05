import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SimpleJsonParser is a lightweight, zero-dependency JSON parser written in standard Java.
 * It parses standard JSON strings into java.util.Map and java.util.List objects.
 *
 * This eliminates the need for heavyweight external libraries (like Jackson or Gson)
 * while providing clean, structured access to provider-specific payloads.
 */
public class SimpleJsonParser {

    private final String src;
    private int pos = 0;

    private SimpleJsonParser(String src) {
        this.src = (src == null) ? "" : src.trim();
    }

    /**
     * Parses a JSON string and returns the root Map or List.
     *
     * @param json the raw JSON string
     * @return Map<String, Object> if the root is an object, or List<Object> if an array
     * @throws IllegalArgumentException if the JSON is malformed
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> parse(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new LinkedHashMap<>();
        }
        SimpleJsonParser parser = new SimpleJsonParser(json);
        Object result = parser.parseValue();
        if (result instanceof Map) {
            return (Map<String, Object>) result;
        }
        Map<String, Object> wrapper = new LinkedHashMap<>();
        wrapper.put("data", result);
        return wrapper;
    }

    private Object parseValue() {
        skipWhitespace();
        if (pos >= src.length()) {
            return null;
        }

        char c = src.charAt(pos);
        if (c == '{') {
            return parseObject();
        } else if (c == '[') {
            return parseArray();
        } else if (c == '"') {
            return parseString();
        } else if (c == 't' || c == 'f') {
            return parseBoolean();
        } else if (c == 'n') {
            return parseNull();
        } else if (c == '-' || Character.isDigit(c)) {
            return parseNumber();
        } else {
            throw new IllegalArgumentException("Unexpected character '" + c + "' at position " + pos);
        }
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        consume('{');
        skipWhitespace();

        if (peek() == '}') {
            consume('}');
            return map;
        }

        while (true) {
            skipWhitespace();
            if (peek() != '"') {
                throw new IllegalArgumentException("Expected string key in object at position " + pos);
            }
            String key = parseString();
            skipWhitespace();
            consume(':');
            Object value = parseValue();
            map.put(key, value);

            skipWhitespace();
            char next = peek();
            if (next == '}') {
                consume('}');
                break;
            } else if (next == ',') {
                consume(',');
            } else {
                throw new IllegalArgumentException("Expected ',' or '}' at position " + pos);
            }
        }
        return map;
    }

    private List<Object> parseArray() {
        List<Object> list = new ArrayList<>();
        consume('[');
        skipWhitespace();

        if (peek() == ']') {
            consume(']');
            return list;
        }

        while (true) {
            Object value = parseValue();
            list.add(value);
            skipWhitespace();
            char next = peek();
            if (next == ']') {
                consume(']');
                break;
            } else if (next == ',') {
                consume(',');
            } else {
                throw new IllegalArgumentException("Expected ',' or ']' at position " + pos);
            }
        }
        return list;
    }

    private String parseString() {
        consume('"');
        StringBuilder sb = new StringBuilder();
        while (pos < src.length()) {
            char c = src.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            } else if (c == '\\') {
                if (pos >= src.length()) {
                    throw new IllegalArgumentException("Unterminated escape sequence at position " + pos);
                }
                char esc = src.charAt(pos++);
                switch (esc) {
                    case '"': sb.append('"'); break;
                    case '\\': sb.append('\\'); break;
                    case '/': sb.append('/'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'n': sb.append('\n'); break;
                    case 'r': sb.append('\r'); break;
                    case 't': sb.append('\t'); break;
                    case 'u':
                        if (pos + 4 > src.length()) {
                            throw new IllegalArgumentException("Incomplete unicode escape at position " + pos);
                        }
                        String hex = src.substring(pos, pos + 4);
                        sb.append((char) Integer.parseInt(hex, 16));
                        pos += 4;
                        break;
                    default:
                        sb.append(esc);
                        break;
                }
            } else {
                sb.append(c);
            }
        }
        throw new IllegalArgumentException("Unterminated string starting before position " + pos);
    }

    private Number parseNumber() {
        int start = pos;
        if (src.charAt(pos) == '-') {
            pos++;
        }
        while (pos < src.length() && Character.isDigit(src.charAt(pos))) {
            pos++;
        }
        boolean isFloating = false;
        if (pos < src.length() && src.charAt(pos) == '.') {
            isFloating = true;
            pos++;
            while (pos < src.length() && Character.isDigit(src.charAt(pos))) {
                pos++;
            }
        }
        if (pos < src.length() && (src.charAt(pos) == 'e' || src.charAt(pos) == 'E')) {
            isFloating = true;
            pos++;
            if (pos < src.length() && (src.charAt(pos) == '+' || src.charAt(pos) == '-')) {
                pos++;
            }
            while (pos < src.length() && Character.isDigit(src.charAt(pos))) {
                pos++;
            }
        }
        String numStr = src.substring(start, pos);
        try {
            if (isFloating) {
                return Double.parseDouble(numStr);
            } else {
                long val = Long.parseLong(numStr);
                if (val >= Integer.MIN_VALUE && val <= Integer.MAX_VALUE) {
                    return (int) val;
                }
                return val;
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format '" + numStr + "' at position " + start, e);
        }
    }

    private Boolean parseBoolean() {
        if (src.startsWith("true", pos)) {
            pos += 4;
            return Boolean.TRUE;
        } else if (src.startsWith("false", pos)) {
            pos += 5;
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Expected boolean at position " + pos);
    }

    private Object parseNull() {
        if (src.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        throw new IllegalArgumentException("Expected 'null' at position " + pos);
    }

    private void skipWhitespace() {
        while (pos < src.length() && Character.isWhitespace(src.charAt(pos))) {
            pos++;
        }
    }

    private char peek() {
        skipWhitespace();
        if (pos >= src.length()) {
            return '\0';
        }
        return src.charAt(pos);
    }

    private void consume(char expected) {
        skipWhitespace();
        if (pos >= src.length() || src.charAt(pos) != expected) {
            char actual = (pos < src.length()) ? src.charAt(pos) : '\0';
            throw new IllegalArgumentException("Expected '" + expected + "' but found '" + actual + "' at position " + pos);
        }
        pos++;
    }
}
