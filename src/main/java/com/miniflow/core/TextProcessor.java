package com.miniflow.core;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class TextProcessor {
    
    public static String removeDuplicateLines(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        List<String> lines = Arrays.asList(text.split("\\r?\\n"));
        return lines.stream()
                .distinct()
                .collect(Collectors.joining(System.lineSeparator()));
    }
    
    public static String removeDuplicateChars(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        Set<Character> seen = new LinkedHashSet<>();
        for (char c : text.toCharArray()) {
            if (seen.add(c)) {
                result.append(c);
            }
        }
        return result.toString();
    }
    
    public static String normalizeFormat(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String result = text.replaceAll("\\s+", " ");
        result = result.replaceAll("[\\r\\n]+", System.lineSeparator());
        result = result.replaceAll("\\t", "    ");
        return result.trim();
    }
    
    public static String clearExtraSpaces(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String result = text.replaceAll(" +", " ");
        result = result.replaceAll("^ +| +$", "");
        return result;
    }
    
    public static String clearAllSpaces(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.replaceAll("\\s", "");
    }
    
    public static String toUpperCase(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.toUpperCase();
    }
    
    public static String toLowerCase(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.toLowerCase();
    }
    
    public static String toTitleCase(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        boolean capitalizeNext = true;
        for (char c : text.toCharArray()) {
            if (Character.isWhitespace(c)) {
                result.append(c);
                capitalizeNext = true;
            } else if (capitalizeNext) {
                result.append(Character.toUpperCase(c));
                capitalizeNext = false;
            } else {
                result.append(Character.toLowerCase(c));
            }
        }
        return result.toString();
    }
    
    public static Map<String, Integer> countCharacters(String text) {
        Map<String, Integer> stats = new LinkedHashMap<>();
        if (text == null) {
            text = "";
        }
        
        int totalChars = text.length();
        int charsWithoutSpaces = text.replaceAll("\\s", "").length();
        int lines = text.isEmpty() ? 0 : text.split("\\r?\\n").length;
        int words = countWords(text);
        
        stats.put("总字符数", totalChars);
        stats.put("不含空格字符数", charsWithoutSpaces);
        stats.put("行数", lines);
        stats.put("单词数", words);
        
        return stats;
    }
    
    private static int countWords(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        String[] words = text.trim().split("\\s+");
        return words.length;
    }
    
    public static String reverseText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return new StringBuilder(text).reverse().toString();
    }
    
    public static String reverseLines(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        List<String> lines = Arrays.asList(text.split("\\r?\\n"));
        Collections.reverse(lines);
        return String.join(System.lineSeparator(), lines);
    }
}
