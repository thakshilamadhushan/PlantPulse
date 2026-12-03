package com.example.plantpulse;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.auth.FirebaseAuth;

public class FirebaseManager {

    public static FirebaseFirestore db =
            FirebaseFirestore.getInstance();

    public static FirebaseAuth auth =
            FirebaseAuth.getInstance();
}
