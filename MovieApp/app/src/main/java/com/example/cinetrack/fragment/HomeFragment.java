package com.example.cinetrack.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.cinetrack.R;
import com.example.cinetrack.adapter.MovieAdapter;
import com.example.cinetrack.api.ApiClient;
import com.example.cinetrack.api.ApiConfig;
import com.example.cinetrack.databinding.FragmentHomeBinding;
import com.example.cinetrack.model.Movie;
import com.example.cinetrack.utils.NetworkUtils;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.concurrent.Executors;

import retrofit2.Response;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private MovieAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        adapter = new MovieAdapter(movie -> {
            Bundle args = new Bundle();
            args.putInt("movieId", movie.getId());
            NavController navController = NavHostFragment.findNavController(this);
            navController.navigate(R.id.action_home_to_detail, args);
        });

        binding.recycler.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recycler.setAdapter(adapter);

        binding.swipeRefresh.setOnRefreshListener(this::loadMovies);

        // Find and set click listener for refresh button in error layout
        View refreshBtn = view.findViewById(R.id.btnRefresh);
        if (refreshBtn != null) {
            refreshBtn.setOnClickListener(v -> loadMovies());
        }

        loadMovies();
    }

    private void loadMovies() {
        if (!NetworkUtils.isConnected(requireContext())) {
            binding.loadingLayout.setVisibility(View.GONE);
            binding.errorLayout.setVisibility(View.VISIBLE);
            binding.swipeRefresh.setRefreshing(false);
            return;
        }

        binding.loadingLayout.setVisibility(View.VISIBLE);
        binding.errorLayout.setVisibility(View.GONE);

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Response response = ApiClient.getApiService().getPopularMovies(
                        ApiConfig.API_KEY,
                        ApiConfig.LANGUAGE,
                        1
                ).execute();

                handler.post(() -> {
                    if (binding == null) return;
                    binding.loadingLayout.setVisibility(View.GONE);
                    binding.swipeRefresh.setRefreshing(false);

                    if (response.isSuccessful() && response.body() != null) {
                        // Parse and update adapter
                        binding.errorLayout.setVisibility(View.GONE);
                    } else {
                        binding.errorLayout.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                handler.post(() -> {
                    if (binding == null) return;
                    binding.loadingLayout.setVisibility(View.GONE);
                    binding.swipeRefresh.setRefreshing(false);
                    binding.errorLayout.setVisibility(View.VISIBLE);
                });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
