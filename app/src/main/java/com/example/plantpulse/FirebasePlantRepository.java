package com.example.plantpulse;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebasePlantRepository {

    private final FirebaseFirestore db;
    private final String COLLECTION = "plants";

    public FirebasePlantRepository() {
        db = FirebaseFirestore.getInstance();
    }

    // ADD PLANT
    public void addPlant(
            Plant plant,
            OnSuccess success,
            OnError error) {

        Map<String, Object> data = new HashMap<>();

        data.put("plantName", plant.getName());
        data.put("plantSpecies", plant.getSpecies());
        data.put("plantType", plant.getCategory());
        data.put("location", plant.getLocation());

        data.put("device",
                plant.getDeviceId() == null
                        ? ""
                        : plant.getDeviceId());

        data.put("imageUrl",
                plant.getImageUri() == null
                        ? ""
                        : plant.getImageUri());

        data.put("userId", plant.getUserId());
        data.put("createdAt", Timestamp.now());

        // Preserve existing app features
        data.put("lowCare", plant.isLowCare());
        data.put("favorite", plant.isFavorite());

        db.collection(COLLECTION)
                .add(data)
                .addOnSuccessListener(document -> {

                    plant.setId(document.getId());

                    if (success != null) {
                        success.onSuccess(document.getId());
                    }
                })
                .addOnFailureListener(e -> {

                    if (error != null) {
                        error.onError(e);
                    }
                });
    }

    // SHOW PLANTS BELONGING TO CURRENT USER
    public void getPlants(
            String userId,
            OnPlantsLoaded success,
            OnError error) {

        db.collection(COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<Plant> result = new ArrayList<>();

                    for (DocumentSnapshot document :
                            snapshot.getDocuments()) {

                        Plant plant = new Plant();

                        plant.setId(document.getId());

                        plant.setName(
                                document.getString("plantName")
                        );

                        plant.setSpecies(
                                document.getString("plantSpecies")
                        );

                        plant.setCategory(
                                document.getString("plantType")
                        );

                        plant.setLocation(
                                document.getString("location")
                        );

                        plant.setDeviceId(
                                document.getString("device")
                        );

                        plant.setImageUri(
                                document.getString("imageUrl")
                        );

                        plant.setUserId(
                                document.getString("userId")
                        );

                        // Read latest sensor values from the plant document
                        Number water = (Number) document.get("waterLevel");
                        Number moisture = (Number) document.get("soilMoisture");

                        plant.setWaterLevel(
                                water != null ? water.doubleValue() : -1
                        );

                        plant.setSoilMoisture(
                                moisture != null ? moisture.doubleValue() : -1
                        );

                        Timestamp createdAt =
                                document.getTimestamp("createdAt");

                        plant.setCreatedAt(createdAt);

                        Boolean lowCare =
                                document.getBoolean("lowCare");

                        Boolean favorite =
                                document.getBoolean("favorite");

                        plant.setLowCare(
                                lowCare != null && lowCare
                        );

                        plant.setFavorite(
                                favorite != null && favorite
                        );

                        // Default local drawable
                        plant.setImage(R.drawable.money_plant);

                        result.add(plant);
                    }

                    // Newest plants first
                    Collections.sort(result, (a, b) -> {
                        Timestamp dateA = a.getCreatedAt();
                        Timestamp dateB = b.getCreatedAt();

                        if (dateA == null) return 1;
                        if (dateB == null) return -1;

                        return dateB.compareTo(dateA);
                    });

                    success.onLoaded(result);
                })
                .addOnFailureListener(e -> {

                    if (error != null) {
                        error.onError(e);
                    }
                });
    }

    public void updateSensorReadings(
            String plantId,
            double waterLevel,
            double soilMoisture,
            OnSuccess success,
            OnError error) {

        Map<String, Object> readings = new HashMap<>();

        readings.put("waterLevel", waterLevel);
        readings.put("soilMoisture", soilMoisture);
        readings.put("lastReadingAt", Timestamp.now());

        db.collection(COLLECTION)
                .document(plantId)
                .update(readings)
                .addOnSuccessListener(unused -> {
                    if (success != null) {
                        success.onSuccess(plantId);
                    }
                })
                .addOnFailureListener(e -> {
                    if (error != null) {
                        error.onError(e);
                    }
                });
    }

    // DELETE PLANT
    public void deletePlant(
            String plantId,
            OnSuccess success,
            OnError error) {

        db.collection(COLLECTION)
                .document(plantId)
                .delete()
                .addOnSuccessListener(unused -> {

                    if (success != null) {
                        success.onSuccess(plantId);
                    }
                })
                .addOnFailureListener(e -> {

                    if (error != null) {
                        error.onError(e);
                    }
                });
    }

    // CALLBACKS
    public interface OnSuccess {
        void onSuccess(String id);
    }

    public interface OnPlantsLoaded {
        void onLoaded(List<Plant> plants);
    }

    public interface OnError {
        void onError(Exception e);
    }
}
