package com.intelliroom.app.data;

import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.MetadataChanges;

import java.util.HashMap;
import java.util.Map;

/** Everything about the Firestore "users" collection (document ID = Firebase UID). */
public class UserRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Save the profile. NO password is stored here (FR-11). */
    public void createProfile(String uid, String firstName, String lastName, String email) {
        Map<String, Object> data = new HashMap<>();
        data.put("uid", uid);
        data.put("firstName", firstName);
        data.put("lastName", lastName);
        data.put("email", email);
        data.put("createdAt", FieldValue.serverTimestamp());
        data.put("updatedAt", FieldValue.serverTimestamp());
        data.put("accountStatus", "active");
        // Works offline too: Firestore queues the write and sends it when internet returns.
        db.collection("users").document(uid).set(data)
                .addOnFailureListener(e -> Log.e("UserRepository", "Profile save failed", e));
    }

    /** Live profile updates. Served from the local cache when offline. */
    public ListenerRegistration listenProfile(String uid, EventListener<DocumentSnapshot> listener) {
        return db.collection("users").document(uid).addSnapshotListener(MetadataChanges.INCLUDE, listener);
    }

    /** Only these fields may be changed by the user (see firestore.rules). */
    public Task<Void> updateName(String uid, String firstName, String lastName) {
        Map<String, Object> data = new HashMap<>();
        data.put("firstName", firstName);
        data.put("lastName", lastName);
        data.put("updatedAt", FieldValue.serverTimestamp());
        return db.collection("users").document(uid).update(data);
    }
}
