package com.example.cinetrack.fragment;

import android.app.AlertDialog;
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
import com.example.cinetrack.adapter.FavoriteAdapter;
import com.example.cinetrack.database.FavoriteDao;
import com.example.cinetrack.databinding.FragmentFavoriteBinding;
import com.example.cinetrack.model.Movie;

import java.util.List;
import java.util.concurrent.Executors;

public class FavoriteFragment extends Fragment {

    private FragmentFavoriteBinding binding;
    private final Handler executor = null;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private FavoriteAdapter adapter;
    private FavoriteDao dao;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentFavoriteBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dao = new FavoriteDao(requireContext());

        adapter = new FavoriteAdapter(
                movie -> {
                    Bundle args = new Bundle();
                    args.putInt("movieId", movie.getId());
                    NavController navController = NavHostFragment.findNavController(this);
                    navController.navigate(R.id.action_fav_to_detail, args);
                },
                this::showDeleteConfirmDialog
        );

        binding.recycler.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        binding.recycler.setAdapter(adapter);

        loadFavorites();
    }

    private void loadFavorites() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Movie> favorites = dao.getAllFavorites();
            handler.post(() -> {
                if (favorites.isEmpty()) {
                    binding.emptyLayout.setVisibility(View.VISIBLE);
                    binding.recycler.setVisibility(View.GONE);
                } else {
                    adapter.submitList(favorites);
                    binding.emptyLayout.setVisibility(View.GONE);
                    binding.recycler.setVisibility(View.VISIBLE);
                }
            });
        });
    }

    private void showDeleteConfirmDialog(Movie movie) {
        if (movie == null) return;

        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Favorite")
                .setMessage("Remove '" + movie.getTitle() + "' from favorites?")
                .setPositiveButton("Delete", (dialog, which) ->
                        Executors.newSingleThreadExecutor().execute(() -> {
                            dao.deleteFavorite(movie.getId());
                            handler.post(this::loadFavorites);
                        })
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
