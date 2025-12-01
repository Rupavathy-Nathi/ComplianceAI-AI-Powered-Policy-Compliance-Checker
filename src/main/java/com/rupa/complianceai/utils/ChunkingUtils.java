package com.rupa.complianceai.utils;

import java.util.ArrayList;
import java.util.List;

public class ChunkingUtils {

    /**
     * Splits large text into smaller chunks (approx token-based).
     *
     * @param text The extracted PDF text
     * @param chunkSize desired chunk size (e.g., 500 characters)
     * @return list of chunk strings
     */
    public static List<String> chunkText(String text, int chunkSize) {

        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return chunks;
        }

        text = text.trim();

        int length = text.length();

        for (int i = 0; i < length; i += chunkSize) {
            int end = Math.min(length, i + chunkSize);
            String chunk = text.substring(i, end).trim();
            chunks.add(chunk);
        }

        return chunks;
    }
}
