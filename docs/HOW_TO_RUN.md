# How to Run Tyche

1. install java 21 or newer 

2. install maven from https://maven.apache.org/install.html (or `brew install maven` on a Mac), check it works by running `mvn -v`

3. make a free account at https://finnhub.io to get api key
and copy api key from it

4. create the folder `src/main/resources` and in it a file `finnhub.properties` with one line `finnhub.api.key=YOUR_API_KEY`

5. open a terminal in project folder (one with pom.xml), run `mvn clean javafx:run`

6. explore the application !
- when you search a ticker (ex. aapl), it gets added to the watchlist (if its an actual ticker)
- click a ticker in the watchlist, then type how many shares and hit buy or sell on the right (you can only sell what you own) 


7. close the window to save your watchlist and portfolio, it will load again next time you run it 
