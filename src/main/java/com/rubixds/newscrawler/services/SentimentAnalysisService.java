package com.rubixds.newscrawler.services;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Service
public class SentimentAnalysisService {

    private static final Map<String, Double> SENTIMENT_WORDS = initializeSentimentWords();
    private static final Set<String> NEGATION_WORDS = new HashSet<>(Arrays.asList(
        "not", "no", "never", "neither", "nobody", "nothing", "nowhere", "cannot", "cant", "wont", "shouldnt"
    ));

    /**
     * Analyze sentiment of the given text
     * Returns a sentiment score between -1.0 (negative) and 1.0 (positive)
     */
    public SentimentResult analyzeSentiment(String text) {
        if (text == null || text.trim().isEmpty()) {
            return new SentimentResult(0.0, "NEUTRAL");
        }

        String cleanedText = text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ");
        String[] words = cleanedText.split("\\s+");

        double sentimentScore = 0.0;
        int sentimentWordCount = 0;

        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            
            if (SENTIMENT_WORDS.containsKey(word)) {
                double wordScore = SENTIMENT_WORDS.get(word);
                
                // Check for negation (not, no, never, etc.)
                if (i > 0 && NEGATION_WORDS.contains(words[i - 1])) {
                    wordScore = -wordScore;
                }
                
                // Check for intensifiers (very, extremely, etc.)
                if (i > 0 && isIntensifier(words[i - 1])) {
                    wordScore *= 1.5;
                }
                
                sentimentScore += wordScore;
                sentimentWordCount++;
            }
        }

        // Normalize score
        if (sentimentWordCount > 0) {
            sentimentScore = sentimentScore / sentimentWordCount;
        }

        // Clamp to [-1, 1]
        sentimentScore = Math.max(-1.0, Math.min(1.0, sentimentScore));

        // Determine label
        String label = determineSentimentLabel(sentimentScore);

        return new SentimentResult(sentimentScore, label);
    }

    /**
     * Determine sentiment label based on score
     */
    private String determineSentimentLabel(double score) {
        if (score >= 0.3) {
            return "POSITIVE";
        } else if (score <= -0.3) {
            return "NEGATIVE";
        } else {
            return "NEUTRAL";
        }
    }

    /**
     * Check if a word is an intensifier
     */
    private boolean isIntensifier(String word) {
        Set<String> intensifiers = new HashSet<>(Arrays.asList(
            "very", "extremely", "incredibly", "absolutely", "definitely", "surely",
            "really", "quite", "so", "too", "much", "highly"
        ));
        return intensifiers.contains(word);
    }

    /**
     * Initialize sentiment words dictionary
     */
    private static Map<String, Double> initializeSentimentWords() {
        Map<String, Double> words = new HashMap<>();

        // Positive words
        String[] positiveWords = {
            "good", "great", "excellent", "amazing", "wonderful", "fantastic", "awesome",
            "best", "better", "perfect", "brilliant", "outstanding", "superb", "magnificent",
            "love", "like", "enjoy", "happy", "glad", "pleased", "delighted", "thrilled",
            "success", "successful", "accomplish", "accomplished", "achievement", "gain",
            "win", "winning", "profit", "growth", "increase", "rise", "strong", "strength",
            "improve", "improvement", "progress", "advance", "upgrade", "enhance",
            "beneficial", "advantage", "positive", "beautiful", "gorgeous", "lovely",
            "fantastic", "terrific", "nice", "pleasant", "cheerful", "bright", "sunny",
            "hope", "hopeful", "optimistic", "confident", "secure", "safe", "reliable",
            "trust", "trustworthy", "honest", "true", "loyal", "devoted", "dedicated"
        };

        for (String word : positiveWords) {
            words.put(word, 0.8);
        }

        // Negative words
        String[] negativeWords = {
            "bad", "terrible", "awful", "horrible", "dreadful", "nasty", "ugly",
            "worst", "worse", "poor", "failure", "fail", "failed", "disappointing",
            "hate", "dislike", "angry", "sad", "unhappy", "miserable", "depressed",
            "loss", "lost", "lose", "decline", "decrease", "fall", "drop", "weak",
            "weakness", "problem", "issue", "trouble", "difficult", "hard", "tough",
            "harmful", "dangerous", "risk", "risky", "threat", "threaten", "attack",
            "ugly", "disgusting", "repulsive", "nasty", "gross", "foul", "rotten",
            "sick", "ill", "disease", "disorder", "broken", "damage", "damaged",
            "corrupt", "corruption", "scandal", "crime", "violent", "violence",
            "fear", "fearful", "afraid", "scared", "worry", "worried", "anxious",
            "doubt", "doubt", "uncertain", "confused", "chaotic", "mess", "messy",
            "fraud", "lie", "liar", "deceive", "cheat", "steal", "theft"
        };

        for (String word : negativeWords) {
            words.put(word, -0.8);
        }

        // Neutral sentiment shifters
        String[] neutralWords = {
            "said", "reported", "stated", "according", "claim", "claimed", "announce",
            "release", "news", "report", "data", "information", "fact", "show", "shows"
        };

        for (String word : neutralWords) {
            words.put(word, 0.0);
        }

        return words;
    }

    /**
     * Inner class to hold sentiment analysis result
     */
    public static class SentimentResult {
        public double score;
        public String label;

        public SentimentResult(double score, String label) {
            this.score = score;
            this.label = label;
        }

        public double getScore() {
            return score;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return "SentimentResult{" +
                    "score=" + String.format("%.2f", score) +
                    ", label='" + label + '\'' +
                    '}';
        }
    }
}
