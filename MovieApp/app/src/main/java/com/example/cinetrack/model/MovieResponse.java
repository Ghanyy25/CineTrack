package com.example.cinetrack.model;

import java.util.List;

public class MovieResponse {
    private int page;
    private List<Movie> results;
    private int total_results;
    private int total_pages;

    public int getPage() { return page; }
    public List<Movie> getResults() { return results; }
    public int getTotalResults() { return total_results; }
    public int getTotalPages() { return total_pages; }
}
