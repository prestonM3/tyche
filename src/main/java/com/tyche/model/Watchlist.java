package com.tyche.model;

import java.util.List;

public class Watchlist {
    // cap on symbols so polling stays under Finnhub's 60 calls/min
    public static final int MAX_SYMBOLS = 10;

    private List<String> tickers;

    public Watchlist(List<String> tickers) {
        this.tickers = tickers;
    }

    // getter
    public List<String> getTickers() {
        return tickers;
    }

    public boolean contains(String ticker) {
        return tickers.contains(ticker);
    }

    public boolean isFull() {
        return tickers.size() >= MAX_SYMBOLS;
    }

    // add (returns false if already there or full)
    public boolean addTicker(String ticker) {
        if (contains(ticker) || isFull()) {
            return false;
        }
        tickers.add(ticker);
        return true;
    }

    // remove 
    public void removeTicker(String ticker) {
        tickers.remove(ticker);
    }
}
