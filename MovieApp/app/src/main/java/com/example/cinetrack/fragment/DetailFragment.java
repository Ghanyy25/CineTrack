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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.cinetrack.R;
import com.example.cinetrack.adapter.CastAdapter;
import com.example.cinetrack.adapter.ReviewAdapter;
import com.example.cinetrack.api.ApiClient;
import com.example.cinetrack.api.ApiConfig;
import com.example.cinetrack.database.FavoriteDao;
import com.example.cinetrack.databinding.FragmentDetailBinding;
import com.example.cinetrack.model.Cast;
import com.example.cinetrack.model.CreditsResponse;
import com.example.cinetrack.model.Movie;
import com.example.cinetrack.model.Review;
import com.example.cinetrack.model.ReviewResponse;
import com.example.cinetrack.model.Video;
import com.example.cinetrack.model.VideoResponse;

import java.util.List;
import java.util.concurrent.Executors;

import retrofit2.Response;

public class DetailFragment extends Fragment {

    private FragmentDetailBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private FavoriteDao dao;
    private Movie currentMovie;
    private String youtubeKey;
    private boolean isFavorited = false;
    private ReviewAdapter reviewAdapter;
    private CastAdapter castAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dao = new FavoriteDao(requireContext());

        // Setup ReviewAdapter
        reviewAdapter = new ReviewAdapter();
        binding.rvReviews.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvReviews.setAdapter(reviewAdapter);

        // Setup CastAdapter
        castAdapter = new CastAdapter();
        binding.rvCast.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvCast.setAdapter(castAdapter);

        // Back button
        binding.btnBack.setOnClickListener(v -> {
            NavController navController = NavHostFragment.findNavController(this);
            navController.popBackStack();
        });

        Bundle args = getArguments();
        int movieId = args != null ? args.getInt("movieId", 0) : 0;

        loadMovieDetail(movieId);
        loadMovieVideos(movieId);
        loadMovieReviews(movieId);
        loadMovieCredits(movieId);
        checkIfFavorited(movieId);

        binding.btnShare.setOnClickListener(v -> shareMovie());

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

