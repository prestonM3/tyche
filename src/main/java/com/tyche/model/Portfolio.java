package com.tyche.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

// simulated portfolio: no cash, just a 5000 share limit per stock
public class Portfolio {
    public static final int MAX_SHARES = 5000;

    private Map<String, Position> positions = new LinkedHashMap<>();

    public Collection<Position> getPositions() {
        return positions.values();
    }

    public int getShares(String symbol) {
        Position p = positions.get(symbol);
        return p == null ? 0 : p.getShares();
    }

    // returns false (order rejected) if it would go over the share limit
    public boolean buy(String symbol, int qty, double price) {
        if (qty <= 0 || getShares(symbol) + qty > MAX_SHARES) {
            return false;
        }
        positions.computeIfAbsent(symbol, Position::new).addShares(qty, price);
        return true;
    }

    // returns false (order rejected) if the user doesn't own enough shares
    public boolean sell(String symbol, int qty) {
        if (qty <= 0 || getShares(symbol) < qty) {
            return false;
        }
        Position p = positions.get(symbol);
        p.removeShares(qty);
        if (p.getShares() == 0) {
            positions.remove(symbol);
        }
        return true;
    }

    public void updatePrice(String symbol, double price) {
        Position p = positions.get(symbol);
        if (p != null) {
            p.setLastPrice(price);
        }
    }

    public double getTotalPL() {
        double total = 0;
        for (Position p : positions.values()) {
            total += p.getProfitLoss();
        }
        return total;
    }
}
