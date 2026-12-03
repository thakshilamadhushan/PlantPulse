package com.example.plantpulse;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class DashboardPlantAdapter extends
        RecyclerView.Adapter<DashboardPlantAdapter.PlantViewHolder> {

    private final List<Plant> plantList;

    public DashboardPlantAdapter(List<Plant> plantList) {
        this.plantList = plantList;
    }

    @NonNull
    @Override
    public PlantViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_dashboard_plant, parent, false);

        return new PlantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PlantViewHolder holder, int position) {

        Plant plant = plantList.get(position);

        // Plant name
        String name = plant.getSpecies();

        if (name == null || name.trim().isEmpty()) {
            name = plant.getName();
        }

        holder.plantName.setText(
                name == null ? "Unknown Plant" : name
        );

        // Plant location
        String location = plant.getLocation();

        holder.plantLocation.setText(
                location == null || location.isEmpty()
                        ? "No location"
                        : location
        );

        // Sensor values are not yet available in Plant model
        holder.plantWater.setText("Water: --");
        holder.plantMoisture.setText("Moisture: --");

        // Plant image
        String imageUrl = plant.getImageUri();

        if (imageUrl != null && !imageUrl.trim().isEmpty()) {

            Glide.with(holder.itemView.getContext())
                    .load(Uri.parse(imageUrl))
                    .placeholder(plant.getImage())
                    .error(plant.getImage())
                    .centerCrop()
                    .into(holder.plantImage);

        } else {

            holder.plantImage.setImageResource(
                    plant.getImage()
            );
        }

        // Low care indicator
        if (plant.isLowCare()) {
            holder.lowCareBadge.setVisibility(View.VISIBLE);
        } else {
            holder.lowCareBadge.setVisibility(View.GONE);
        }

        if (plant.getWaterLevel() >= 0) {
            holder.tvPlantWater.setText(
                    Math.round(plant.getWaterLevel()) + "%\nWater"
            );
        } else {
            holder.tvPlantWater.setText("--\nWater");
        }

        if (plant.getSoilMoisture() >= 0) {
            holder.tvPlantMoisture.setText(
                    Math.round(plant.getSoilMoisture()) + "%\nMoisture"
            );
        } else {
            holder.tvPlantMoisture.setText("--\nMoisture");
        }
    }

    @Override
    public int getItemCount() {
        return plantList.size();
    }

    static class PlantViewHolder extends RecyclerView.ViewHolder {

        ImageView plantImage;

        TextView plantName;
        TextView plantLocation;
        TextView plantWater;
        TextView plantMoisture;
        TextView lowCareBadge;
        TextView tvPlantWater;
        TextView tvPlantMoisture;

        PlantViewHolder(@NonNull View itemView) {
            super(itemView);

            plantImage = itemView.findViewById(
                    R.id.ivDashboardPlant);

            plantName = itemView.findViewById(
                    R.id.tvPlantName);

            plantLocation = itemView.findViewById(
                    R.id.tvPlantLocation);

            plantWater = itemView.findViewById(
                    R.id.tvPlantWater);

            plantMoisture = itemView.findViewById(
                    R.id.tvPlantMoisture);

            lowCareBadge = itemView.findViewById(
                    R.id.tvLowCareBadge);

            tvPlantWater = itemView.findViewById(
                    R.id.tvPlantWater);

            tvPlantMoisture = itemView.findViewById(
                    R.id.tvPlantMoisture);
        }
    }
}
