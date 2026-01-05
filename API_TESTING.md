# API Testing Guide

## Quick Start

### 1. Basic API Request

**Scrape news for Apple with 30-day duration:**
```bash
curl "http://localhost:8080/news/api/v1/scrap?companyName=Apple&duration=30d"
```

### 2. Extended Duration Search

**Scrape news for Tesla with 180-day duration:**
```bash
curl "http://localhost:8080/news/api/v1/scrap?companyName=Tesla&duration=180d"
```

### 3. Monthly Duration

**Scrape news for Google with 6-month duration:**
```bash
curl "http://localhost:8080/news/api/v1/scrap?companyName=Google&duration=6m"
```

---

## API Response Format

### Success Response (200 OK)

```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "title": "Apple Announces Revolutionary Features in Latest iPhone",
    "url": "https://news.google.com/articles/CBMiSWh0dHBzOi8vd3d3LnRlY2hjcnVuY2guY29tL2FydGljbGUvcGFnZQ...",
    "source": "Google News",
    "publishedTime": "30d",
    "fullText": "Apple Inc. has announced a series of revolutionary features in its latest iPhone model. The company introduced advanced camera capabilities, improved battery life, and enhanced performance. The new device represents a significant leap in smartphone technology. Customers can expect a more integrated experience across all Apple products. The announcement was met with enthusiasm from technology enthusiasts worldwide.",
    "summary": "Apple introduces advanced camera features, improved battery life and enhanced performance in latest iPhone model. The new device represents significant technological advancement with improved integration across Apple ecosystem.",
    "sentimentLabel": "POSITIVE",
    "sentimentScore": 0.82,
    "keywords": ["apple", "iphone", "features", "technology", "performance"]
  },
  {
    "id": "507f1f77bcf86cd799439012",
    "title": "Market Analysis: Apple Stock Performance",
    "url": "https://news.google.com/articles/...",
    "source": "Google News",
    "publishedTime": "30d",
    "fullText": "Market analysts reported on Apple's stock performance in Q4. The stock showed mixed results with some gains and losses. Investors remain cautious about future market conditions.",
    "summary": "Analysts report mixed performance in Apple stock with investors showing caution regarding future market conditions.",
    "sentimentLabel": "NEUTRAL",
    "sentimentScore": 0.05,
    "keywords": ["apple", "stock", "market", "performance", "investors"]
  }
]
```

---

## Field Descriptions

| Field | Type | Description |
|-------|------|-------------|
| id | String | MongoDB document ID (unique identifier) |
| title | String | Article headline/title |
| url | String | Direct link to the news article |
| source | String | News source (e.g., "Google News") |
| publishedTime | String | Duration filter used (e.g., "30d", "6m") |
| fullText | String | Complete article content extracted from the source |
| summary | String | AI-generated summary of the article (30% of original) |
| sentimentLabel | String | Sentiment classification: POSITIVE, NEGATIVE, or NEUTRAL |
| sentimentScore | Number | Sentiment score between -1.0 (very negative) and 1.0 (very positive) |
| keywords | Array | Top 5 most important keywords extracted from the article |

---

## Request Parameters

### companyName (Required)
The name of the company to search for news articles.

**Examples:**
- Apple
- Tesla
- Microsoft
- Amazon
- Google
- Meta
- Netflix

### duration (Optional)
Specifies how far back to search for articles.

**Format Options:**
- Days: `{number}d` (e.g., `30d`, `90d`, `180d`)
- Months: `{number}m` (e.g., `1m`, `3m`, `6m`)
- Default: `30d` (if not specified)

**Examples:**
```bash
# Search last 7 days
?duration=7d

# Search last 90 days
?duration=90d

# Search last 3 months
?duration=3m

# Search last 6 months
?duration=6m
```

---

## Testing with Different Tools

### Using cURL

```bash
# Basic request
curl -X GET "http://localhost:8080/news/api/v1/scrap?companyName=Apple&duration=30d"

# Pretty print JSON response
curl -s "http://localhost:8080/news/api/v1/scrap?companyName=Apple&duration=30d" | jq .

# Save response to file
curl -s "http://localhost:8080/news/api/v1/scrap?companyName=Apple&duration=30d" > news_response.json
```

### Using Postman

1. **Create New Request**
   - Method: GET
   - URL: `http://localhost:8080/news/api/v1/scrap`

2. **Add Query Parameters**
   - Key: `companyName`, Value: `Apple`
   - Key: `duration`, Value: `30d`

3. **Send Request**
   - Click "Send" button

4. **View Response**
   - Response will display in the Body tab
   - Use "Pretty" format for better readability

### Using Python

