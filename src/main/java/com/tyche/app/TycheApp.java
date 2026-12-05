package com.tyche.app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.geometry.Insets;

// poll stuff
import com.tyche.data.QuotePoller;
import com.tyche.model.StockQuote;
import com.tyche.model.Watchlist;
import com.tyche.model.Portfolio;
import com.tyche.model.Position;
import com.tyche.storage.StorageManager;

import javafx.util.Duration;

// chart stuff
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

// watchlist stuff
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;

public class TycheApp extends Application {

    // API budget: chart = 1 call / 5s (12/min), refresh = 1 call / 2s (30/min) -> 42/min, under 60
    private static final int CHART_SECONDS = 5;
    private static final int REFRESH_SECONDS = 2;

    private final StorageManager storage = new StorageManager("tyche-data.json");
    private Watchlist watchlist;
    private Portfolio portfolio;

    // latest quote we have for each symbol (used by the watchlist + portfolio)
    private final Map<String, StockQuote> lastQuotes = new HashMap<>();
    private int refreshIndex = 0;

    // the symbol currently on the chart (null until its first valid quote)
    private StockQuote selectedQuote;

    // UI pieces used outside of start()
    private final QuotePoller chartPoller = new QuotePoller();
    private final XYChart.Series<Number, Number> series = new XYChart.Series<>();
    private final Label outputLabel = new Label();
    private final Label selectedLabel = new Label("Selected: none");
    private final Label totalLabel = new Label("Total P/L: $0.00");
    private final TextField qtyField = new TextField();
    private final ObservableList<String> items = FXCollections.observableArrayList();
    private final ListView<String> listView = new ListView<>(items);
    private final ObservableList<String> positionItems = FXCollections.observableArrayList();
    private long startTime;

