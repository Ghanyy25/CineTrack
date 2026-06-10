package com.example.cinetrack.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cinetrack.api.ApiConfig;
import com.example.cinetrack.databinding.ItemMovieBinding;
import com.example.cinetrack.model.Movie;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(Movie movie);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Movie movie);
    }

    private final OnItemClickListener onClick;
    private final OnItemLongClickListener onLongClick;
    private final List<Movie> items = new ArrayList<>();

    public FavoriteAdapter(OnItemClickListener onClick, OnItemLongClickListener onLongClick) {
        this.onClick = onClick;
        this.onLongClick = onLongClick;
    }

    public void submitList(List<Movie> list) {
        items.clear();
        items.addAll(list);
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
            binding.tvRating.setText(String.format(Locale.getDefault(), "%.1f", movie.getRating() != null ? movie.getRating() : 0f));

            Glide.with(binding.ivPoster.getContext())
                .load(ApiConfig.IMAGE_BASE_URL + movie.getPosterPath())
                .centerCrop()
                .into(binding.ivPoster);

            binding.getRoot().setOnClickListener(v -> onClick.onItemClick(movie));
            binding.getRoot().setOnLongClickListener(v -> {
                onLongClick.onItemLongClick(movie);
                return true;
            });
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