        binding.btnWatchYoutube.setOnClickListener(v -> openYoutube());
    }

    // ── Movie Detail ──────────────────────────────────────────────────────────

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

    // ── Trailer ───────────────────────────────────────────────────────────────

    private void loadMovieVideos(int movieId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Response<VideoResponse> response = ApiClient.getApiService()
                        .getMovieVideos(movieId, ApiConfig.API_KEY)
                        .execute();
                handler.post(() -> {
                    if (response.isSuccessful() && response.body() != null) {
                        String trailerKey = null;
                        if (response.body().getResults() != null) {
                            for (Video video : response.body().getResults()) {
                                if ("YouTube".equals(video.getSite()) &&
                                        ("Trailer".equals(video.getType()) || "Teaser".equals(video.getType()))) {
                                    trailerKey = video.getKey();
                                    break;
                                }
                            }
                        }
                        if (trailerKey != null) showTrailerThumbnail(trailerKey);
                        else showNoTrailer();
                    } else {
                        showNoTrailer();
                    }
                });
            } catch (Exception e) {
                handler.post(this::showNoTrailer);
            }
        });
    }

    private void showTrailerThumbnail(String videoKey) {
        if (binding == null) return;
        youtubeKey = videoKey;

        String thumbnailUrl = "https://img.youtube.com/vi/" + videoKey + "/maxresdefault.jpg";
        Glide.with(this)
                .load(thumbnailUrl)
                .error(Glide.with(this)
                        .load("https://img.youtube.com/vi/" + videoKey + "/hqdefault.jpg"))
                .centerCrop()
                .into(binding.youtubePlayer);

        binding.youtubePlayer.setVisibility(View.VISIBLE);
        binding.thumbnailOverlay.setVisibility(View.VISIBLE);
        binding.playButtonLayout.setVisibility(View.VISIBLE);
        binding.noTrailerLayout.setVisibility(View.GONE);
        binding.btnWatchYoutube.setEnabled(true);
        binding.cardTrailer.setOnClickListener(v -> openYoutube());
    }

    private void showNoTrailer() {
        if (binding == null) return;
        youtubeKey = null;
        binding.youtubePlayer.setVisibility(View.GONE);
        binding.thumbnailOverlay.setVisibility(View.GONE);
        binding.playButtonLayout.setVisibility(View.GONE);
        binding.noTrailerLayout.setVisibility(View.VISIBLE);
        binding.btnWatchYoutube.setEnabled(false);
    }

    private void openYoutube() {
        if (youtubeKey == null) return;
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:" + youtubeKey)));
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.youtube.com/watch?v=" + youtubeKey)));
        }
    }

    // ── Reviews ───────────────────────────────────────────────────────────────

    private void loadMovieReviews(int movieId) {
        binding.reviewLoadingLayout.setVisibility(View.VISIBLE);
        binding.reviewEmptyLayout.setVisibility(View.GONE);
        binding.rvReviews.setVisibility(View.GONE);

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Response<ReviewResponse> response = ApiClient.getApiService()
                        .getMovieReviews(movieId, ApiConfig.API_KEY, "en-US", 1)
                        .execute();

                handler.post(() -> {
                    if (binding == null) return;
                    binding.reviewLoadingLayout.setVisibility(View.GONE);

                    if (response.isSuccessful() && response.body() != null) {
                        List<Review> reviews = response.body().getResults();
                        int total = response.body().getTotalResults();

                        if (reviews != null && !reviews.isEmpty()) {
                            // Batasi maksimal 10 ulasan
                            List<Review> limited = reviews.size() > 10
                                    ? reviews.subList(0, 10) : reviews;
                            reviewAdapter.submitList(limited);
                            binding.rvReviews.setVisibility(View.VISIBLE);
                            binding.reviewEmptyLayout.setVisibility(View.GONE);

                            // Tampilkan jumlah review
                            binding.tvReviewCount.setVisibility(View.VISIBLE);
                            binding.tvReviewCount.setText(limited.size() + " dari " + total + " ulasan");
                        } else {
                            binding.reviewEmptyLayout.setVisibility(View.VISIBLE);
                            binding.rvReviews.setVisibility(View.GONE);
                        }
                    } else {
                        binding.reviewEmptyLayout.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                handler.post(() -> {
                    if (binding == null) return;
                    binding.reviewLoadingLayout.setVisibility(View.GONE);
                    binding.reviewEmptyLayout.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    // ── Cast & Crew ──────────────────────────────────────────────────────────

    private void loadMovieCredits(int movieId) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Response<CreditsResponse> response = ApiClient.getApiService()
                        .getMovieCredits(movieId, ApiConfig.API_KEY)
                        .execute();
                handler.post(() -> {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Cast> castList = response.body().getCast();
                        if (castList != null && !castList.isEmpty()) {
                            // Batasi maksimal 15 aktor agar tidak terlalu panjang
                            List<Cast> limited = castList.size() > 15 ? castList.subList(0, 15) : castList;
                            castAdapter.submitList(limited);
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // ── Share ───────────────────────────────────────────────────────────────

    private void shareMovie() {
        if (currentMovie == null) return;

        String shareText = "Ayo nonton " + (currentMovie.getTitle() != null ? currentMovie.getTitle() : "Film ini") + "!\n\n" +
                "Rating: " + String.format("%.1f/10", currentMovie.getRating() != null ? currentMovie.getRating() : 0f) + "\n\n" +
                "Temukan info selengkapnya di aplikasi CineTrack!";

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, currentMovie.getTitle());
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

        startActivity(Intent.createChooser(shareIntent, "Bagikan film ini via"));
    }

    // ── Favorites ─────────────────────────────────────────────────────────────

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