```python
import requests
import json

# Basic request
response = requests.get(
    'http://localhost:8080/news/api/v1/scrap',
    params={
        'companyName': 'Apple',
        'duration': '90d'
    }
)

# Pretty print response
articles = response.json()
print(json.dumps(articles, indent=2))

# Process articles
for article in articles:
    print(f"Title: {article['title']}")
    print(f"Summary: {article['summary']}")
    print(f"Sentiment: {article['sentimentLabel']} ({article['sentimentScore']:.2f})")
    print("---")
```

### Using JavaScript/Node.js

```javascript
// Using fetch API
fetch('http://localhost:8080/news/api/v1/scrap?companyName=Apple&duration=30d')
  .then(response => response.json())
  .then(articles => {
    articles.forEach(article => {
      console.log(`Title: ${article.title}`);
      console.log(`Sentiment: ${article.sentimentLabel}`);
      console.log(`Keywords: ${article.keywords.join(', ')}`);
      console.log('---');
    });
  })
  .catch(error => console.error('Error:', error));
```

---

## Sentiment Score Interpretation

| Score Range | Label | Interpretation |
|-------------|-------|-----------------|
| 0.30 to 1.00 | POSITIVE | Article conveys positive sentiment |
| -0.29 to 0.29 | NEUTRAL | Article is neutral or factual |
| -1.00 to -0.30 | NEGATIVE | Article conveys negative sentiment |

**Examples:**
- Score: 0.85 → Very positive article
- Score: 0.45 → Moderately positive article
- Score: 0.15 → Slightly positive/neutral article
- Score: -0.15 → Slightly negative/neutral article
- Score: -0.65 → Moderately negative article
- Score: -0.92 → Very negative article

---

## Use Cases

### 1. Market Sentiment Analysis

Track sentiment trends for a company:

```bash
# Week 1
curl "http://localhost:8080/news/api/v1/scrap?companyName=Tesla&duration=7d" > week1.json

# Week 2
curl "http://localhost:8080/news/api/v1/scrap?companyName=Tesla&duration=7d" > week2.json

# Compare sentiment scores to track changes
```

### 2. Competitive Intelligence

Compare competitor news:

```bash
# Apple news
curl "http://localhost:8080/news/api/v1/scrap?companyName=Apple&duration=90d" > apple_news.json

# Samsung news
curl "http://localhost:8080/news/api/v1/scrap?companyName=Samsung&duration=90d" > samsung_news.json

# Compare sentiment and keywords
```

### 3. Crisis Management

Monitor for negative news:

```python
import requests

def monitor_company(company, duration='7d'):
    response = requests.get(
        'http://localhost:8080/news/api/v1/scrap',
        params={'companyName': company, 'duration': duration}
    )
    
    articles = response.json()
    negative_articles = [a for a in articles if a['sentimentLabel'] == 'NEGATIVE']
    
    if negative_articles:
        print(f"⚠️  Alert: {len(negative_articles)} negative articles found!")
        for article in negative_articles:
            print(f"- {article['title']}")
            print(f"  Sentiment Score: {article['sentimentScore']:.2f}")
```

### 4. Content Curation

Find summarized news articles:

```python
import requests

def curate_news(company):
    response = requests.get(
        'http://localhost:8080/news/api/v1/scrap',
        params={'companyName': company, 'duration': '30d'}
    )
    
    articles = response.json()
    
    # Create curated list with summaries
    curated = []
    for article in articles:
        curated.append({
            'title': article['title'],
            'summary': article['summary'],
            'keywords': article['keywords'],
            'url': article['url']
        })
    
    return curated
```

---

## Performance Notes

- **Response Time**: 5-15 seconds depending on number of articles found
- **Maximum Articles**: Currently configured for up to 10 articles per request
- **Timeout**: No timeout set, but Chrome driver waits up to 10 seconds per page
- **Caching**: Articles are cached in MongoDB to prevent duplicate scraping

---

## Error Handling

### Common Issues and Solutions

**Issue**: No articles returned
```
Solution: Verify company name is spelled correctly and uses proper capitalization
```

**Issue**: Timeout error
```
Solution: The application is still loading. Check network connection and try again.
```

**Issue**: MongoDB connection error
```
Solution: Ensure MongoDB is running. Check connection string in application.properties
```

---

## Rate Limiting Recommendations

For production use:
- Limit API calls to 10 requests per minute per IP
- Implement JWT authentication
- Use caching to reduce database load
- Set up request queuing for multiple simultaneous requests

---

## Next Steps

1. Test with different companies and durations
2. Integrate with your own application
3. Monitor sentiment trends over time
4. Set up alerts for negative sentiment
5. Build dashboards to visualize insights
