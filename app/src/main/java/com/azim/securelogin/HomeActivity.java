package com.azim.securelogin;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.azim.securelogin.databinding.ActivityHomeBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class HomeActivity extends AppCompatActivity {

    private ActivityHomeBinding binding;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {

            startActivity(new Intent(
                    HomeActivity.this,
                    LoginActivity.class
            ));

            finish();
            return;
        }

        String name = user.getDisplayName();

        if (name == null || name.isEmpty()) {
            name = "User";
        }

        binding.txtWelcome.setText("Welcome, " + name);

        binding.btnLogout.setOnClickListener(v -> {

            getSharedPreferences("SecureLogin", MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            mAuth.signOut();

            Intent intent = new Intent(
                    HomeActivity.this,
                    LoginActivity.class
            );

            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();

        });

    }
}