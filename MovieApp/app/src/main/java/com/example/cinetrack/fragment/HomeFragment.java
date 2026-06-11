package com.example.cinetrack.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.viewpager2.widget.ViewPager2;

import com.example.cinetrack.R;
import com.example.cinetrack.adapter.BannerAdapter;
import com.example.cinetrack.adapter.MovieHorizontalAdapter;
import com.example.cinetrack.api.ApiClient;
import com.example.cinetrack.api.ApiConfig;
import com.example.cinetrack.databinding.FragmentHomeBinding;
import com.example.cinetrack.model.Movie;
import com.example.cinetrack.model.MovieResponse;
import com.example.cinetrack.utils.NetworkUtils;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private BannerAdapter bannerAdapter;
    private MovieHorizontalAdapter trendingAdapter, topRatedAdapter, nowPlayingAdapter;
    private final ExecutorService executor = Executors.newFixedThreadPool(3);
    private final Handler handler = new Handler(Looper.getMainLooper());

    // Auto-scroll banner
    private final Handler autoScrollHandler = new Handler(Looper.getMainLooper());
    private Runnable autoScrollRunnable;
    private int currentBannerPage = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupAdapters();
        setupSectionHeaders();
        loadAllSections();

        binding.btnRefresh.setOnClickListener(v -> loadAllSections());
    }

    private void setupAdapters() {
        // Banner
        bannerAdapter = new BannerAdapter(movie -> navigateToDetail(movie.getId()));
        binding.viewPagerBanner.setAdapter(bannerAdapter);

        // Trending
        trendingAdapter = new MovieHorizontalAdapter(movie -> navigateToDetail(movie.getId()));
        binding.rvTrending.setLayoutManager(
            new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvTrending.setAdapter(trendingAdapter);

        // Top Rated
        topRatedAdapter = new MovieHorizontalAdapter(movie -> navigateToDetail(movie.getId()));
        binding.rvTopRated.setLayoutManager(
            new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvTopRated.setAdapter(topRatedAdapter);

        // Now Playing
        nowPlayingAdapter = new MovieHorizontalAdapter(movie -> navigateToDetail(movie.getId()));
        binding.rvNowPlaying.setLayoutManager(
            new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvNowPlaying.setAdapter(nowPlayingAdapter);
    }

    private void setupSectionHeaders() {
        // Set judul tiap section header
        try {
            View sectionTrending = binding.getRoot().findViewById(R.id.sectionTrending);
            ((TextView) sectionTrending.findViewById(R.id.tvSectionTitle)).setText("🔥 Trending Now");

            View sectionTopRated = binding.getRoot().findViewById(R.id.sectionTopRated);
            ((TextView) sectionTopRated.findViewById(R.id.tvSectionTitle)).setText("⭐ Top Rated");

            View sectionNowPlaying = binding.getRoot().findViewById(R.id.sectionNowPlaying);
            ((TextView) sectionNowPlaying.findViewById(R.id.tvSectionTitle)).setText("🎬 Now Playing");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadAllSections() {
        if (getContext() == null || !NetworkUtils.isConnected(requireContext())) {
            showError();
            return;
        }
        showLoading();

        // Fetch semua section secara paralel
        if (!executor.isShutdown()) {
            executor.execute(() -> fetchSection("popular"));
            executor.execute(() -> fetchSection("top_rated"));
            executor.execute(() -> fetchSection("now_playing"));
        }
    }

    private void fetchSection(String type) {
        try {
            Response<MovieResponse> response = null;

            switch (type) {
                case "popular":
                    response = ApiClient.getApiService()
                        .getPopularMovies(ApiConfig.API_KEY, "id-ID", 1).execute();
                    break;
                case "top_rated":
                    response = ApiClient.getApiService()
                        .getTopRatedMovies(ApiConfig.API_KEY, "id-ID", 1).execute();
                    break;
                case "now_playing":
                    response = ApiClient.getApiService()
                        .getNowPlayingMovies(ApiConfig.API_KEY, "id-ID", 1).execute();
                    break;
            }

            if (response != null && response.isSuccessful() && response.body() != null) {
                List<Movie> movies = response.body().getResults();
                handler.post(() -> {
                    if (binding == null) return;
                    switch (type) {
                        case "popular":
                            bannerAdapter.submitList(movies);
                            trendingAdapter.submitList(movies);
                            setupAutoScroll();
                            setupBannerDots(Math.min(5, movies.size()));
                            showContent();
                            break;
                        case "top_rated":
                            topRatedAdapter.submitList(movies);
                            break;
                        case "now_playing":
                            nowPlayingAdapter.submitList(movies);
                            break;
                    }
                });
            } else {
                handler.post(this::showError);
            }
        } catch (IOException e) {
            handler.post(this::showError);
        }
    }

    private void setupAutoScroll() {
        if (binding == null) return;
        
        autoScrollHandler.removeCallbacks(autoScrollRunnable);
        autoScrollRunnable = () -> {
            if (binding == null) return;
            if (bannerAdapter.getItemCount() > 0) {
                currentBannerPage = (currentBannerPage + 1) % bannerAdapter.getItemCount();
                binding.viewPagerBanner.setCurrentItem(currentBannerPage, true);
            }
            autoScrollHandler.postDelayed(autoScrollRunnable, 3000);
        };
        autoScrollHandler.postDelayed(autoScrollRunnable, 3000);

        // Update dots saat swipe manual
        binding.viewPagerBanner.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                currentBannerPage = position;
                updateDots(position);
            }
        });
    }

    private void setupBannerDots(int count) {
        if (binding == null || getContext() == null) return;
        binding.dotsContainer.removeAllViews();
        for (int i = 0; i < count; i++) {
            TextView dot = new TextView(getContext());
            dot.setText("●");
            dot.setTextSize(8f);
            dot.setPadding(4, 0, 4, 0);
            dot.setTextColor(i == 0 ? 0xFFFF6B35 : 0xFFCCCCCC);
            binding.dotsContainer.addView(dot);
        }
    }

    private void updateDots(int activeIndex) {
        if (binding == null) return;
        LinearLayout dots = binding.dotsContainer;
        for (int i = 0; i < dots.getChildCount(); i++) {
            ((TextView) dots.getChildAt(i))
                .setTextColor(i == activeIndex ? 0xFFFF6B35 : 0xFFCCCCCC);
        }
    }

    private void navigateToDetail(int movieId) {
        if (!isAdded()) return;
        Bundle bundle = new Bundle();
        bundle.putInt("movieId", movieId);
        NavController navController = NavHostFragment.findNavController(this);
        navController.navigate(R.id.action_home_to_detail, bundle);
    }

    private void showLoading() {
        if (binding == null) return;
        binding.loadingLayout.setVisibility(View.VISIBLE);
        binding.errorLayout.setVisibility(View.GONE);
        binding.nestedScroll.setVisibility(View.GONE);
    }

    private void showContent() {
        if (binding == null) return;
        binding.loadingLayout.setVisibility(View.GONE);
        binding.errorLayout.setVisibility(View.GONE);
        binding.nestedScroll.setVisibility(View.VISIBLE);
    }

    private void showError() {
        if (binding == null) return;
        binding.loadingLayout.setVisibility(View.GONE);
        binding.errorLayout.setVisibility(View.VISIBLE);
        binding.nestedScroll.setVisibility(View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        autoScrollHandler.removeCallbacks(autoScrollRunnable);
        binding = null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }
}
