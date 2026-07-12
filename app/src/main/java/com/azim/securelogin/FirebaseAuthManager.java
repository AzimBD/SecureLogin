package com.azim.securelogin;

import com.google.firebase.auth.FirebaseAuth;

public class FirebaseAuthManager {

    private static FirebaseAuth auth;

    public static FirebaseAuth getAuth() {

        if (auth == null) {
            auth = FirebaseAuth.getInstance();
        }

        return auth;
    }

}