    @Override
    public void start(Stage stage) {

        // LOAD saved watchlist + portfolio
        StorageManager.SaveData data = storage.load();
        watchlist = data.watchlist();
        portfolio = data.portfolio();

        TextField textField = new TextField();
        textField.setPromptText("Search a Ticker...");

        // CHART
        NumberAxis xAxis = new NumberAxis();
        xAxis.setLabel("Seconds");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Price");
        yAxis.setForceZeroInRange(false);

        LineChart<Number, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setLegendVisible(false);
        chart.getData().add(series);

        // WATCHLIST (shows price + change for each ticker)
        items.setAll(watchlist.getTickers());
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String ticker, boolean empty) {
                super.updateItem(ticker, empty);
                if (empty || ticker == null) { setText(null); return; }
                StockQuote q = lastQuotes.get(ticker);
                if (q == null) {
                    setText(ticker + "   loading...");
                } else {
                    setText(String.format("%s   $%.2f   %+.2f (%+.2f%%)",
                        ticker, q.getCurrentPrice(), q.getChange(), q.getPercentChange()));
                }
            }
        });

        // clicking a watchlist ticker shows its chart
        listView.getSelectionModel().selectedItemProperty().addListener((obs, old, ticker) -> {
            if (ticker != null) showChart(ticker);
        });

        Button removeBtn = new Button("Remove selected");
        removeBtn.setOnAction(e -> {
            String ticker = listView.getSelectionModel().getSelectedItem();
            if (ticker == null) return;
            listView.getSelectionModel().clearSelection();
            watchlist.removeTicker(ticker);
            items.remove(ticker);
        });

        // CHART POLLER: polls the selected symbol (runs off the UI thread so the UI never freezes)
        chartPoller.setPeriod(Duration.seconds(CHART_SECONDS));
        chartPoller.setRestartOnFailure(false); // stop on a bad symbol instead of retrying

        chartPoller.setOnSucceeded(e -> {
            StockQuote quote = chartPoller.getValue();
            boolean firstQuote = selectedQuote == null;
            selectedQuote = quote;
            selectedLabel.setText(String.format("Selected: %s  $%.2f", quote.getSymbol(), quote.getCurrentPrice()));
            updateQuote(quote);

            // chart
            double secondsElapsed = (System.currentTimeMillis() - startTime) / 1000.0;
            series.getData().add(new XYChart.Data<>(secondsElapsed, quote.getCurrentPrice()));

            // first valid quote -> add it to the watchlist
            String symbol = quote.getSymbol();
            if (firstQuote) outputLabel.setText("");
            if (firstQuote && !watchlist.contains(symbol)) {
                if (watchlist.addTicker(symbol)) {
                    items.add(symbol);
                } else {
                    outputLabel.setText("Watchlist is full (max " + Watchlist.MAX_SYMBOLS + ")");
                }
            }
        });

        chartPoller.setOnFailed(e -> {
            outputLabel.setText("Could not fetch the quote: " + chartPoller.getException().getMessage());
        });

        textField.setOnAction(e -> {
            String input = textField.getText().trim().toUpperCase();
            if (!input.isEmpty()) showChart(input);
        });

        // REFRESH POLLER: cycles through watchlist + portfolio symbols, one per call
        QuotePoller refreshPoller = new QuotePoller();
        refreshPoller.setPeriod(Duration.seconds(REFRESH_SECONDS));
        refreshPoller.setSymbol(nextRefreshSymbol());
        refreshPoller.setOnSucceeded(e -> {
            if (refreshPoller.getValue() != null) updateQuote(refreshPoller.getValue());
            refreshPoller.setSymbol(nextRefreshSymbol());
        });
        refreshPoller.setOnFailed(e -> refreshPoller.setSymbol(nextRefreshSymbol()));
        refreshPoller.start();

        // PORTFOLIO (buy / sell the selected symbol)
        qtyField.setPromptText("Shares");
        qtyField.setPrefWidth(80);
        Button buyBtn = new Button("Buy");
        Button sellBtn = new Button("Sell");
        buyBtn.setOnAction(e -> trade(true));
        sellBtn.setOnAction(e -> trade(false));

        ListView<String> positionsView = new ListView<>(positionItems);
        refreshPortfolio();

        // LAYOUT
        HBox topBar = new HBox(10, textField);
        topBar.setPadding(new Insets(15));
        HBox.setHgrow(textField, Priority.ALWAYS);

        chart.setMaxWidth(800);
        chart.setMaxHeight(500);

        VBox left = new VBox(10, new Label("Watchlist (max " + Watchlist.MAX_SYMBOLS + ")"), listView, removeBtn);
        left.setPadding(new Insets(0, 10, 10, 15));

        VBox right = new VBox(10,
            new Label("Portfolio (max " + Portfolio.MAX_SHARES + " shares per stock)"),
            selectedLabel,
            new HBox(10, qtyField, buyBtn, sellBtn),
            positionsView,
            totalLabel);
        right.setPadding(new Insets(0, 15, 10, 10));
        right.setPrefWidth(380);

        HBox bottom = new HBox(outputLabel);
        bottom.setPadding(new Insets(10, 15, 15, 15));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setLeft(left);
        root.setCenter(chart);
        root.setRight(right);
        root.setBottom(bottom);

        stage.setScene(new Scene(root, 1280, 800));
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setMaximized(true);

        stage.setTitle("Tyche Stock Dashboard");

        stage.show();
    }

    // SAVE watchlist + portfolio when the app closes
    @Override
    public void stop() {
        storage.save(watchlist, portfolio);
    }

    // start charting a symbol from scratch
    private void showChart(String symbol) {
        outputLabel.setText("Fetching quote for " + symbol + "...");
        selectedQuote = null;
        selectedLabel.setText("Selected: " + symbol);
        series.getData().clear();
        startTime = System.currentTimeMillis();
        chartPoller.setSymbol(symbol);
        chartPoller.restart();
    }

    // store a new quote and update the watchlist + portfolio with it
    private void updateQuote(StockQuote quote) {
        lastQuotes.put(quote.getSymbol(), quote);
        portfolio.updatePrice(quote.getSymbol(), quote.getCurrentPrice());
        listView.refresh();
        refreshPortfolio();
    }

    // next symbol for the refresh poller (watchlist + anything owned)
    private String nextRefreshSymbol() {
        List<String> symbols = new ArrayList<>(watchlist.getTickers());
        for (Position p : portfolio.getPositions()) {
            if (!symbols.contains(p.getSymbol())) symbols.add(p.getSymbol());
        }
        if (symbols.isEmpty()) return null;
        refreshIndex = (refreshIndex + 1) % symbols.size();
        return symbols.get(refreshIndex);
    }

    private void trade(boolean buy) {
        if (selectedQuote == null) {
            outputLabel.setText("Search a ticker first");
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
        } catch (NumberFormatException ex) {
            outputLabel.setText("Enter a whole number of shares");
            return;
        }
        if (qty <= 0) {
            outputLabel.setText("Shares must be more than 0");
            return;
        }

        String symbol = selectedQuote.getSymbol();
        double price = selectedQuote.getCurrentPrice();
        boolean ok = buy ? portfolio.buy(symbol, qty, price) : portfolio.sell(symbol, qty);

        if (ok) {
            outputLabel.setText(String.format("%s %d %s at $%.2f", buy ? "Bought" : "Sold", qty, symbol, price));
        } else if (buy) {
            outputLabel.setText("Order rejected: max " + Portfolio.MAX_SHARES + " shares per stock");
        } else {
            outputLabel.setText("Order rejected: you only own " + portfolio.getShares(symbol) + " shares of " + symbol);
        }
        refreshPortfolio();
    }

    private void refreshPortfolio() {
        positionItems.clear();
        for (Position p : portfolio.getPositions()) {
            positionItems.add(String.format("%s   %d sh   avg $%.2f   now $%.2f   P/L $%.2f",
                p.getSymbol(), p.getShares(), p.getAvgCost(), p.getLastPrice(), p.getProfitLoss()));
        }
        totalLabel.setText(String.format("Total P/L: $%.2f", portfolio.getTotalPL()));
    }

    public static void main(String[] args) {
        launch(args);

    }
}
