# 📈 Stock Ticker & Portfolio Risk Analysis (Java)

A Java-based financial analysis project that integrates with the Alpha Vantage API to track stock prices, visualize market data in real time, and evaluate historical portfolio performance and risk.

The project demonstrates API integration, financial data processing, multithreading, statistical analysis, and real-time data visualization.

---

## ✨ Demo Overview

### Real-Time Stock Ticker

- Queries stock prices at five-second intervals.
- Builds a time-series dataset in memory.
- Dynamically updates an existing chart as new data arrives.
- Displays stock price movements in a Swing window.
- Handles API failures and thread interruptions.

### Historical Portfolio Risk Analysis

- Retrieves historical daily closing prices for multiple stocks.
- Calculates daily percentage returns.
- Evaluates historical portfolio performance and volatility.
- Calculates total portfolio value and individual stock exposure.
- Displays financial risk metrics in the console.

---

## 🚀 Features

### Real-Time Stock Tracking

- Live API integration with Alpha Vantage.
- High-precision pricing using `BigDecimal`.
- Timestamp and price storage using `ArrayList`.
- Dynamic chart updates using XChart.
- Thread-safe chart updates using `SwingUtilities.invokeLater`.
- Data snapshots to prevent concurrent modification.
- Continuous polling with graceful interruption handling.

### Portfolio Risk Analysis

- Historical stock price retrieval.
- Chronological data storage using `LinkedHashMap`.
- Daily percentage return calculations.
- Historical percentage gain or loss calculations.
- Volatility calculations using sample standard deviation.
- Historical portfolio valuation based on share quantities.
- Individual stock exposure calculations.
- Filtering of dates with incomplete historical data.
- Insufficient historical data handling.

---

## 🏗️ Architecture

### Real-Time Stock Ticker

```text
Alpha Vantage API (GLOBAL_QUOTE)
              ↓
       HTTP GET Request
              ↓
         JSON Parsing
              ↓
    Timestamp and Price Lists
              ↓
         Data Snapshots
              ↓
    Swing Event Dispatch Thread
              ↓
      Dynamic XChart Updates
```

### Historical Portfolio Risk Analysis

```text
Alpha Vantage API (TIME_SERIES_DAILY)
              ↓
       HTTP GET Requests
              ↓
         JSON Parsing
              ↓
   Historical Closing Price Maps
              ↓
    Portfolio Value Calculation
              ↓
      Financial Risk Analysis
              ↓
        Console Reporting
```

---

## 📊 Financial Metrics

| Metric | Description |
|---|---|
| Daily Returns | Percentage price change between consecutive trading dates. |
| Historical Performance | Overall percentage gain or loss across the historical period. |
| Mean | Arithmetic average of numerical values. |
| Daily Volatility | Sample standard deviation of daily percentage returns. |
| Portfolio Value | Combined monetary value of all stock holdings. |
| Portfolio Exposure | Percentage of total portfolio value allocated to each stock. |

---

## 🛠️ Tech Stack

| Category | Technology |
|---|---|
| Language | Java |
| Financial Data API | Alpha Vantage |
| Networking | HttpURLConnection |
| Data Parsing | org.json |
| Visualization | XChart |
| Graphical Interface | Java Swing |
| Thread Management | SwingUtilities, Thread |
| Financial Data Type | BigDecimal |
| Data Structures | ArrayList, HashMap, LinkedHashMap |
| Date Management | Date, LocalDate |

---

## ⚙️ Configuration

### Real-Time Stock Ticker

Modify the following values in the stock ticker application:

```java
String symbol = "DJI";
int waitTimeMs = 5000;
```

- `symbol`: Stock or market symbol to track.
- `waitTimeMs`: Waiting period between API requests in milliseconds.

### Portfolio Risk Analysis

Configure the portfolio by specifying stock symbols and the number of shares held:

```java
Map<String, Integer> portfolio = new HashMap<>();

portfolio.put("AAPL", 10);
portfolio.put("MSFT", 5);
portfolio.put("AMZN", 20);
```

The application retrieves historical prices for each stock and calculates financial metrics for the combined portfolio.

### Supported Stock Symbol Examples

| Symbol | Company |
|---|---|
| AAPL | Apple |
| TSLA | Tesla |
| MSFT | Microsoft |
| AMZN | Amazon |
| NVDA | NVIDIA |
| GOOGL | Alphabet |

---

## 🔑 API Configuration

An Alpha Vantage API key is required to retrieve stock market data.

Obtain an API key from:

https://www.alphavantage.co/support/#api-key

API keys should be stored in environment variables rather than hardcoded into source files.

Stock quote freshness, historical data availability, and request frequency depend on the Alpha Vantage subscription plan and API limits.

---

## 📚 Dependencies

- Java Development Kit (JDK)
- org.json
- XChart (real-time stock ticker only)
- Alpha Vantage API key

---

## 🧠 Technical Concepts Demonstrated

- REST API integration
- HTTP request and response handling
- JSON parsing
- Financial data processing
- Statistical analysis
- Multithreading and concurrency
- Thread-safe GUI updates
- Exception handling
- Time-series data management
- Data aggregation
- Portfolio risk analysis
- Dynamic data visualization

---

## 📌 Current Limitations

- Stock quote freshness depends on the API subscription.
- Frequent API requests may exceed API rate limits.
- Historical portfolio calculations assume constant share quantities.
- Historical performance uses closing prices without adjusting for dividends.
- Volatility represents historical daily volatility rather than annualized volatility.
- Stock ticker data is stored in memory and is not persisted between sessions.

---

## 🔮 Future Improvements

- Interactive portfolio configuration.
- Support for tracking multiple stocks simultaneously.
- Historical portfolio performance charts.
- Annualized volatility calculations.
- Sharpe ratio and additional financial risk metrics.
- API response caching and rate limit management.
- Persistent historical data storage.
- Automated unit and integration testing.
