package com.tyche.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.tyche.model.Portfolio;
import com.tyche.model.Watchlist;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// saves and loads the watchlist + portfolio as one JSON file
public class StorageManager {
    public record SaveData(Watchlist watchlist, Portfolio portfolio) {}

    private final Path filePath;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public StorageManager(String filePath) {
        this.filePath = Path.of(filePath);
    }

    public void save(Watchlist watchlist, Portfolio portfolio) {
        try {
            Files.writeString(filePath, gson.toJson(new SaveData(watchlist, portfolio)));
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    public SaveData load() {
        try {
            SaveData data = gson.fromJson(Files.readString(filePath), SaveData.class);
            if (data != null && data.watchlist() != null && data.portfolio() != null) {
                return data;
            }
        } catch (Exception e) {
            System.out.println("No saved data, starting fresh");
        }
        // first run (or bad file): default watchlist, empty portfolio
        return new SaveData(new Watchlist(new ArrayList<>(List.of("AAPL", "MSFT"))), new Portfolio());
    }
}
