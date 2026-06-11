package com.example.cinetrack.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.cinetrack.R;
import com.example.cinetrack.adapter.MovieAdapter;
import com.example.cinetrack.api.ApiClient;
import com.example.cinetrack.api.ApiConfig;
import com.example.cinetrack.databinding.FragmentSearchBinding;
import com.example.cinetrack.database.FavoriteDao;
import com.example.cinetrack.model.MovieResponse;
import com.example.cinetrack.utils.NetworkUtils;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.concurrent.Executors;

import retrofit2.Response;

public class SearchFragment extends Fragment {

    private FragmentSearchBinding binding;
    private final Handler executor = null;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private MovieAdapter adapter;
    private FavoriteDao favoriteDao;
    private Runnable searchRunnable;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        favoriteDao = new FavoriteDao(requireContext());

        adapter = new MovieAdapter(movie -> {
            Bundle args = new Bundle();
            args.putInt("movieId", movie.getId());
            NavController navController = NavHostFragment.findNavController(this);
            navController.navigate(R.id.action_search_to_detail, args);
        }, favoriteDao);

        binding.recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recycler.setAdapter(adapter);

        // Get reference to TextInputEditText from the TextInputLayout
        TextInputEditText searchEditText = view.findViewById(R.id.etSearch);

        if (searchEditText != null) {
            searchEditText.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (searchRunnable != null) {
                        searchHandler.removeCallbacks(searchRunnable);
                    }
                    String query = s.toString().trim();
                    searchRunnable = () -> {
                        if (!query.isEmpty()) {
                            searchMovies(query);
                        } else {
                            adapter.submitList(null);
                            binding.emptyLayout.setVisibility(View.VISIBLE);
                            binding.recycler.setVisibility(View.GONE);
                        }
                    };
                    searchHandler.postDelayed(searchRunnable, 500);
                }
            });
        }

        // Find and set click listener for refresh button in error layout
        MaterialButton btnRefresh = view.findViewById(R.id.btnRefresh);
        if (btnRefresh != null) {
            final String[] finalQuery = new String[]{""};
            if (searchEditText != null) {
                finalQuery[0] = searchEditText.getText().toString().trim();
            }
            btnRefresh.setOnClickListener(v -> {
                if (!finalQuery[0].isEmpty()) {
                    searchMovies(finalQuery[0]);
                }
            });
        }

        binding.emptyLayout.setVisibility(View.VISIBLE);
        binding.recycler.setVisibility(View.GONE);
    }

    private void searchMovies(String query) {
        if (!NetworkUtils.isConnected(requireContext())) {
            binding.errorLayout.setVisibility(View.VISIBLE);
            View progressBar = binding.getRoot().findViewById(R.id.progressBar);
            if (progressBar != null) {
                progressBar.setVisibility(View.GONE);
            }
            binding.recycler.setVisibility(View.GONE);
            binding.emptyLayout.setVisibility(View.GONE);
            return;
        }

        View progressBar = binding.getRoot().findViewById(R.id.progressBar);
        if (progressBar != null) {
            progressBar.setVisibility(View.VISIBLE);
        }
        binding.errorLayout.setVisibility(View.GONE);
        binding.emptyLayout.setVisibility(View.GONE);

        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Response<MovieResponse> response = ApiClient.getApiService().searchMovies(
                        ApiConfig.API_KEY,
                        query,
                        ApiConfig.LANGUAGE
                ).execute();

                handler.post(() -> {
                    View pb = binding.getRoot().findViewById(R.id.progressBar);
                    if (pb != null) {
                        pb.setVisibility(View.GONE);
                    }

                    if (response.isSuccessful() && response.body() != null) {
                        // Parse results
                        binding.errorLayout.setVisibility(View.GONE);
                        binding.recycler.setVisibility(View.VISIBLE);
                        adapter.submitList(response.body().getResults());
                    } else {
                        binding.errorLayout.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                handler.post(() -> {
                    View pb = binding.getRoot().findViewById(R.id.progressBar);
                    if (pb != null) {
                        pb.setVisibility(View.GONE);
                    }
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
