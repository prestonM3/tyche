package com.tyche.data;
import com.tyche.model.StockQuote;

import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;

public class QuotePoller extends ScheduledService<StockQuote>{
    private String symbol;

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    @Override
    protected Task<StockQuote> createTask() {
        String s = symbol; // copy so changing the symbol mid-request is safe
        return new Task<>() {
            @Override 
            protected StockQuote call() throws Exception {
                if (s == null) {
                    return null; // nothing to fetch
                }
                String json = FetchQuote.fetchQuote(s);
                return StockQuote.fromJson(s, json);
            }
        };
    }
}
