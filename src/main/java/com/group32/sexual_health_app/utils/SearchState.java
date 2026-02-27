package com.group32.sexual_health_app.utils;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class SearchState {
    private static SearchState instance;
    private final StringProperty searchQuery = new SimpleStringProperty("");

    private SearchState() {}

    public static SearchState getInstance() {
        if (instance == null) {
            instance = new SearchState();
        }
        return instance;
    }

    public StringProperty searchQueryProperty() {
        return searchQuery;
    }

    public String getSearchQuery() {
        return searchQuery.get();
    }

    public void setSearchQuery(String query) {
        this.searchQuery.set(query);
    }
}
