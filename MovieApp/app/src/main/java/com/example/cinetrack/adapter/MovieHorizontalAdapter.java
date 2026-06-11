package com.example.cinetrack.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.cinetrack.R;
import com.example.cinetrack.api.ApiConfig;
import com.example.cinetrack.model.Movie;
import java.util.ArrayList;
import java.util.List;

public class MovieHorizontalAdapter extends RecyclerView.Adapter<MovieHorizontalAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(Movie movie);
    }

    private final List<Movie> items = new ArrayList<>();
    private final OnItemClickListener onClick;

    public MovieHorizontalAdapter(OnItemClickListener onClick) {
        this.onClick = onClick;
    }

    public void submitList(List<Movie> list) {
        items.clear();
        if (list != null) {
            items.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_movie_horizontal, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class VH extends RecyclerView.ViewHolder {
        ImageView ivPoster;
        TextView tvTitle, tvRating;

        VH(View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.ivPoster);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvRating = itemView.findViewById(R.id.tvRating);
        }

        void bind(Movie movie) {
            tvTitle.setText(movie.getTitle() != null ? movie.getTitle() : "Unknown");
            tvRating.setText(String.format("%.1f", movie.getRating() != null ? movie.getRating() : 0f));

            String posterPath = movie.getPosterPath();
            if (posterPath != null) {
                Glide.with(itemView.getContext())
                    .load(ApiConfig.IMAGE_BASE_URL + posterPath)
                    .centerCrop()
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .into(ivPoster);
            }

            itemView.setOnClickListener(v -> onClick.onItemClick(movie));
        }
    }
}

