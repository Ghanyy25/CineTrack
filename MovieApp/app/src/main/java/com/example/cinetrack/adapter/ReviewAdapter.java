package com.example.cinetrack.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.example.cinetrack.R;
import com.example.cinetrack.model.Review;

import java.util.ArrayList;
import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private List<Review> reviews = new ArrayList<>();

    public void submitList(List<Review> list) {
        this.reviews = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        holder.bind(reviews.get(position));
    }

    @Override
    public int getItemCount() {
        return reviews.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivAvatar;
        private final TextView tvAuthor;
        private final TextView tvDate;
        private final TextView tvRating;
        private final TextView tvContent;
        private final View ratingLayout;

        ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            ivAvatar    = itemView.findViewById(R.id.ivAvatar);
            tvAuthor    = itemView.findViewById(R.id.tvAuthor);
            tvDate      = itemView.findViewById(R.id.tvDate);
            tvRating    = itemView.findViewById(R.id.tvRating);
            tvContent   = itemView.findViewById(R.id.tvContent);
            ratingLayout = itemView.findViewById(R.id.ratingLayout);
        }

        void bind(Review review) {
            // Nama: pakai name jika ada, fallback ke username
            String displayName = "";
            if (review.getAuthorDetails() != null &&
                    review.getAuthorDetails().getName() != null &&
                    !review.getAuthorDetails().getName().isEmpty()) {
                displayName = review.getAuthorDetails().getName();
            } else if (review.getAuthor() != null) {
                displayName = review.getAuthor();
            }
            tvAuthor.setText(displayName);

            // Tanggal — format dari "2023-05-14T..." jadi "14 May 2023"
            String rawDate = review.getCreatedAt();
            if (rawDate != null && rawDate.length() >= 10) {
                tvDate.setText(formatDate(rawDate.substring(0, 10)));
            } else {
                tvDate.setText("");
            }

            // Rating user
            if (review.getAuthorDetails() != null && review.getAuthorDetails().getRating() != null) {
                ratingLayout.setVisibility(View.VISIBLE);
                tvRating.setText(String.format("%.1f", review.getAuthorDetails().getRating()));
            } else {
                ratingLayout.setVisibility(View.GONE);
            }

            // Avatar
            String avatarPath = review.getAuthorDetails() != null
                    ? review.getAuthorDetails().getAvatarPath() : null;
            if (avatarPath != null && !avatarPath.isEmpty()) {
                // TMDB avatar kadang diawali dengan "/https://"
                String avatarUrl = avatarPath.startsWith("/https://")
                        ? avatarPath.substring(1)
                        : "https://image.tmdb.org/t/p/w92" + avatarPath;

                Glide.with(itemView.getContext())
                        .load(avatarUrl)
                        .transform(new CircleCrop())
                        .placeholder(R.drawable.ic_empty_heart)
                        .error(R.drawable.ic_empty_heart)
                        .into(ivAvatar);
            } else {
                ivAvatar.setImageResource(R.drawable.ic_empty_heart);
            }

            // Isi review — tampilkan penuh tanpa batas baris
            String content = review.getContent() != null ? review.getContent().trim() : "";
            tvContent.setMaxLines(Integer.MAX_VALUE);
            tvContent.setEllipsize(null);
            tvContent.setText(content);
        }

        private String formatDate(String isoDate) {
            // Input: "2023-05-14" → Output: "14 May 2023"
            try {
                String[] parts = isoDate.split("-");
                String[] months = {"", "Jan", "Feb", "Mar", "Apr", "May", "Jun",
                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
                int month = Integer.parseInt(parts[1]);
                return parts[2] + " " + months[month] + " " + parts[0];
            } catch (Exception e) {
                return isoDate;
            }
        }
    }
}
