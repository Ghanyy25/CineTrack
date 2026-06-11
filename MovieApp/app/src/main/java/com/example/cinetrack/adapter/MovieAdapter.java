package com.example.cinetrack.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cinetrack.R;
import com.example.cinetrack.api.ApiConfig;
import com.example.cinetrack.databinding.ItemMovieBinding;
import com.example.cinetrack.database.FavoriteDao;
import com.example.cinetrack.model.Movie;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(Movie movie);
    }

    private final OnItemClickListener onClick;
    private final List<Movie> items = new ArrayList<>();
    private final FavoriteDao favoriteDao;

    public MovieAdapter(OnItemClickListener onClick, FavoriteDao favoriteDao) {
        this.onClick = onClick;
        this.favoriteDao = favoriteDao;
    }

    // Keep old constructor for backward compatibility
    public MovieAdapter(OnItemClickListener onClick) {
        this.onClick = onClick;
        this.favoriteDao = null;
    }

    public void submitList(List<Movie> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    public class VH extends RecyclerView.ViewHolder {
        private final ItemMovieBinding binding;

        public VH(ItemMovieBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Movie movie) {
            binding.tvTitle.setText(movie.getTitle() != null ? movie.getTitle() : "Unknown");
            binding.tvRating.setText(String.format("%.1f", movie.getRating() != null ? movie.getRating() : 0f));

            Glide.with(binding.ivPoster.getContext())
                .load(ApiConfig.IMAGE_BASE_URL + movie.getPosterPath())
                .centerCrop()
                .into(binding.ivPoster);

            binding.getRoot().setOnClickListener(v -> onClick.onItemClick(movie));

            // Setup favorite button
            if (favoriteDao != null) {
                updateFavoriteButton(movie);
                binding.fabFavorite.setOnClickListener(v -> {
                    Executors.newSingleThreadExecutor().execute(() -> {
                        if (favoriteDao.isFavorite(movie.getId())) {
                            favoriteDao.deleteFavorite(movie.getId());
                        } else {
                            favoriteDao.insertFavorite(movie);
                        }
                        binding.fabFavorite.post(() -> updateFavoriteButton(movie));
                    });
                });
            }
        }

        private void updateFavoriteButton(Movie movie) {
            if (favoriteDao != null) {
                boolean isFavorite = favoriteDao.isFavorite(movie.getId());
                binding.fabFavorite.setImageResource(
                    isFavorite ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_outline
                );
            }
        }
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemMovieBinding b = ItemMovieBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new VH(b);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
