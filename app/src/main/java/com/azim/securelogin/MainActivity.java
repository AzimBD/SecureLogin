package com.azim.securelogin;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {

    private static final int SPLASH_TIME = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        FirebaseAuth auth = FirebaseAuth.getInstance();
        SharedPreferences preferences =
                getSharedPreferences("SecureLogin", MODE_PRIVATE);

        boolean remember =
                preferences.getBoolean("remember", false);

        new Handler().postDelayed(() -> {

            if (!remember) {

                auth.signOut();

            }

            FirebaseUser user = auth.getCurrentUser();

            if (user == null) {

                startActivity(new Intent(
                        MainActivity.this,
                        LoginActivity.class
                ));

                finish();

            } else {

                user.reload().addOnCompleteListener(task -> {

                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

                    if (currentUser != null && currentUser.isEmailVerified()) {

                        startActivity(new Intent(
                                MainActivity.this,
                                HomeActivity.class
                        ));

                    } else {

                        startActivity(new Intent(
                                MainActivity.this,
                                VerifyEmailActivity.class
                        ));

                    }

                    finish();

                });

            }

        }, SPLASH_TIME);

    }
}