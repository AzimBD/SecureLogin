package com.azim.securelogin;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.azim.securelogin.databinding.ActivityForgotPasswordBinding;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private ActivityForgotPasswordBinding binding;
    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Sending password reset link...");
        progressDialog.setCancelable(false);

        binding.btnReset.setOnClickListener(v -> validateEmail());

        binding.txtBack.setOnClickListener(v -> finish());
    }

    private void validateEmail() {

        String email = binding.etEmail.getText().toString().trim();

        binding.emailLayout.setError(null);

        if (TextUtils.isEmpty(email)) {
            binding.emailLayout.setError("Enter your email");
            binding.etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.setError("Invalid email address");
            binding.etEmail.requestFocus();
            return;
        }

        progressDialog.show();

        sendResetLink(email);
    }

    private void sendResetLink(String email) {

        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(task -> {

                    progressDialog.dismiss();

                    if (task.isSuccessful()) {

                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                "Password reset link has been sent to your email.",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();

                    } else {

                        String error;

                        if (task.getException() != null) {
                            error = task.getException().getMessage();
                        } else {
                            error = "Something went wrong. Please try again.";
                        }

                        Toast.makeText(
                                ForgotPasswordActivity.this,
                                error,
                                Toast.LENGTH_LONG
                        ).show();

                    }

                });

    }

    @Override
    protected void onDestroy() {

        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }

        super.onDestroy();
    }
}