package com.example.plantpulse;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import android.net.Uri;

public class PlantAdapter extends
        RecyclerView.Adapter<PlantAdapter.PlantViewHolder> {

    private final Context context;
    private final List<Plant> plants = new ArrayList<>();
    private final Runnable favoriteChanged;

    public PlantAdapter(Context context,
                        List<Plant> plants,
                        Runnable favoriteChanged) {

        this.context = context;
        this.plants.addAll(plants);
        this.favoriteChanged = favoriteChanged;
    }

    @NonNull
    @Override
    public PlantViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context)
                .inflate(
                        R.layout.item_plant,
                        parent,
                        false
                );

        return new PlantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PlantViewHolder holder,
            int position) {

        Plant plant = plants.get(position);

        holder.name.setText(plant.getName());

        holder.category.setText(plant.getCategory());

        String imageUri = plant.getImageUri();

        if (imageUri != null && !imageUri.isEmpty()) {

            holder.image.setImageResource(
                    plant.getImage()
            );

            try {

                holder.image.setImageURI(
                        Uri.parse(imageUri)
                );

                if (holder.image.getDrawable() == null) {
                    holder.image.setImageResource(
                            plant.getImage()
                    );
                }

            } catch (Exception e) {

                holder.image.setImageResource(
                        plant.getImage()
                );
            }

        } else {

            holder.image.setImageResource(
                    plant.getImage()
            );
        }

        updateFavoriteIcon(holder.favorite, plant);

        // Favorite button

        holder.favorite.setOnClickListener(v -> {

            plant.setFavorite(!plant.isFavorite());

            updateFavoriteIcon(holder.favorite, plant);

            if (favoriteChanged != null) {
                favoriteChanged.run();
            }
        });

        // Plant card click

        holder.itemView.setOnClickListener(v -> {

            String care = plant.isLowCare()
                    ? "Easy Care"
                    : "Regular Care";

            new AlertDialog.Builder(context)
                    .setTitle(plant.getName())
                    .setMessage(
                            "Category: " +
                                    plant.getCategory() +
                                    "\n\nCare Level: " + care
                    )
                    .setPositiveButton("Close", null)
                    .show();
        });
    }

    private void updateFavoriteIcon(
            ImageView icon,
            Plant plant) {

        if (plant.isFavorite()) {

            icon.setImageResource(
                    R.drawable.ic_heart_filled
            );

            icon.setColorFilter(
                    Color.parseColor("#279900")
            );

            icon.setContentDescription(
                    "Remove from favorites"
            );

        } else {

            icon.setImageResource(
                    R.drawable.ic_heart_outline
            );

            icon.setColorFilter(
                    Color.parseColor("#17251C")
            );

            icon.setContentDescription(
                    "Add to favorites"
            );
        }
    }

    public void updateList(List<Plant> newList) {

        plants.clear();

        plants.addAll(newList);

        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return plants.size();
    }

    public static class PlantViewHolder
            extends RecyclerView.ViewHolder {

        ImageView image;
        ImageView favorite;
        TextView name;
        TextView category;

        public PlantViewHolder(
                @NonNull View itemView) {

            super(itemView);

            image = itemView.findViewById(
                    R.id.plantImage
            );

            favorite = itemView.findViewById(
                    R.id.plantFavorite
            );

            name = itemView.findViewById(
                    R.id.plantName
            );

            category = itemView.findViewById(
                    R.id.plantCategory
            );
        }
    }
}
