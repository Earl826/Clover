package com.group32.sexual_health_app.utils;

public class FuzzySearch {

    public static boolean isMatch(String query, String target) {
        if (query == null || query.trim().isEmpty()) return true;
        if (target == null || target.trim().isEmpty()) return false;

        query = query.toLowerCase().trim();
        target = target.toLowerCase();

        if (target.contains(query)) {
            return true;
        }

        String[] targetWords = target.split("\\s+");
        for (String word : targetWords) {
            if (calculateLevenshteinDistance(query, word) <= 2) {
                return true;
            }
        }

        return false;
    }

    private static int calculateLevenshteinDistance(String a, String b) {
        //Credit to https://www.baeldung.com/java-levenshtein-distance
        int[][] dp = new int[a.length() + 1][b.length() + 1];

        for (int i = 0; i <= a.length(); i++) {
            for (int j = 0; j <= b.length(); j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else {
                    int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                    dp[i][j] = Math.min(Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1), dp[i - 1][j - 1] + cost);
                }
            }
        }
        return dp[a.length()][b.length()];
    }
}
