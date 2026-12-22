package com.intelliroom.app.model;

import com.google.firebase.firestore.DocumentSnapshot;

/** One document of the Firestore "users" collection. */
public class UserProfile {
    public String uid, firstName, lastName, email, accountStatus;

    public static UserProfile from(DocumentSnapshot d) {
        if (d == null || !d.exists()) return null;
        UserProfile p = new UserProfile();
        p.uid = d.getString("uid");
        p.firstName = d.getString("firstName");
        p.lastName = d.getString("lastName");
        p.email = d.getString("email");
        p.accountStatus = d.getString("accountStatus");
        return p;
    }

    public String fullName() {
        return ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).trim();
    }
}
