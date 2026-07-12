package com.azim.securelogin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.azim.securelogin.databinding.ActivityRegisterBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.UserProfileChangeRequest;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();

        progressDialog = new ProgressDialog(this);
        progressDialog.setCancelable(false);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Creating your account...");

        binding.btnRegister.setOnClickListener(v -> validateData());

        binding.txtLogin.setOnClickListener(v -> {
            finish();
        });

    }

    private void validateData() {

        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        binding.nameLayout.setError(null);
        binding.emailLayout.setError(null);
        binding.passwordLayout.setError(null);
        binding.confirmPasswordLayout.setError(null);

        if (TextUtils.isEmpty(name)) {
            binding.nameLayout.setError("Enter your full name");
            binding.etName.requestFocus();
            return;
        }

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

        if (TextUtils.isEmpty(password)) {
            binding.passwordLayout.setError("Enter password");
            binding.etPassword.requestFocus();
            return;
        }

        if (password.length() < 8) {
            binding.passwordLayout.setError("Password must be at least 8 characters");
            binding.etPassword.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(confirmPassword)) {
            binding.confirmPasswordLayout.setError("Confirm your password");
            binding.etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {
            binding.confirmPasswordLayout.setError("Passwords do not match");
            binding.etConfirmPassword.requestFocus();
            return;
        }

        if (!binding.cbTerms.isChecked()) {
            Toast.makeText(this,
                    "Please accept Terms & Conditions",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        progressDialog.show();

        createAccount(name, email, password);
    }
    private void createAccount(String name,
                               String email,
                               String password) {

        mAuth.createUserWithEmailAndPassword(email, password)

                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {

                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        if (task.isSuccessful()) {

                            FirebaseUser user = mAuth.getCurrentUser();

                            if (user != null) {

                                UserProfileChangeRequest profile =
                                        new UserProfileChangeRequest.Builder()
                                                .setDisplayName(name)
                                                .build();

                                user.updateProfile(profile)

                                        .addOnCompleteListener(profileTask -> {

                                            sendVerificationEmail(user);

                                        });

                            } else {

                                progressDialog.dismiss();

                                Toast.makeText(RegisterActivity.this,
                                        "User not found.",
                                        Toast.LENGTH_SHORT).show();

                            }

                        } else {

                            progressDialog.dismiss();

                            String error = task.getException() != null
                                    ? task.getException().getMessage()
                                    : "Registration failed.";

                            Toast.makeText(RegisterActivity.this,
                                    error,
                                    Toast.LENGTH_LONG).show();

                        }

                    }

                });

    }

    private void sendVerificationEmail(FirebaseUser user) {

        user.sendEmailVerification()

                .addOnCompleteListener(task -> {

                    progressDialog.dismiss();

                    if (task.isSuccessful()) {

                        Toast.makeText(RegisterActivity.this,
                                "Verification email has been sent.",
                                Toast.LENGTH_LONG).show();

                        mAuth.signOut();

                        Intent intent = new Intent(
                                RegisterActivity.this,
                                VerifyEmailActivity.class
                        );

                        intent.putExtra("email", user.getEmail());

                        startActivity(intent);

                        finish();

                    } else {

                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Failed to send verification email.";

                        Toast.makeText(RegisterActivity.this,
                                error,
                                Toast.LENGTH_LONG).show();

                    }

                });

    }
    @Override
    protected void onStart() {
        super.onStart();

        if (mAuth.getCurrentUser() != null) {

            if (mAuth.getCurrentUser().isEmailVerified()) {

                Intent intent = new Intent(
                        RegisterActivity.this,
                        HomeActivity.class
                );

                startActivity(intent);
                finish();
            }

        }

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

}