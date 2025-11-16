package com.messaging.database;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simple JSON helper for parsing Supabase responses
 * Minimal JSON parsing without external dependencies
 */
public class JsonHelper {
    
    /**
     * Parse a JSON array string into a list of maps
     * @param jsonString JSON array string
     * @return List of maps representing objects
     */
    public static List<Map<String, Object>> parseArray(String jsonString) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        if (jsonString == null || jsonString.trim().isEmpty() || jsonString.trim().equals("[]")) {
            return result;
        }
        
        // Remove outer brackets
        String content = jsonString.trim();
        if (content.startsWith("[") && content.endsWith("]")) {
            content = content.substring(1, content.length() - 1);
        }
        
        // Parse objects by tracking brace levels
        int braceLevel = 0;
        int start = -1;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (c == '{') {
                if (braceLevel == 0) start = i;
                braceLevel++;
            } else if (c == '}') {
                braceLevel--;
                if (braceLevel == 0 && start >= 0) {
                    result.add(parseObject(content.substring(start, i + 1)));
                    start = -1;
                }
            }
        }
        
        return result;
    }
    
    /**
     * Parse a JSON object string into a map
     * @param jsonString JSON object string
     * @return Map of key-value pairs
     */
    public static Map<String, Object> parseObject(String jsonString) {
        Map<String, Object> result = new HashMap<>();
        
        if (jsonString == null || jsonString.trim().isEmpty() || jsonString.trim().equals("{}")) {
            return result;
        }
        
        // Remove outer braces
        String content = jsonString.trim();
        if (content.startsWith("{") && content.endsWith("}")) {
            content = content.substring(1, content.length() - 1);
        }
        
        // Parse key-value pairs
        Pattern kvPattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*([^,}]+)");
        Matcher matcher = kvPattern.matcher(content);
        
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2).trim();
            result.put(key, parseValue(value));
        }
        
        return result;
    }
    
    /**
     * Parse a JSON value string into appropriate Java type
     */
    private static Object parseValue(String value) {
        // String value
        if (value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        
        // Null value
        if (value.equals("null")) {
            return null;
        }
        
        // Boolean value
        if (value.equals("true") || value.equals("false")) {
            return Boolean.parseBoolean(value);
        }
        
        // Number value
        try {
            return value.contains(".") ? Double.parseDouble(value) : Long.parseLong(value);
        } catch (NumberFormatException e) {
            return value; // Keep as string if not a number
        }
    }
    
    /**
     * Convert a map to JSON object string
     * @param map Map to convert
     * @return JSON string
     */
    public static String toJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            
            sb.append("\"").append(entry.getKey()).append("\":");
            
            Object value = entry.getValue();
            if (value == null) {
                sb.append("null");
            } else if (value instanceof String) {
                sb.append("\"").append(escapeJson((String) value)).append("\"");
            } else if (value instanceof Number || value instanceof Boolean) {
                sb.append(value);
            } else if (value instanceof byte[]) {
                sb.append("\"").append(java.util.Base64.getEncoder().encodeToString((byte[]) value)).append("\"");
            } else {
                sb.append("\"").append(escapeJson(value.toString())).append("\"");
            }
        }
        
        sb.append("}");
        return sb.toString();
    }
    
    /**
     * Escape special characters in JSON strings
     */
    private static String escapeJson(String str) {
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    /**
     * Convert list of maps to JSON array string
     * @param list List to convert
     * @return JSON array string
     */
    public static String arrayToJson(List<Map<String, Object>> list) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        
        for (Map<String, Object> map : list) {
            if (!first) sb.append(",");
            first = false;
            sb.append(toJson(map));
        }
        
        sb.append("]");
        return sb.toString();
    }
}

