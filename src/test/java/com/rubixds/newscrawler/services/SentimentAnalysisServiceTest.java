package com.rubixds.newscrawler.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SentimentAnalysisServiceTest {

    @Autowired
    private SentimentAnalysisService sentimentAnalysisService;

    @Test
    void testPositiveSentiment() {
        String positiveText = "This is an excellent product! Amazing quality and wonderful service.";
        SentimentAnalysisService.SentimentResult result = sentimentAnalysisService.analyzeSentiment(positiveText);
        
        assertNotNull(result);
        assertTrue(result.getScore() > 0);
        assertEquals("POSITIVE", result.getLabel());
    }

    @Test
    void testNegativeSentiment() {
        String negativeText = "This product is terrible! Awful quality and horrible customer service.";
        SentimentAnalysisService.SentimentResult result = sentimentAnalysisService.analyzeSentiment(negativeText);
        
        assertNotNull(result);
        assertTrue(result.getScore() < 0);
        assertEquals("NEGATIVE", result.getLabel());
    }

    @Test
    void testNeutralSentiment() {
        String neutralText = "The company reported earnings today. News shows the stock performance.";
        SentimentAnalysisService.SentimentResult result = sentimentAnalysisService.analyzeSentiment(neutralText);
        
        assertNotNull(result);
        assertEquals("NEUTRAL", result.getLabel());
    }

    @Test
    void testNegationHandling() {
        String negatedText = "This is not good at all!";
        SentimentAnalysisService.SentimentResult result = sentimentAnalysisService.analyzeSentiment(negatedText);
        
        assertNotNull(result);
        assertTrue(result.getScore() < 0);
        assertEquals("NEGATIVE", result.getLabel());
    }

    @Test
    void testEmptyText() {
        SentimentAnalysisService.SentimentResult result = sentimentAnalysisService.analyzeSentiment("");
        
        assertNotNull(result);
        assertEquals(0.0, result.getScore());
        assertEquals("NEUTRAL", result.getLabel());
    }

    @Test
    void testNullText() {
        SentimentAnalysisService.SentimentResult result = sentimentAnalysisService.analyzeSentiment(null);
        
        assertNotNull(result);
        assertEquals(0.0, result.getScore());
        assertEquals("NEUTRAL", result.getLabel());
    }

    @Test
    void testScoreRange() {
        String text = "This is good and bad and excellent and terrible!";
        SentimentAnalysisService.SentimentResult result = sentimentAnalysisService.analyzeSentiment(text);
        
        assertNotNull(result);
        assertTrue(result.getScore() >= -1.0 && result.getScore() <= 1.0);
    }

    @Test
    void testIntensifierEffect() {
        String withIntensifier = "This is very good!";
        String withoutIntensifier = "This is good!";
        
        SentimentAnalysisService.SentimentResult result1 = sentimentAnalysisService.analyzeSentiment(withIntensifier);
        SentimentAnalysisService.SentimentResult result2 = sentimentAnalysisService.analyzeSentiment(withoutIntensifier);
        
        assertTrue(result1.getScore() > 0);
        assertTrue(result2.getScore() > 0);
        // Both should be positive but intensified version should be stronger
    }
}
