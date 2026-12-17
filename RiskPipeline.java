import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.json.JSONObject;


public class StockTickerApp {

    private static Map<LocalDate, BigDecimal> getHistoricalStockPrice
        (String stockName) throws Exception {
        
        //the URL for the API stored as a string and adding the inputted stock into the endpoint
        String urlStr = "https://www.alphavantage.co/query?function=TIME_SERIES_DAILY" 
            + "&symbol=" + stockName + "&apikey=";

        //storing the api endpoint as an actual url to be used later
        URL apiEndpoint = new URL(urlStr);
        //creating the connection object and typecasting it to httpurl so http methods can be called on it
        HttpURLConnection connection = (HttpURLConnection)apiEndpoint.openConnection();
        //setting the api method to GET to grab the data from the api
        connection.setRequestMethod("GET");

        //creating a new buffered reader object to read the chars read/translated from bytes by the
        //input stream reader which is set to work on the connection's stream of bytes from the API
        BufferedReader buffReader = new BufferedReader(
            new InputStreamReader(connection.getInputStream()));
        
        //string for a single line that gets read by the buffered reader
        String singleLine;
        StringBuilder wholeObject = new StringBuilder();

        //loop that runs while the buffered reader keeps receiving new lines
        while ((singleLine = buffReader.readLine()) != null){
            //creating a string builder version of the full data received from the API
            wholeObject.append(singleLine);
        }

        //closing the reader and connection
        buffReader.close();
        connection.disconnect();

        //turning the string builder into a full on json object
        JSONObject jsonFile = new JSONObject(wholeObject.toString());
        //retrieving the daily time series dictionary from the full json file
        JSONObject timeSeries = jsonFile.getJSONObject("Time Series (Daily)");
        //storing the dates in an ArrayList
        List<String> dates = new ArrayList<>(timeSeries.keySet());
        //sorting the dates to iterate through them in order
        Collections.sort(dates);
        //initializing a LinkedHashMap to store the stock's closing price per day
        Map<LocalDate, BigDecimal> historicalPrices = new LinkedHashMap<>();

        //iterating through each date in the timeSeries JSON 
        for (String date : dates) {
            //storing the date
            JSONObject dailyData = timeSeries.getJSONObject(date);
            //storing the closing price for that date
            BigDecimal price = new BigDecimal(dailyData.getString("4. close"));
            //inserting both into the LinkedHashMap
            historicalPrices.put(LocalDate.parse(date), price);
        }

        //returning the LinkedHashMap of the stock's prices on different days
        return historicalPrices;
    }


    public static List<Double> calculateDailyReturns(
        Map<LocalDate, BigDecimal> historicalPrices
    ) {
        /*
         * Calculates the percentage return between consecutive trading dates
         * using historical stock or portfolio prices.
         *
         * Historical prices must be ordered chronologically and contain
         * positive prices.
         */

        List<Double> dailyReturns = new ArrayList<>();
        Double lastPrice = null;

        for (LocalDate currDate : historicalPrices.keySet()){
            if (lastPrice != null){

                Double currReturn = ((historicalPrices.get(currDate).doubleValue() - lastPrice) 
                    / lastPrice) * 100;
                dailyReturns.add(currReturn);
            }

            lastPrice = historicalPrices.get(currDate).doubleValue();
        }

        return dailyReturns;
    }

    public static double calculateHistoricalPerformance(
        Map<LocalDate, BigDecimal> historicalPrices
    ){
        /**
         * Calculates the overall percentage gain or loss over a historical
         * period by comparing the first and last recorded prices.
         *
         * Historical prices must be nonempty and ordered chronologically,
         * with a nonzero initial price.
         *
         * @param historicalPrices a map of dates to historical prices
         * @return the overall percentage change over the historical period
         */

        Double firstPrice = null;
        Double lastPrice = null;

        for (LocalDate currDate : historicalPrices.keySet()){
            if (firstPrice == null){
                firstPrice = historicalPrices.get(currDate).doubleValue();
            }

            lastPrice = historicalPrices.get(currDate).doubleValue();
        }

        return ((lastPrice - firstPrice) / firstPrice) * 100;
    }


    public static double calculateMean(List<Double> values){
        /**
         * Calculates the arithmetic mean of a nonempty list of numerical
         * values by dividing their sum by the number of values.
         *
         * @param values the list of numerical values
         * @return the arithmetic mean of the values
         */

        double sumOfValues = 0;

        for (int i = 0; i < values.size(); i++){
            sumOfValues += values.get(i);
        }

        return sumOfValues / values.size();
    }


    public static double calculateVolatility(
        List<Double> dailyReturns
    ){
        /**
         * Calculates historical volatility using the sample standard
         * deviation of daily percentage returns.
         *
         * A higher volatility indicates greater fluctuations in returns,
         * while a lower volatility indicates more consistent returns.
         * At least two daily returns are required.
         *
         * @param dailyReturns a list of daily percentage returns
         * @return the sample standard deviation of the daily returns,
         *         expressed as a percentage
         */

        Double meanOfValues = calculateMean(dailyReturns);
        Double stdDev = 0;

        for (int i = 0; i < dailyReturns.size(); i++){
            stdDev += Math.pow(dailyReturns.get(i) - meanOfValues, 2);
        }

        stdDev = stdDev / (dailyReturns.size() - 1);
        return Math.sqrt(stdDev);
    }


