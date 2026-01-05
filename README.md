# News Crawler & Sentiment Analysis Application

A comprehensive Java Spring Boot application that scrapes news articles from Google News, performs text summarization, and sentiment analysis.

## Features

✅ **News Scraping**: Scrapes articles from Google News based on company name and duration
✅ **Text Summarization**: Generates summaries of articles using frequency-based extraction
✅ **Sentiment Analysis**: Analyzes sentiment of articles (Positive/Negative/Neutral)
✅ **Keyword Extraction**: Extracts important keywords from articles
✅ **REST API**: Provides REST endpoints to query articles and analysis
✅ **MongoDB Integration**: Stores articles and analysis results in MongoDB
✅ **Containerized**: Complete Docker and Docker Compose configuration

## Technology Stack

- **Backend**: Java 21, Spring Boot 4.0.1
- **Web Framework**: Spring MVC
- **Database**: MongoDB
- **Web Scraping**: Selenium WebDriver
- **JSON Processing**: Jackson
- **Build Tool**: Maven
- **Containerization**: Docker, Docker Compose

## Prerequisites

- Java 21 or higher
- Maven 3.9+
- Docker & Docker Compose (for containerized deployment)
- MongoDB (if running locally without Docker)
- Chrome Browser (for Selenium WebDriver)

## Project Structure

```
News-Crawler-rubixds/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/rubixds/newscrawler/
│   │   │       ├── NewscrawlerApplication.java
│   │   │       ├── controller/
│   │   │       │   └── NewsController.java
│   │   │       ├── models/
│   │   │       │   └── NewsData.java
│   │   │       ├── repository/
│   │   │       │   └── NewsRepository.java
│   │   │       └── services/
│   │   │           ├── NewsCrawlerService.java
│   │   │           ├── SummarizationService.java
│   │   │           └── SentimentAnalysisService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
└── README.md
```

## API Endpoints

### 1. Scrape News Articles

**Endpoint**: `GET /news/api/v1/scrap`

**Parameters**:
- `companyName` (required): Name of the company to search for
- `duration` (optional, default: "30d"): Duration for article filtering
  - Format: `{number}d` for days (e.g., "90d", "180d")
  - Format: `{number}m` for months (e.g., "3m", "6m")

**Example Request**:
```bash
curl "http://localhost:8080/news/api/v1/scrap?companyName=Apple&duration=90d"
```

**Response**:
```json
[
  {
    "id": "507f1f77bcf86cd799439011",
    "title": "Apple Announces New iPhone Features",
    "url": "https://news.google.com/articles/...",
    "source": "Google News",
    "publishedTime": "90d",
    "fullText": "Apple has announced...",
    "summary": "Apple introduces innovative iPhone features enhancing user experience...",
    "sentimentLabel": "POSITIVE",
    "sentimentScore": 0.75,
    "keywords": ["apple", "iphone", "features", "announces", "technology"]
  }
]
```

## Installation & Setup

### Local Setup (Without Docker)

1. **Clone the repository**:
```bash
cd News-Crawler-rubixds
```

2. **Ensure MongoDB is running**:
```bash
# Using Docker for MongoDB only
docker run -d -p 27017:27017 -e MONGO_INITDB_ROOT_USERNAME=admin -e MONGO_INITDB_ROOT_PASSWORD=password mongo:7.0-alpine
```

3. **Update MongoDB connection** in `src/main/resources/application.properties`:
```properties
spring.mongodb.uri=mongodb://admin:password@localhost:27017/news_crawler?authSource=admin
spring.mongodb.database=news_crawler
```

4. **Build the project**:
```bash
mvn clean install
```

5. **Run the application**:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

### Docker Deployment

1. **Build and start all services**:
```bash
docker-compose up -d
```

2. **Verify services are running**:
```bash
docker-compose ps
```

3. **Access the application**:
```
http://localhost:8080/news/api/v1/scrap?companyName=Apple&duration=90d
```

4. **Stop and clean up**:
```bash
docker-compose down -v
```

## Services Overview

### NewsCrawlerService
Handles web scraping of Google News articles using Selenium WebDriver.

**Key Methods**:
- `GoogleNewsScrapper(String companyName, String duration)`: Main scraping method

### SummarizationService
Performs text summarization using frequency-based extraction algorithm.

**Key Methods**:
- `summarizeText(String text, double summaryRatio)`: Summarizes text with specified ratio
- `summarizeText(String text)`: Summarizes with default 30% ratio
- `extractKeywords(String text, int keywordCount)`: Extracts top keywords

**Algorithm**: 
- Calculates word frequency in the text
- Scores sentences based on word frequencies
- Selects top sentences maintaining original order
- Normalizes scores to avoid favoring longer sentences

### SentimentAnalysisService
Performs sentiment analysis on article text.

**Key Methods**:
- `analyzeSentiment(String text)`: Returns SentimentResult with score and label

**Features**:
- Word-based sentiment scoring (-1.0 to 1.0)
- Supports negation handling (e.g., "not good" → negative)
- Intensifier support (e.g., "very good" → stronger positive)
- Classifies into: POSITIVE, NEGATIVE, NEUTRAL

## MongoDB Models

### NewsData Document
```javascript
{
  "_id": ObjectId,
  "title": String,
  "url": String,
  "source": String,
  "publishedTime": String,
  "fullText": String,
  "summary": String,
  "sentimentLabel": String (POSITIVE|NEGATIVE|NEUTRAL),
  "sentimentScore": Double (-1.0 to 1.0),
  "keywords": [String]
}
```

## Configuration

### application.properties
```properties
spring.application.name=newscrawler
server.port=8080
spring.data.mongodb.uri=mongodb://admin:password@localhost:27017/news_crawler?authSource=admin
spring.data.mongodb.database=news_crawler
```

### Docker Environment Variables
- `SPRING_DATA_MONGODB_URI`: MongoDB connection string
- `SPRING_PROFILES_ACTIVE`: Spring profile (dev/prod)

## Troubleshooting

### MongoDB Connection Issues
```bash
# Check MongoDB logs
docker-compose logs mongodb

# Verify connection
mongosh "mongodb://admin:password@localhost:27017/news_crawler?authSource=admin"
```

### Application Won't Start
```bash
# Check logs
docker-compose logs news-crawler-app

# Rebuild the image
docker-compose build --no-cache
docker-compose up -d
```

### Selenium WebDriver Issues
- Ensure Chrome/Chromium browser is installed
- Update ChromeDriver to match your Chrome version
- Check Selenium logs for specific issues

## Performance Notes

- **Summarization**: Efficient O(n) algorithm, suitable for real-time processing
- **Sentiment Analysis**: Fast word-based scoring, no ML model overhead
- **Scraping**: Uses asynchronous processing to avoid blocking
- **Database**: Indexed on URL field to prevent duplicates

## Future Enhancements

1. **Advanced NLP**: Integrate BERT or transformers for better summarization
2. **Real-time Updates**: Implement WebSocket support for live updates
3. **Machine Learning**: Use ML models for advanced sentiment analysis
4. **Caching**: Implement Redis for frequently accessed data
5. **Rate Limiting**: Add request throttling for API protection
6. **Authentication**: Implement JWT-based authentication
7. **Multi-language Support**: Add support for news in multiple languages

## License

MIT License

## Support

For issues or questions, please create an issue in the repository.
