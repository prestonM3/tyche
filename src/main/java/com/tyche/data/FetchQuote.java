package com.tyche.data;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class FetchQuote {
    public static String fetchQuote(String symbol) throws IOException, InterruptedException {

        String apiKey = LoadProperties.loadApiKey();

        String url = "https://finnhub.io/api/v1/quote"
                + "?symbol=" + symbol
                + "&token=" + apiKey;
        
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .GET() 
            .build();
        
        HttpClient client = HttpClient.newHttpClient();

        HttpResponse<String> response = client.send(
            request, 
            HttpResponse.BodyHandlers.ofString()
        );

        return response.body();
    }

    // test it
    public static void main(String[] args) throws IOException, InterruptedException {
        
        String symbol = "AAPL";
        String quote = fetchQuote(symbol);
        System.out.println(quote);
    }
}