    public static Map<LocalDate, BigDecimal> calculatePortfolioHistory(
        Map<String, Integer> portfolio,
        Map<String, Map<LocalDate, BigDecimal>> allHistoricalPrices
    ){
        /**
         * Calculates the historical value of a portfolio by multiplying
         * each stock's historical price by the number of shares held
         * and summing the resulting values for each date.
         *
         * Only dates containing historical prices for every stock in
         * the portfolio are included. The resulting portfolio history
         * is sorted chronologically. Share quantities are assumed to
         * remain constant throughout the historical period.
         *
         * @param portfolio a map of stock symbols to the number of shares held
         * @param allHistoricalPrices a map of stock symbols to their
         *        respective historical price maps
         * @return a chronologically ordered map of dates to total
         *         portfolio values
         */

        Map<LocalDate, BigDecimal> portfolioHistory = new LinkedHashMap<>();
        Map<LocalDate, Integer> dateCounts = new HashMap<>();

        for (String stockName : portfolio.keySet()){

            Map<LocalDate, BigDecimal> stockMap = allHistoricalPrices.get(stockName);

            for (LocalDate date : stockMap.keySet()){

                BigDecimal stockSharesValue = stockMap.get(date)
                    .multiply(BigDecimal.valueOf(portfolio.get(stockName)));

                BigDecimal currHistory = portfolioHistory.
                    getOrDefault(date, BigDecimal.ZERO);

                portfolioHistory.put(date, currHistory.add(stockSharesValue));

                dateCounts.put(
                    date, dateCounts.getOrDefault(date, 0) + 1
                );
            }

        }

        List<LocalDate> dates = new ArrayList<>(portfolioHistory.keySet());
        Collections.sort(dates);

        Map<LocalDate, BigDecimal> sortedHistory = new LinkedHashMap<>();

        for (LocalDate date : dates) {
            // Only include dates with prices for every stock
            if (dateCounts.get(date) == portfolio.size()) {
                sortedHistory.put(date, portfolioHistory.get(date));
            }
        }

        return sortedHistory;
    }


    public static Map<String, Double> calculatePortfolioExposure(
        Map<String, Integer> portfolio,
        Map<String, Map<LocalDate, BigDecimal>> allHistoricalPrices,
        LocalDate date
    ){
        /**
         * Calculates the percentage of the total portfolio value
         * allocated to each stock on a specified date.
         *
         * Each stock's position value is calculated by multiplying its
         * price on the specified date by the number of shares held.
         * Its exposure is then calculated by dividing its position
         * value by the total portfolio value and multiplying by 100.
         *
         * Every stock must have a recorded price for the specified date,
         * and the total portfolio value must be nonzero.
         *
         * @param portfolio a map of stock symbols to the number of shares held
         * @param allHistoricalPrices a map of stock symbols to their
         *        respective historical price maps
         * @param date the date on which portfolio exposure is calculated
         * @return a map of stock symbols to their percentage exposure
         *         within the portfolio
         */

        Map<String, Double> portfolioExposure = new HashMap<>();
        double portfolioValue = 0;

        for (String stockName : portfolio.keySet()){

            Map<LocalDate, BigDecimal> currStockMap = allHistoricalPrices.get(stockName);
            double priceOnDate = currStockMap.get(date).doubleValue();;

            portfolioValue += priceOnDate * portfolio.get(stockName);

            portfolioExposure.put(stockName, priceOnDate * portfolio.get(stockName));
        }

        for (String stockName : portfolioExposure.keySet()){

            portfolioExposure.put(stockName, (portfolioExposure.get(stockName) 
                / portfolioValue) * 100);
        }

        return portfolioExposure;
    }
    
     
    public static void displayResults(
        Map<String, Integer> portfolio,
        Map<String, Map<LocalDate, BigDecimal>> allHistoricalPrices
    ) {
        //

        Map<LocalDate, BigDecimal> portfolioHistory =
            calculatePortfolioHistory(portfolio, allHistoricalPrices);
    
        if (portfolioHistory.size() < 3) {
            System.out.println("Insufficient historical data.");
            return;
        }
    
        List<Double> dailyReturns =
            calculateDailyReturns(portfolioHistory);
    
        double performance =
            calculateHistoricalPerformance(portfolioHistory);
    
        double volatility =
            calculateVolatility(dailyReturns);
    
        LocalDate latestDate =
            Collections.max(portfolioHistory.keySet());
    
        BigDecimal portfolioValue =
            portfolioHistory.get(latestDate);
    
        Map<String, Double> exposure =
            calculatePortfolioExposure(
                portfolio, allHistoricalPrices, latestDate
            );
    
        System.out.println("----- Portfolio Risk Analysis -----");
    
        System.out.println("Date: " + latestDate);
    
        System.out.printf(
            "Total Portfolio Value: $%.2f%n", portfolioValue
        );
    
        System.out.printf(
            "Historical Performance: %.2f%%%n", performance
        );
    
        System.out.printf(
            "Daily Volatility: %.2f%%%n", volatility
        );
    
        System.out.println("\nPortfolio Exposure:");
    
        for (String stockName : exposure.keySet()) {
            System.out.printf(
                "%s: %.2f%%%n", stockName, exposure.get(stockName)
            );
        }
    }


    public static void main(String[] args) throws Exception {

        Map<String, Integer> portfolio = new HashMap<>();

        portfolio.put("AAPL", 10);
        portfolio.put("MSFT", 5);
        portfolio.put("AMZN", 20);

        Map<String, Map<LocalDate, BigDecimal>> allHistoricalPrices =
            new HashMap<>();

        for (String stockName : portfolio.keySet()) {
            allHistoricalPrices.put(
                stockName, getHistoricalStockPrice(stockName)
            );
        }

        displayResults(portfolio, allHistoricalPrices);
    }
}
