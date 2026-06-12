package com.example.cinetrack.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ReviewResponse {

    @SerializedName("id")
    private int id;

    @SerializedName("page")
    private int page;

    @SerializedName("results")
    private List<Review> results;

    @SerializedName("total_results")
    private int totalResults;

    public int getId() { return id; }
    public int getPage() { return page; }
    public List<Review> getResults() { return results; }
    public int getTotalResults() { return totalResults; }
}
