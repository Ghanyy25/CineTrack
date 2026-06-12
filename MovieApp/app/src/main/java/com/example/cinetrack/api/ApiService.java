package com.example.cinetrack.api;

import com.example.cinetrack.model.CreditsResponse;
import com.example.cinetrack.model.Movie;
import com.example.cinetrack.model.MovieResponse;
import com.example.cinetrack.model.ReviewResponse;
import com.example.cinetrack.model.VideoResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    @GET("movie/popular")
    Call<MovieResponse> getPopularMovies(
        @Query("api_key") String apiKey,
        @Query("language") String language,
        @Query("page") int page
    );

    @GET("movie/top_rated")
    Call<MovieResponse> getTopRated(
        @Query("api_key") String apiKey,
        @Query("language") String language,
        @Query("page") int page
    );

    @GET("movie/top_rated")
    Call<MovieResponse> getTopRatedMovies(
        @Query("api_key") String apiKey,
        @Query("language") String language,
        @Query("page") int page
    );

    @GET("movie/now_playing")
    Call<MovieResponse> getNowPlayingMovies(
        @Query("api_key") String apiKey,
        @Query("language") String language,
        @Query("page") int page
    );

    @GET("search/movie")
    Call<MovieResponse> searchMovies(
        @Query("api_key") String apiKey,
        @Query("query") String query,
        @Query("language") String language
    );

    @GET("movie/{id}/videos")
    Call<VideoResponse> getMovieVideos(
        @Path("id") int movieId,
        @Query("api_key") String apiKey
    );

    @GET("movie/{id}")
    Call<Movie> getMovieDetail(
        @Path("id") int movieId,
        @Query("api_key") String apiKey,
        @Query("language") String language
    );

    @GET("movie/{id}/reviews")
    Call<ReviewResponse> getMovieReviews(
        @Path("id") int movieId,
        @Query("api_key") String apiKey,
        @Query("language") String language,
        @Query("page") int page
    );

    @GET("movie/{id}/credits")
    Call<CreditsResponse> getMovieCredits(
        @Path("id") int movieId,
        @Query("api_key") String apiKey
    );
}

