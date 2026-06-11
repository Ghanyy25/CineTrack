package com.example.cinetrack.fragment;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import com.bumptech.glide.Glide;
import com.example.cinetrack.R;
import com.example.cinetrack.api.ApiClient;
import com.example.cinetrack.api.ApiConfig;
import com.example.cinetrack.database.FavoriteDao;
import com.example.cinetrack.databinding.FragmentDetailBinding;
import com.example.cinetrack.model.Movie;
import com.example.cinetrack.model.Video;
import com.example.cinetrack.model.VideoResponse;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer;
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener;

import java.util.concurrent.Executors;

import retrofit2.Response;

public class DetailFragment extends Fragment {

    private FragmentDetailBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private FavoriteDao dao;
    private Movie currentMovie;
    private String youtubeKey;
    private boolean isFavorited = false;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dao = new FavoriteDao(requireContext());

        // Back button
        binding.btnBack.setOnClickListener(v -> {
            NavController navController = NavHostFragment.findNavController(this);
            navController.popBackStack();
        });

        Bundle args = getArguments();
        int movieId = args != null ? args.getInt("movieId", 0) : 0;

        loadMovieDetail(movieId);
        loadMovieVideos(movieId);
        checkIfFavorited(movieId);

        binding.fabFavorite.setOnClickListener(v -> {
            if (currentMovie != null) {
                if (isFavorited) {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        dao.deleteFavorite(currentMovie.getId());
                        handler.post(() -> {
                            isFavorited = false;
                            updateFabIcon();
                        });
                    });
                } else {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        dao.insertFavorite(currentMovie);
                        handler.post(() -> {
                            isFavorited = true;
                            updateFabIcon();
                        });
                    });
                }
            }
        });

        binding.btnWatchYoutube.setOnClickListener(v -> {
            if (youtubeKey != null) {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:" + youtubeKey));
                    startActivity(intent);
                } catch (Exception e) {
                    // Fallback to YouTube web
                    Intent webIntent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://www.youtube.com/watch?v=" + youtubeKey));
                    startActivity(webIntent);
                }
            }
        });
    }

    private void loadMovieDetail(int movieId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Response<Movie> response = ApiClient.getApiService()
                        .getMovieDetail(movieId, ApiConfig.API_KEY, ApiConfig.LANGUAGE)
                        .execute();

                handler.post(() -> {
                    if (response.isSuccessful() && response.body() != null) {
                        currentMovie = response.body();
                        displayMovieDetail(currentMovie);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void displayMovieDetail(Movie movie) {
        binding.tvTitle.setText(movie.getTitle() != null ? movie.getTitle() : "Unknown");
        binding.tvOverview.setText(movie.getOverview() != null ? movie.getOverview() : "No overview available");
        binding.tvRating.setText(String.format("%.1f/10", movie.getRating() != null ? movie.getRating() : 0f));
        binding.tvReleaseDate.setText("Release: " + (movie.getReleaseDate() != null ? movie.getReleaseDate() : "Unknown"));

        Glide.with(binding.ivBackdrop.getContext())
                .load(ApiConfig.IMAGE_BASE_URL + movie.getBackdropPath())
                .centerCrop()
                .into(binding.ivBackdrop);
    }

    private void loadMovieVideos(int movieId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Response<VideoResponse> response = ApiClient.getApiService()
                        .getMovieVideos(movieId, ApiConfig.API_KEY)
                        .execute();

                handler.post(() -> {
                    if (response.isSuccessful() && response.body() != null) {
                        // Parse videos and find trailer
                        VideoResponse videoResponse = response.body();
                        String trailerKey = null;
                        
                        if (videoResponse.getResults() != null && !videoResponse.getResults().isEmpty()) {
                            for (Video video : videoResponse.getResults()) {
                                if ("YouTube".equals(video.getSite()) && ("Trailer".equals(video.getType()) || "Teaser".equals(video.getType()))) {
                                    trailerKey = video.getKey();
                                    break;
                                }
                            }
                        }
                        
                        youtubeKey = trailerKey;
                        if (youtubeKey != null) {
                            initializeYoutubePlayer(youtubeKey);
                        } else {
                            binding.youtubePlayer.setVisibility(View.GONE);
                            binding.noTrailerLayout.setVisibility(View.VISIBLE);
                            binding.btnWatchYoutube.setEnabled(false);
                        }
                    } else {
                        binding.youtubePlayer.setVisibility(View.GONE);
                        binding.noTrailerLayout.setVisibility(View.VISIBLE);
                        binding.btnWatchYoutube.setEnabled(false);
                    }
                });
            } catch (Exception e) {
                handler.post(() -> {
                    binding.youtubePlayer.setVisibility(View.GONE);
                    binding.noTrailerLayout.setVisibility(View.VISIBLE);
                    binding.btnWatchYoutube.setEnabled(false);
                });
            }
        });
    }

    private boolean isPlayerInitialized = false;

    private void initializeYoutubePlayer(String videoKey) {
        binding.youtubePlayer.setVisibility(View.VISIBLE);
        binding.noTrailerLayout.setVisibility(View.GONE);
        binding.btnWatchYoutube.setEnabled(true);

        // Pastikan observer dan listener hanya dipasang SATU KALI
        if (!isPlayerInitialized) {
            getLifecycle().addObserver(binding.youtubePlayer);

            binding.youtubePlayer.addYouTubePlayerListener(new AbstractYouTubePlayerListener() {
                @Override
                public void onReady(YouTubePlayer youTubePlayer) {
                    // Gunakan cueVideo (hanya memuat thumbnail, tidak otomatis putar)
                    // atau loadVideo (langsung putar otomatis)
                    youTubePlayer.cueVideo(videoKey, 0f);
                }
            });
            isPlayerInitialized = true;
        }
    }
    private void checkIfFavorited(int movieId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            isFavorited = dao.isFavorite(movieId);
            handler.post(this::updateFabIcon);
        });
    }

    private void updateFabIcon() {
        binding.fabFavorite.setImageResource(
                isFavorited ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_outline
        );
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
