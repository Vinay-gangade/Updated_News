# Example Usage Scenarios

This document provides practical examples of how to use the News Crawler application.

## Scenario 1: Daily Market Sentiment Analysis

**Goal**: Monitor sentiment of tech companies daily

```bash
#!/bin/bash

# Companies to monitor
COMPANIES=("Apple" "Microsoft" "Google" "Tesla" "Meta")
REPORT_FILE="sentiment_report_$(date +%Y%m%d).txt"

echo "Daily Sentiment Report - $(date)" > $REPORT_FILE
echo "======================================" >> $REPORT_FILE

for company in "${COMPANIES[@]}"
do
    echo -e "\n$company Sentiment Report:" >> $REPORT_FILE
    echo "---" >> $REPORT_FILE
    
    curl -s "http://localhost:8080/news/api/v1/scrap?companyName=$company&duration=1d" | \
    jq '.[] | {title: .title, sentiment: .sentimentLabel, score: .sentimentScore}' >> $REPORT_FILE
done

echo -e "\nReport saved to: $REPORT_FILE"
```

---

## Scenario 2: Crisis Detection (Python)

**Goal**: Automatically alert when negative articles are detected

```python
import requests
import json
from datetime import datetime

class NewsAlertSystem:
    def __init__(self, api_url="http://localhost:8080/news/api/v1/scrap"):
        self.api_url = api_url
    
    def monitor_company(self, company, max_duration="7d", negative_threshold=-0.3):
        """Monitor company for negative news"""
        
        print(f"\n📊 Monitoring {company}...")
        
        try:
            response = requests.get(
                self.api_url,
                params={'companyName': company, 'duration': max_duration}
            )
            articles = response.json()
            
            # Find negative articles
            negative_articles = [
                a for a in articles 
                if a['sentimentScore'] < negative_threshold
            ]
            
            if negative_articles:
                self.trigger_alert(company, negative_articles)
            else:
                print(f"✅ No critical negative articles found for {company}")
                
        except Exception as e:
            print(f"❌ Error: {str(e)}")
    
    def trigger_alert(self, company, articles):
        """Send alert for negative articles"""
        
        alert_level = "🔴 CRITICAL" if any(a['sentimentScore'] < -0.7 for a in articles) else "🟡 WARNING"
        
        print(f"\n{alert_level} ALERT: Negative articles found for {company}!")
        print(f"Found {len(articles)} negative article(s):\n")
        
        for article in articles:
            print(f"  • {article['title']}")
            print(f"    Sentiment: {article['sentimentLabel']} ({article['sentimentScore']:.2f})")
            print(f"    Keywords: {', '.join(article['keywords'][:3])}")
            print(f"    Link: {article['url']}\n")
    
    def monitor_multiple(self, companies, duration="7d"):
        """Monitor multiple companies"""
        
        print(f"\n{'='*60}")
        print(f"NEWS MONITORING REPORT - {datetime.now().strftime('%Y-%m-%d %H:%M:%S')}")
        print(f"{'='*60}")
        
        stats = {
            'total_articles': 0,
            'positive': 0,
            'negative': 0,
            'neutral': 0
        }
        
        for company in companies:
            try:
                response = requests.get(
                    self.api_url,
                    params={'companyName': company, 'duration': duration}
                )
                articles = response.json()
                
                if not articles:
                    print(f"\n{company}: No articles found")
                    continue
                
                # Calculate stats
                positive = len([a for a in articles if a['sentimentLabel'] == 'POSITIVE'])
                negative = len([a for a in articles if a['sentimentLabel'] == 'NEGATIVE'])
                neutral = len([a for a in articles if a['sentimentLabel'] == 'NEUTRAL'])
                
                avg_sentiment = sum(a['sentimentScore'] for a in articles) / len(articles)
                
                stats['total_articles'] += len(articles)
                stats['positive'] += positive
                stats['negative'] += negative
                stats['neutral'] += neutral
                
                print(f"\n{company}:")
                print(f"  Total: {len(articles)} articles")
                print(f"  Positive: {positive} | Negative: {negative} | Neutral: {neutral}")
                print(f"  Avg Sentiment Score: {avg_sentiment:.2f}")
                
            except Exception as e:
                print(f"\n{company}: Error - {str(e)}")
        
        # Print overall stats
        print(f"\n{'='*60}")
        print("OVERALL STATISTICS")
        print(f"{'='*60}")
        print(f"Total Articles: {stats['total_articles']}")
        print(f"Positive: {stats['positive']} ({stats['positive']*100//stats['total_articles'] if stats['total_articles'] > 0 else 0}%)")
        print(f"Negative: {stats['negative']} ({stats['negative']*100//stats['total_articles'] if stats['total_articles'] > 0 else 0}%)")
        print(f"Neutral: {stats['neutral']} ({stats['neutral']*100//stats['total_articles'] if stats['total_articles'] > 0 else 0}%)")

# Usage
if __name__ == "__main__":
    monitor = NewsAlertSystem()
    
    # Monitor multiple companies
    companies = ["Apple", "Microsoft", "Tesla", "Meta"]
    monitor.monitor_multiple(companies, duration="30d")
    
    # Alert on specific company
    monitor.monitor_company("Apple", duration="7d", negative_threshold=-0.3)
```

