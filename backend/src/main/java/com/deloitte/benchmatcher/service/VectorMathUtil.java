package com.deloitte.benchmatcher.service;

public class VectorMathUtil {

    /**
     * Computes cosine similarity between two vectors.
     * Returns a value between -1 and 1, where 1 means identical direction.
     * Handles zero vectors gracefully.
     */
    public static double cosineSimilarity(float[] a, float[] b) {
        if (a == null || b == null || a.length == 0 || b.length == 0) {
            return 0.0;
        }

        int minLength = Math.min(a.length, b.length);
        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < minLength; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0.0 || normB == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * Computes cosine similarity and clamps result to [0, 1] range.
     * Negative similarities are treated as 0 (no match).
     */
    public static double cosineSimilarityClamped(float[] a, float[] b) {
        double sim = cosineSimilarity(a, b);
        return Math.max(0.0, Math.min(1.0, sim));
    }
}