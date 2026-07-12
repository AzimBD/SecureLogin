package com.azim.securelogin;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.azim.securelogin.databinding.ActivityVerifyEmailBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class VerifyEmailActivity extends AppCompatActivity {

    private ActivityVerifyEmailBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseUser user;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityVerifyEmailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        email = getIntent().getStringExtra("email");

        if (email != null) {
            binding.txtEmail.setText(email);
        }

        user = mAuth.getCurrentUser();

        binding.btnOpenGmail.setOnClickListener(v -> openGmail());

        binding.btnVerified.setOnClickListener(v -> checkVerification());

        binding.btnResend.setOnClickListener(v -> resendEmail());

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {

                Intent intent = new Intent(
                        VerifyEmailActivity.this,
                        LoginActivity.class
                );

                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

                startActivity(intent);
                finish();
            }
        });

    }
    private void openGmail() {

        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_APP_EMAIL);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            startActivity(intent);
        } catch (Exception e) {

            Intent browser = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://mail.google.com")
            );

            startActivity(browser);
        }

    }

    private void checkVerification() {

        if (user == null) {
            Toast.makeText(this,
                    "User not found.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        user.reload().addOnCompleteListener(task -> {

            FirebaseUser currentUser = FirebaseAuth
                    .getInstance()
                    .getCurrentUser();

            if (currentUser != null &&
                    currentUser.isEmailVerified()) {

                Toast.makeText(this,
                        "Email verified successfully.",
                        Toast.LENGTH_SHORT).show();

                Intent intent = new Intent(
                        VerifyEmailActivity.this,
                        HomeActivity.class
                );

                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

                startActivity(intent);
                finish();

            } else {

                Toast.makeText(this,
                        "Your email is not verified yet.",
                        Toast.LENGTH_LONG).show();

            }

        });

    }

    private void resendEmail() {

        if (user == null) {
            return;
        }

        user.sendEmailVerification()

                .addOnSuccessListener(unused ->

                        Toast.makeText(this,
                                "Verification email sent again.",
                                Toast.LENGTH_LONG).show())

                .addOnFailureListener(e ->

                        Toast.makeText(this,
                                e.getMessage(),
                                Toast.LENGTH_LONG).show());

    }
    @Override
    protected void onResume() {
        super.onResume();

        if (user == null) {
            user = FirebaseAuth.getInstance().getCurrentUser();
        }

        if (user != null) {

            user.reload().addOnCompleteListener(task -> {

                FirebaseUser currentUser =
                        FirebaseAuth.getInstance().getCurrentUser();

                if (currentUser != null &&
                        currentUser.isEmailVerified()) {

                    Intent intent = new Intent(
                            VerifyEmailActivity.this,
                            HomeActivity.class
                    );

                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK);

                    startActivity(intent);
                    finish();

                }

            });

        }

    }



}