---

## Scenario 3: Competitive Intelligence (Node.js)

**Goal**: Compare news sentiment between competitors

```javascript
const axios = require('axios');

class CompetitiveIntelligence {
    constructor(apiUrl = 'http://localhost:8080/news/api/v1/scrap') {
        this.apiUrl = apiUrl;
    }

    async getCompanyNews(company, duration = '90d') {
        try {
            const response = await axios.get(this.apiUrl, {
                params: { companyName: company, duration: duration }
            });
            return response.data;
        } catch (error) {
            console.error(`Error fetching news for ${company}:`, error.message);
            return [];
        }
    }

    async compareCompetitors(companies, duration = '90d') {
        console.log('\n📊 COMPETITIVE INTELLIGENCE REPORT\n');
        console.log('='.repeat(70));

        const results = {};

        // Fetch news for all companies
        for (const company of companies) {
            console.log(`\n📰 Fetching news for ${company}...`);
            const articles = await this.getCompanyNews(company, duration);
            
            if (!articles.length) {
                console.log(`  ❌ No articles found`);
                continue;
            }

            // Calculate metrics
            const metrics = {
                totalArticles: articles.length,
                averageSentiment: articles.reduce((sum, a) => sum + a.sentimentScore, 0) / articles.length,
                positiveCount: articles.filter(a => a.sentimentLabel === 'POSITIVE').length,
                negativeCount: articles.filter(a => a.sentimentLabel === 'NEGATIVE').length,
                topKeywords: this.getTopKeywords(articles, 10),
                topHeadlines: articles.slice(0, 3).map(a => a.title)
            };

            results[company] = metrics;

            // Display company report
            console.log(`  ✅ ${articles.length} articles found`);
            console.log(`  📈 Average Sentiment: ${metrics.averageSentiment.toFixed(2)}`);
            console.log(`  👍 Positive: ${metrics.positiveCount}`);
            console.log(`  👎 Negative: ${metrics.negativeCount}`);
            console.log(`  🔑 Top Keywords: ${metrics.topKeywords.slice(0, 5).join(', ')}`);
        }

        // Comparative analysis
        this.printComparison(results, companies);
    }

    getTopKeywords(articles, count) {
        const keywordMap = {};
        articles.forEach(article => {
            article.keywords.forEach(keyword => {
                keywordMap[keyword] = (keywordMap[keyword] || 0) + 1;
            });
        });

        return Object.entries(keywordMap)
            .sort((a, b) => b[1] - a[1])
            .slice(0, count)
            .map(entry => entry[0]);
    }

    printComparison(results, companies) {
        console.log('\n' + '='.repeat(70));
        console.log('COMPETITIVE COMPARISON\n');

        // Sort by sentiment
        const sorted = Object.entries(results)
            .sort((a, b) => b[1].averageSentiment - a[1].averageSentiment);

        console.log('SENTIMENT RANKING:');
        sorted.forEach(([company, metrics], index) => {
            const medal = ['🥇', '🥈', '🥉'][index] || '  ';
            console.log(`  ${medal} ${company}: ${metrics.averageSentiment.toFixed(2)}`);
        });

        // Compare positive/negative ratio
        console.log('\nPOSITIVE/NEGATIVE RATIO:');
        sorted.forEach(([company, metrics]) => {
            const total = metrics.positiveCount + metrics.negativeCount;
            if (total > 0) {
                const ratio = (metrics.positiveCount / total * 100).toFixed(1);
                const bar = '█'.repeat(Math.round(ratio / 5)) + '░'.repeat(20 - Math.round(ratio / 5));
                console.log(`  ${company}: [${bar}] ${ratio}%`);
            }
        });

        console.log('\n' + '='.repeat(70));
    }
}

// Usage
(async () => {
    const intel = new CompetitiveIntelligence();
    const competitors = ['Apple', 'Microsoft', 'Google', 'Meta'];
    
    await intel.compareCompetitors(competitors, '90d');
})();
```

---

## Scenario 4: Content Curation Dashboard (React)

**Goal**: Display curated news with summaries on a web dashboard

