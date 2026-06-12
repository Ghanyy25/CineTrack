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
import com.example.cinetrack.model.Cast;

import java.util.ArrayList;
import java.util.List;

public class CastAdapter extends RecyclerView.Adapter<CastAdapter.CastViewHolder> {

    private List<Cast> castList = new ArrayList<>();

    public void submitList(List<Cast> list) {
        this.castList = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cast, parent, false);
        return new CastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CastViewHolder holder, int position) {
        holder.bind(castList.get(position));
    }

    @Override
    public int getItemCount() {
        return castList.size();
    }

    static class CastViewHolder extends RecyclerView.ViewHolder {

        private final ImageView ivCastPhoto;
        private final TextView tvCastName;
        private final TextView tvCastCharacter;

        CastViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCastPhoto     = itemView.findViewById(R.id.ivCastPhoto);
            tvCastName      = itemView.findViewById(R.id.tvCastName);
            tvCastCharacter = itemView.findViewById(R.id.tvCastCharacter);
        }

        void bind(Cast cast) {
            tvCastName.setText(cast.getName() != null ? cast.getName() : "");
            tvCastCharacter.setText(cast.getCharacter() != null ? cast.getCharacter() : "");

            if (cast.getProfilePath() != null && !cast.getProfilePath().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load("https://image.tmdb.org/t/p/w185" + cast.getProfilePath())
                        .transform(new CircleCrop())
                        .placeholder(R.drawable.ic_empty_heart)
                        .error(R.drawable.ic_empty_heart)
                        .into(ivCastPhoto);
            } else {
                ivCastPhoto.setImageResource(R.drawable.ic_empty_heart);
            }
        }
    }
}
