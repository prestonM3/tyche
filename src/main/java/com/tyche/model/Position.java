package com.tyche.model;

// shares the user owns of one stock
public class Position {
    private String symbol;
    private int shares;
    private double avgCost;
    private double lastPrice;

    public Position(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getShares() {
        return shares;
    }

    public double getAvgCost() {
        return avgCost;
    }

    public double getLastPrice() {
        return lastPrice;
    }

    public void setLastPrice(double lastPrice) {
        this.lastPrice = lastPrice;
    }

    public void addShares(int qty, double price) {
        // new average cost = total cost / total shares
        avgCost = (shares * avgCost + qty * price) / (shares + qty);
        shares += qty;
        lastPrice = price;
    }

    public void removeShares(int qty) {
        shares -= qty;
    }

    public double getProfitLoss() {
        return (lastPrice - avgCost) * shares;
    }
}
