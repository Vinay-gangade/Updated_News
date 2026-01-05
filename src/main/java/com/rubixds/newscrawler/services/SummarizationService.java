package com.rubixds.newscrawler.services;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SummarizationService {

    /**
     * Generate a summary of the given text using the Frequency-based extraction method.
     * This method extracts the most important sentences based on word frequency.
     * 
     * @param text The full text to summarize
     * @param summaryRatio The ratio of sentences to keep (e.g., 0.3 for 30% of original)
     * @return A summary string containing the most important sentences
     */
    public String summarizeText(String text, double summaryRatio) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        // Clean and prepare text
        String cleanedText = text.replaceAll("\\s+", " ").trim();
        
        // Split into sentences
        String[] sentences = cleanedText.split("(?<=[.!?])\\s+");
        
        if (sentences.length == 0) {
            return text;
        }

        // Calculate how many sentences to include in summary
        int summaryLength = Math.max(1, (int) Math.ceil(sentences.length * summaryRatio));
        
        // If we want to keep more sentences than we have, return original
        if (summaryLength >= sentences.length) {
            return text;
        }

        // Calculate word frequencies
        Map<String, Integer> wordFrequency = calculateWordFrequency(cleanedText);

        // Score each sentence
        Map<Integer, Double> sentenceScores = new HashMap<>();
        for (int i = 0; i < sentences.length; i++) {
            sentenceScores.put(i, calculateSentenceScore(sentences[i], wordFrequency));
        }

        // Get top sentences while maintaining order
        List<Integer> topSentenceIndices = sentenceScores.entrySet()
                .stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(summaryLength)
                .map(Map.Entry::getKey)
                .sorted()
                .collect(Collectors.toList());

        // Reconstruct summary maintaining original order
        StringBuilder summary = new StringBuilder();
        for (Integer index : topSentenceIndices) {
            summary.append(sentences[index].trim()).append(" ");
        }

        return summary.toString().trim();
    }

    /**
     * Generate a summary using a default ratio of 30% of original text length
     */
    public String summarizeText(String text) {
        return summarizeText(text, 0.3);
    }

    /**
     * Calculate the frequency of each word in the text
     */
    private Map<String, Integer> calculateWordFrequency(String text) {
        Map<String, Integer> frequencyMap = new HashMap<>();
        
        // Convert to lowercase and split by non-word characters
        String[] words = text.toLowerCase()
                .split("[^a-z0-9]+");
        
        // Filter out common stop words and short words
        Set<String> stopWords = getStopWords();
        
        for (String word : words) {
            if (!word.isEmpty() && word.length() > 2 && !stopWords.contains(word)) {
                frequencyMap.put(word, frequencyMap.getOrDefault(word, 0) + 1);
            }
        }
        
        return frequencyMap;
    }

    /**
     * Calculate the score of a sentence based on word frequencies
     */
    private double calculateSentenceScore(String sentence, Map<String, Integer> wordFrequency) {
        if (sentence.trim().isEmpty()) {
            return 0;
        }

        String[] words = sentence.toLowerCase().split("[^a-z0-9]+");
        double score = 0;
        
        for (String word : words) {
            if (!word.isEmpty() && wordFrequency.containsKey(word)) {
                score += wordFrequency.get(word);
            }
        }
        
        // Normalize by sentence length to avoid favoring longer sentences
        return score / (double) words.length;
    }

    /**
     * Get common English stop words
     */
    private Set<String> getStopWords() {
        return new HashSet<>(Arrays.asList(
            "the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with",
            "by", "from", "is", "was", "are", "were", "be", "been", "being", "have", "has", "had",
            "do", "does", "did", "will", "would", "could", "should", "may", "might", "must", "can",
            "this", "that", "these", "those", "i", "you", "he", "she", "it", "we", "they",
            "what", "which", "who", "whom", "whose", "where", "when", "why", "how",
            "if", "as", "because", "than", "while", "so", "such", "no", "not", "only",
            "just", "very", "too", "also", "more", "most", "any", "all", "each", "every",
            "both", "either", "neither", "some", "few", "many", "much", "other", "same", "different",
            "new", "old", "good", "bad", "big", "small", "high", "low", "first", "last",
            "up", "down", "out", "in", "over", "under", "about", "into", "through", "during",
            "before", "after", "above", "below", "between", "among", "around", "along", "across",
            "here", "there", "there", "now", "then", "today", "tomorrow", "yesterday",
            "am", "me", "my", "myself", "yours", "yourself", "himself", "herself", "itself",
            "ourselves", "yourselves", "themselves", "his", "her", "hers", "its"
        ));
    }

    /**
     * Extract keywords from text based on frequency
     */
    public List<String> extractKeywords(String text, int keywordCount) {
        if (text == null || text.trim().isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, Integer> wordFrequency = calculateWordFrequency(text);
        
        return wordFrequency.entrySet()
                .stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(keywordCount)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Extract keywords with a default count of 5
     */
    public List<String> extractKeywords(String text) {
        return extractKeywords(text, 5);
    }
}
