package com.rubixds.newscrawler.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SummarizationServiceTest {

    @Autowired
    private SummarizationService summarizationService;

    private String sampleText;

    @BeforeEach
    void setUp() {
        sampleText = "Apple Inc. is a technology company that designs and manufactures consumer electronics. " +
                "The company is known for its innovative products including the iPhone, iPad, and Mac computers. " +
                "Apple has a strong presence in the market and continues to innovate. " +
                "The company's ecosystem of products is well-integrated and user-friendly. " +
                "Apple's design philosophy emphasizes simplicity and elegance. " +
                "The company has achieved significant financial success in recent years. " +
                "Apple's retail stores provide excellent customer service and support. " +
                "The company continues to invest in research and development for future innovations.";
    }

    @Test
    void testSummarizeTextWithDefaultRatio() {
        String summary = summarizationService.summarizeText(sampleText);
        assertNotNull(summary);
        assertFalse(summary.isEmpty());
        assertTrue(summary.length() < sampleText.length());
    }

    @Test
    void testSummarizeTextWithCustomRatio() {
        String summary = summarizationService.summarizeText(sampleText, 0.5);
        assertNotNull(summary);
        assertFalse(summary.isEmpty());
    }

    @Test
    void testSummarizeEmptyText() {
        String summary = summarizationService.summarizeText("");
        assertEquals("", summary);
    }

    @Test
    void testSummarizeNullText() {
        String summary = summarizationService.summarizeText(null);
        assertEquals("", summary);
    }

    @Test
    void testExtractKeywordsDefault() {
        List<String> keywords = summarizationService.extractKeywords(sampleText);
        assertNotNull(keywords);
        assertEquals(5, keywords.size());
        assertFalse(keywords.isEmpty());
    }

    @Test
    void testExtractKeywordsCustomCount() {
        List<String> keywords = summarizationService.extractKeywords(sampleText, 3);
        assertNotNull(keywords);
        assertEquals(3, keywords.size());
    }

    @Test
    void testExtractKeywordsEmptyText() {
        List<String> keywords = summarizationService.extractKeywords("");
        assertNotNull(keywords);
        assertEquals(0, keywords.size());
    }
}
