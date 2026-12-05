package com.tyche.data;

import java.io.IOException;
import java.util.Properties;
import java.io.InputStream;

public class LoadProperties {

    // Load api key "securely" 

    public static String loadApiKey() throws IOException {
        Properties properties = new Properties();

        try (InputStream input = 
                LoadProperties.class 
                    .getClassLoader()
                    .getResourceAsStream("finnhub.properties")) {

            if (input == null) {
                throw new IOException("Could not find finnhub.properties");
            }

            properties.load(input);
        }

        String apiKey = properties.getProperty("finnhub.api.key");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IOException("Api key not found/missing");
        }

        return apiKey;
    }
}
