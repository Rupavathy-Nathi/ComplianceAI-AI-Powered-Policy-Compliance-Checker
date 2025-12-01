package com.rupa.complianceai.utils;

public class ComplianceParser {

    public static String extractValue(String full, String key) {
        try {
            int index = full.indexOf(key + ":");
            if (index == -1) return "";

            int start = index + key.length() + 1;
            int end = full.indexOf("\n", start);
            if (end == -1) end = full.length();

            return full.substring(start, end).trim();
        } catch (Exception e) {
            return "";
        }
    }

    public static int extractInt(String full, String key) {
        try {
            return Integer.parseInt(extractValue(full, key).replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 50; // default
        }
    }

    // ✅ ADD THIS METHOD
    public static int extractRiskScore(String full) {
        return extractInt(full, "risk_score");
    }
}
