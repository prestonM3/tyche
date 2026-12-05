package com.tyche.model;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser; 

public class StockQuote {
    // field initialization from api structure
    private String symbol;
    private double currentPrice;
    private double change; 
    private double percentChange; 
    private double openPrice; 
    private double lowPrice;
    private double highPrice; 
    private double prevClosePrice; 
    private Integer time; 

    // constructor 
    public StockQuote(
        String symbol, 
        double currentPrice,
        double change, 
        double percentChange, 
        double highPrice, 
        double lowPrice, 
        double openPrice, 
        double prevClosePrice,
        Integer time) {
            this.symbol = symbol;
            this.currentPrice = currentPrice; 
            this.change = change;
            this.percentChange = percentChange;
            this.openPrice = openPrice;
            this.lowPrice = lowPrice;
            this.highPrice = highPrice;
            this.prevClosePrice = prevClosePrice;
            this.time = time;
        }

    // methods 
    public String getSymbol() {
        return symbol;
    }

    public double getCurrentPrice() {
        return currentPrice; 
    }

    public double getChange() {
        return change; 
    }

    public double getPercentChange() {
        return percentChange;
    }

    public double getOpenPrice() {
        return openPrice;
    }

    public double getLowPrice() {
        return lowPrice;
    }

    public double getHighPrice() {
        return highPrice;
    }

    public double getPrevClosePrice() {
        return prevClosePrice;
    }

    public Integer getTime() {
        return time; 
    }

    public static StockQuote fromJson(String symbol, String json) {
        JsonObject o = JsonParser.parseString(json).getAsJsonObject();

        // Finnhub returns a price of 0 for symbols that don't exist
        if (!o.has("c") || o.get("c").getAsDouble() == 0) {
            throw new IllegalArgumentException("Invalid symbol: " + symbol);
        }

        return new StockQuote(symbol,
            o.get("c").getAsDouble(),   // current price
            o.get("d").getAsDouble(),   // change 
            o.get("dp").getAsDouble(),  // percent change
            o.get("h").getAsDouble(),   // high 
            o.get("l").getAsDouble(),   // low
            o.get("o").getAsDouble(),   // open
            o.get("pc").getAsDouble(),  // previous close
            o.get("t").getAsInt()       // timestamp
        );
    }
}

