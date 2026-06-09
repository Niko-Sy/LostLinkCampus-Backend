package com.example.lostfound.utils;

public final class SimilarityUtil {
    private SimilarityUtil() {
    }

    public static double score(String left, String right) {
        if (left == null || right == null)
            return 0;
        String a = left.trim().toLowerCase(), b = right.trim().toLowerCase();
        if (a.isEmpty() || b.isEmpty())
            return 0;
        if (a.contains(b) || b.contains(a))
            return 1;
        int d = levenshtein(a, b);
        return 1.0 - (double) d / Math.max(a.length(), b.length());
    }

    private static int levenshtein(String a, String b) {
        int[] costs = new int[b.length() + 1];
        for (int j = 0; j <= b.length(); j++)
            costs[j] = j;
        for (int i = 1; i <= a.length(); i++) {
            costs[0] = i;
            int prev = i - 1;
            for (int j = 1; j <= b.length(); j++) {
                int cur = costs[j];
                costs[j] = a.charAt(i - 1) == b.charAt(j - 1) ? prev : Math.min(Math.min(cur, prev), costs[j - 1]) + 1;
                prev = cur;
            }
        }
        return costs[b.length()];
    }
}