```jsx
import React, { useState, useEffect } from 'react';
import axios from 'axios';

const NewsDashboard = () => {
    const [company, setCompany] = useState('Apple');
    const [duration, setDuration] = useState('30d');
    const [articles, setArticles] = useState([]);
    const [loading, setLoading] = useState(false);
    const [filter, setFilter] = useState('ALL'); // ALL, POSITIVE, NEGATIVE, NEUTRAL

    const fetchNews = async () => {
        setLoading(true);
        try {
            const response = await axios.get(
                'http://localhost:8080/news/api/v1/scrap',
                { params: { companyName: company, duration: duration } }
            );
            setArticles(response.data);
        } catch (error) {
            console.error('Error fetching news:', error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchNews();
    }, [company, duration]);

    const getFilteredArticles = () => {
        if (filter === 'ALL') return articles;
        return articles.filter(a => a.sentimentLabel === filter);
    };

    const getSentimentColor = (sentiment) => {
        switch (sentiment) {
            case 'POSITIVE': return 'text-green-600';
            case 'NEGATIVE': return 'text-red-600';
            case 'NEUTRAL': return 'text-gray-600';
            default: return 'text-gray-600';
        }
    };

    const getSentimentBadge = (sentiment, score) => {
        const colors = {
            POSITIVE: 'bg-green-100 text-green-800',
            NEGATIVE: 'bg-red-100 text-red-800',
            NEUTRAL: 'bg-gray-100 text-gray-800'
        };
        return (
            <span className={`px-3 py-1 rounded-full text-sm ${colors[sentiment]}`}>
                {sentiment} ({score.toFixed(2)})
            </span>
        );
    };

    const filteredArticles = getFilteredArticles();

    return (
        <div className="bg-gray-50 min-h-screen p-8">
            <div className="max-w-6xl mx-auto">
                {/* Header */}
                <h1 className="text-4xl font-bold text-gray-900 mb-8">
                    📰 News Intelligence Dashboard
                </h1>

                {/* Controls */}
                <div className="bg-white rounded-lg shadow-md p-6 mb-8">
                    <div className="grid grid-cols-3 gap-4 mb-6">
                        <div>
                            <label className="block text-sm font-medium mb-2">Company</label>
                            <input
                                type="text"
                                value={company}
                                onChange={(e) => setCompany(e.target.value)}
                                placeholder="Enter company name"
                                className="w-full px-4 py-2 border border-gray-300 rounded-lg"
                            />
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">Duration</label>
                            <select
                                value={duration}
                                onChange={(e) => setDuration(e.target.value)}
                                className="w-full px-4 py-2 border border-gray-300 rounded-lg"
                            >
                                <option value="7d">Last 7 days</option>
                                <option value="30d">Last 30 days</option>
                                <option value="90d">Last 90 days</option>
                                <option value="180d">Last 180 days</option>
                            </select>
                        </div>
                        <div>
                            <label className="block text-sm font-medium mb-2">Filter</label>
                            <select
                                value={filter}
                                onChange={(e) => setFilter(e.target.value)}
                                className="w-full px-4 py-2 border border-gray-300 rounded-lg"
                            >
                                <option value="ALL">All Articles</option>
                                <option value="POSITIVE">Positive Only</option>
                                <option value="NEGATIVE">Negative Only</option>
                                <option value="NEUTRAL">Neutral Only</option>
                            </select>
                        </div>
                    </div>

                    {/* Statistics */}
                    <div className="grid grid-cols-4 gap-4">
                        <div className="bg-blue-50 p-4 rounded-lg">
                            <div className="text-2xl font-bold text-blue-600">
                                {articles.length}
                            </div>
                            <div className="text-sm text-gray-600">Total Articles</div>
                        </div>
                        <div className="bg-green-50 p-4 rounded-lg">
                            <div className="text-2xl font-bold text-green-600">
                                {articles.filter(a => a.sentimentLabel === 'POSITIVE').length}
                            </div>
                            <div className="text-sm text-gray-600">Positive</div>
                        </div>
                        <div className="bg-red-50 p-4 rounded-lg">
                            <div className="text-2xl font-bold text-red-600">
                                {articles.filter(a => a.sentimentLabel === 'NEGATIVE').length}
                            </div>
                            <div className="text-sm text-gray-600">Negative</div>
                        </div>
                        <div className="bg-gray-100 p-4 rounded-lg">
                            <div className="text-2xl font-bold text-gray-600">
                                {(articles.reduce((sum, a) => sum + a.sentimentScore, 0) / articles.length || 0).toFixed(2)}
                            </div>
                            <div className="text-sm text-gray-600">Avg Sentiment</div>
                        </div>
                    </div>
                </div>

                {/* Articles List */}
                <div className="space-y-6">
                    {loading ? (
                        <div className="text-center py-12">
                            <div className="inline-block animate-spin rounded-full h-12 w-12 border-b-2 border-gray-900"></div>
                            <p className="mt-4 text-gray-600">Loading articles...</p>
                        </div>
                    ) : filteredArticles.length > 0 ? (
                        filteredArticles.map((article) => (
                            <article
                                key={article.id}
                                className="bg-white rounded-lg shadow-md p-6 hover:shadow-lg transition-shadow"
                            >
                                <div className="flex justify-between items-start mb-4">
                                    <h3 className="text-xl font-semibold text-gray-900 flex-1">
                                        {article.title}
                                    </h3>
                                    {getSentimentBadge(article.sentimentLabel, article.sentimentScore)}
                                </div>

                                <p className="text-gray-700 mb-4 leading-relaxed">
                                    {article.summary}
                                </p>

                                <div className="mb-4 flex flex-wrap gap-2">
                                    {article.keywords.map((keyword, idx) => (
                                        <span
                                            key={idx}
                                            className="bg-blue-100 text-blue-800 px-3 py-1 rounded-full text-sm"
                                        >
                                            #{keyword}
                                        </span>
                                    ))}
                                </div>

                                <div className="flex justify-between items-center text-sm text-gray-600">
                                    <span>{article.source}</span>
                                    <a
                                        href={article.url}
                                        target="_blank"
                                        rel="noopener noreferrer"
                                        className="text-blue-600 hover:text-blue-800 font-medium"
                                    >
                                        Read Full Article →
                                    </a>
                                </div>
                            </article>
                        ))
                    ) : (
                        <div className="text-center py-12 bg-white rounded-lg">
                            <p className="text-gray-600">No articles found matching the criteria</p>
                        </div>
                    )}
                </div>
            </div>
        </div>
    );
};

export default NewsDashboard;
```

