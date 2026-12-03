package com.example.plantpulse;

import android.content.Context;
import android.graphics.Color;
import android.net.Uri;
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

public class PlantAdapter extends
        RecyclerView.Adapter<PlantAdapter.PlantViewHolder> {

    private final Context context;
    private final List<Plant> plants = new ArrayList<>();
    private final Runnable favoriteChanged;

    private final FirebasePlantRepository repository =
            new FirebasePlantRepository();

    private final OnPlantDeleteListener deleteListener;

    public interface OnPlantDeleteListener {
        void onDeleted(Plant plant);
    }

    public PlantAdapter(Context context,
                        List<Plant> plants,
                        Runnable favoriteChanged,
                        OnPlantDeleteListener deleteListener) {

        this.context = context;
        this.plants.addAll(plants);
        this.favoriteChanged = favoriteChanged;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public PlantViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(context).inflate(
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

        // Load plant image
        String imageUri = plant.getImageUri();

        if (imageUri != null && !imageUri.isEmpty()) {

            holder.image.setImageResource(plant.getImage());

            try {
                holder.image.setImageURI(Uri.parse(imageUri));

                if (holder.image.getDrawable() == null) {
                    holder.image.setImageResource(plant.getImage());
                }

            } catch (Exception e) {
                holder.image.setImageResource(plant.getImage());
            }

        } else {
            holder.image.setImageResource(plant.getImage());
        }

        // Favorite icon
        updateFavoriteIcon(holder.favorite, plant);

        holder.favorite.setOnClickListener(v -> {

            plant.setFavorite(!plant.isFavorite());

            updateFavoriteIcon(holder.favorite, plant);

            notifyDataChanged();
        });

        // Plant card click - Show selection popup
        holder.itemView.setOnClickListener(v -> {

            showPlantPopup(plant);
        });
    }

    // Plant selection popup
    private void showPlantPopup(Plant plant) {

        String care = plant.isLowCare()
                ? "Easy Care"
                : "Regular Care";

        new AlertDialog.Builder(context)
                .setTitle(plant.getName())
                .setMessage(
                        "Category: " + plant.getCategory()
                                + "\n\nSpecies: " + plant.getSpecies()
                                + "\n\nLocation: " + plant.getLocation()
                                + "\n\nCare Level: " + care
                )
                .setNegativeButton("Delete Plant", (dialog, which) -> {

                    confirmDeletePlant(plant);

                })
                .setPositiveButton("Close", null)
                .show();
    }

    // Delete confirmation popup
    private void confirmDeletePlant(Plant plant) {

        new AlertDialog.Builder(context)
                .setTitle("Delete Plant?")
                .setMessage(
                        "Are you sure you want to delete "
                                + plant.getName() + "?"
                )
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {

                    deletePlant(plant);

                })
                .show();
    }

    // Remove plant from RecyclerView
    private void deletePlant(Plant plant) {

        if (plant.getId() == null ||
                plant.getId().isEmpty()) {

            new AlertDialog.Builder(context)
                    .setTitle("Delete Failed")
                    .setMessage(
                            "This plant does not have a Firebase document ID."
                    )
                    .setPositiveButton("OK", null)
                    .show();

            return;
        }

        repository.deletePlant(
                plant.getId(),

                id -> {

                    int position = plants.indexOf(plant);

                    if (position != -1) {

                        plants.remove(position);

                        notifyItemRemoved(position);

                        notifyItemRangeChanged(
                                position,
                                plants.size() - position
                        );
                    }

                    if (deleteListener != null) {
                        deleteListener.onDeleted(plant);
                    }
                },

                error -> {

                    new AlertDialog.Builder(context)
                            .setTitle("Delete Failed")
                            .setMessage(error.getMessage())
                            .setPositiveButton("OK", null)
                            .show();
                }
        );
    }

    private void notifyDataChanged() {

        if (favoriteChanged != null) {
            favoriteChanged.run();
        }
    }

    // Update favorite icon
    private void updateFavoriteIcon(
            ImageView icon,
            Plant plant) {

        if (plant.isFavorite()) {

            icon.setImageResource(R.drawable.ic_heart_filled);

            icon.setColorFilter(
                    Color.parseColor("#279900")
            );

            icon.setContentDescription("Remove from favorites");

        } else {

            icon.setImageResource(R.drawable.ic_heart_outline);

            icon.setColorFilter(
                    Color.parseColor("#17251C")
            );

            icon.setContentDescription("Add to favorites");
        }
    }

    // Update plant list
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

        public PlantViewHolder(@NonNull View itemView) {

            super(itemView);

            image = itemView.findViewById(R.id.plantImage);
            favorite = itemView.findViewById(R.id.plantFavorite);
            name = itemView.findViewById(R.id.plantName);
            category = itemView.findViewById(R.id.plantCategory);
        }
    }
}
