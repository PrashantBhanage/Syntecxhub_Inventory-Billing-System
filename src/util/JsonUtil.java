package util;

public class JsonUtil {
    public static String parseString(String json, String key) {
        String token = "\"" + key + "\"";
        int keyIdx = json.indexOf(token);
        if (keyIdx < 0) return "";
        int colonIdx = json.indexOf(':', keyIdx);
        if (colonIdx < 0) return "";
        int i = colonIdx + 1;
        while (i < json.length() && Character.isWhitespace(json.charAt(i))) i++;
        if (i < json.length() && json.charAt(i) == '"') {
            int start = i + 1;
            int end = start;
            while (end < json.length()) {
                if (json.charAt(end) == '"' && json.charAt(end - 1) != '\\') break;
                end++;
            }
            if (end <= json.length()) return unescape(json.substring(start, end));
        }
        int end = i;
        while (end < json.length() && json.charAt(end) != ',' && json.charAt(end) != '}' && json.charAt(end) != ']') end++;
        return trimToken(json.substring(i, end));
    }

    public static double parseDouble(String json, String key) {
        String value = parseString(json, key);
        if (value == null || value.isEmpty() || "null".equals(value)) return 0.0;
        return Double.parseDouble(value);
    }

    public static int parseInt(String json, String key) {
        String value = parseString(json, key);
        if (value == null || value.isEmpty() || "null".equals(value)) return 0;
        return Integer.parseInt(value);
    }

    public static String[] parseArray(String json, String key) {
        String token = "\"" + key + "\"";
        int keyIdx = json.indexOf(token);
        if (keyIdx < 0) return new String[0];
        int colonIdx = json.indexOf(':', keyIdx);
        if (colonIdx < 0) return new String[0];
        int start = json.indexOf('[', colonIdx);
        if (start < 0) return new String[0];
        int depth = 0;
        int end = -1;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '[') depth++;
            if (c == ']') {
                depth--;
                if (depth == 0) {
                    end = i;
                    break;
                }
            }
        }
        if (end < 0) return new String[0];
        String content = json.substring(start + 1, end).trim();
        if (content.isEmpty()) return new String[0];
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        StringBuilder current = new StringBuilder();
        int braceDepth = 0;
        int bracketDepth = 0;
        boolean inString = false;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '"' && (i == 0 || content.charAt(i - 1) != '\\')) inString = !inString;
            if (!inString) {
                if (c == '{') braceDepth++;
                if (c == '}') braceDepth--;
                if (c == '[') bracketDepth++;
                if (c == ']') bracketDepth--;
                if (c == ',' && braceDepth == 0 && bracketDepth == 0) {
                    out.add(current.toString().trim());
                    current.setLength(0);
                    continue;
                }
            }
            current.append(c);
        }
        if (current.length() > 0) out.add(current.toString().trim());
        return out.toArray(new String[0]);
    }

    public static String escape(String value) {
        if (value == null) return "";
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static String unescape(String value) {
        return value.replace("\\n", "\n").replace("\\r", "\r").replace("\\\"", "\"").replace("\\\\", "\\");
    }

    private static String trimToken(String value) {
        String v = value.trim();
        if (v.endsWith(",")) v = v.substring(0, v.length() - 1);
        return v.trim();
    }
}
