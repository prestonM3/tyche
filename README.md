# Tyche

Tyche is a simple stock dashboard made with Java and JavaFX for my OOP class. it uses the Finnhub API to get live stock prices.

## what it does

- search a ticker (like AAPL) and it shows a live chart of the price that updates every few seconds
- every real ticker you search gets added to your watchlist, which shows the price and change for each one (max 10 tickers so it doesnt go over the API limit)
- you can buy and sell shares of a stock with fake trading, no money involved, just a limit of 5000 shares per stock
- your portfolio shows what you own, the average price you paid, and your profit/loss
- your watchlist and portfolio save when you close the app and load back next time

## how to run

see [HOW_TO_RUN.md](docs/HOW_TO_RUN.md)