---

## Scenario 5: Scheduled Monitoring (Cron Job)

**Goal**: Run automated sentiment analysis every hour

```bash
#!/bin/bash

# File: /usr/local/bin/monitor-news.sh
# Add to crontab: 0 * * * * /usr/local/bin/monitor-news.sh

API_URL="http://localhost:8080/news/api/v1/scrap"
LOG_DIR="/var/log/news-crawler"
COMPANIES="Apple,Microsoft,Tesla,Meta,Google"

mkdir -p $LOG_DIR

TIMESTAMP=$(date +"%Y-%m-%d_%H-%M-%S")
LOG_FILE="$LOG_DIR/sentiment_$TIMESTAMP.json"

echo "[" > $LOG_FILE

for COMPANY in $(echo $COMPANIES | tr "," "\n")
do
    RESULT=$(curl -s "$API_URL?companyName=$COMPANY&duration=1d" | jq '.')
    
    ARTICLE_COUNT=$(echo "$RESULT" | jq 'length')
    AVG_SENTIMENT=$(echo "$RESULT" | jq '[.[].sentimentScore] | add/length')
    
    cat >> $LOG_FILE << EOF
{
  "timestamp": "$(date -Iseconds)",
  "company": "$COMPANY",
  "articleCount": $ARTICLE_COUNT,
  "averageSentiment": $AVG_SENTIMENT,
  "articles": $RESULT
},
EOF
done

# Remove trailing comma and close JSON
sed -i '$ s/,$//' $LOG_FILE
echo "]" >> $LOG_FILE

# Compress old logs
find $LOG_DIR -name "sentiment_*.json" -mtime +7 -exec gzip {} \;

echo "Monitoring completed at $(date)"
```

---

## Scenario 6: Database Analysis (MongoDB Query)

**Goal**: Query articles directly from MongoDB

```javascript
// Connect to MongoDB
mongosh "mongodb://admin:password@localhost:27017/news_crawler?authSource=admin"

// Use database
use news_crawler

// Find positive articles about Apple
db.articles.find({
    "title": { $regex: "Apple", $options: "i" },
    "sentimentLabel": "POSITIVE"
})

// Aggregate sentiment by company
db.articles.aggregate([
    {
        $group: {
            _id: "$source",
            avgSentiment: { $avg: "$sentimentScore" },
            count: { $sum: 1 },
            positiveCount: {
                $sum: { $cond: [{ $eq: ["$sentimentLabel", "POSITIVE"] }, 1, 0] }
            }
        }
    },
    { $sort: { avgSentiment: -1 } }
])

// Find trending keywords
db.articles.aggregate([
    { $unwind: "$keywords" },
    {
        $group: {
            _id: "$keywords",
            count: { $sum: 1 }
        }
    },
    { $sort: { count: -1 } },
    { $limit: 10 }
])

// Find articles with sentiment score > 0.7
db.articles.find({ sentimentScore: { $gt: 0.7 } }).pretty()

// Count articles by sentiment
db.articles.aggregate([
    {
        $group: {
            _id: "$sentimentLabel",
            count: { $sum: 1 }
        }
    }
])
```

---

These scenarios demonstrate the flexibility and power of the News Crawler application for various business intelligence and monitoring use cases.
