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

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.VH> {

    public interface OnBannerClickListener {
        void onBannerClick(Movie movie);
    }

    private final List<Movie> items = new ArrayList<>();
    private final OnBannerClickListener onClick;

    public BannerAdapter(OnBannerClickListener onClick) {
        this.onClick = onClick;
    }

    public void submitList(List<Movie> list) {
        items.clear();
        if (list != null) {
            items.addAll(list.subList(0, Math.min(5, list.size())));
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_banner, parent, false);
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
        ImageView ivBackdrop;
        TextView tvTitle, tvRating;
        com.google.android.material.button.MaterialButton btnDetail;

        VH(View itemView) {
            super(itemView);
            ivBackdrop = itemView.findViewById(R.id.ivBackdrop);
            tvTitle = itemView.findViewById(R.id.tvBannerTitle);
            tvRating = itemView.findViewById(R.id.tvBannerRating);
            btnDetail = itemView.findViewById(R.id.btnBannerDetail);
        }

        void bind(Movie movie) {
            tvTitle.setText(movie.getTitle() != null ? movie.getTitle() : "Unknown");
            tvRating.setText("★ " + String.format("%.1f", movie.getRating() != null ? movie.getRating() : 0f));

            String backdropPath = movie.getBackdropPath();
            if (backdropPath != null) {
                Glide.with(itemView.getContext())
                    .load("https://image.tmdb.org/t/p/w780" + backdropPath)
                    .centerCrop()
                    .into(ivBackdrop);
            }

            btnDetail.setOnClickListener(v -> onClick.onBannerClick(movie));
        }
    }
}

