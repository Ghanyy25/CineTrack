package com.example.cinetrack.model;

import com.google.gson.annotations.SerializedName;

public class Review {

    @SerializedName("id")
    private String id;

    @SerializedName("author")
    private String author;

    @SerializedName("content")
    private String content;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("author_details")
    private AuthorDetails authorDetails;

    public String getId() { return id; }
    public String getAuthor() { return author; }
    public String getContent() { return content; }
    public String getCreatedAt() { return createdAt; }
    public AuthorDetails getAuthorDetails() { return authorDetails; }

    public static class AuthorDetails {
        @SerializedName("name")
        private String name;

        @SerializedName("username")
        private String username;

        @SerializedName("avatar_path")
        private String avatarPath;

        @SerializedName("rating")
        private Float rating;

        public String getName() { return name; }
        public String getUsername() { return username; }
        public String getAvatarPath() { return avatarPath; }
        public Float getRating() { return rating; }
    }
}
