package com.azim.securelogin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.azim.securelogin.databinding.ActivityLoginBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import android.content.SharedPreferences;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SharedPreferences preferences;
    private FirebaseAuth mAuth;
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        mAuth = FirebaseAuth.getInstance();
        preferences = getSharedPreferences("SecureLogin", MODE_PRIVATE);

        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Please Wait");
        progressDialog.setMessage("Signing in...");
        progressDialog.setCancelable(false);

        binding.btnLogin.setOnClickListener(v -> validateLogin());

        binding.txtRegister.setOnClickListener(v -> {

            startActivity(new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            ));

        });

        binding.txtForgot.setOnClickListener(v -> {

            startActivity(new Intent(
                    LoginActivity.this,
                    ForgotPasswordActivity.class
            ));

        });

    }

    private void validateLogin() {

        String email =
                binding.etEmail.getText().toString().trim();

        String password =
                binding.etPassword.getText().toString().trim();

        binding.emailLayout.setError(null);
        binding.passwordLayout.setError(null);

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

        progressDialog.show();

        loginUser(email, password);

    }
    private void loginUser(String email, String password) {

        mAuth.signInWithEmailAndPassword(email, password)

                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {

                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        progressDialog.dismiss();

                        if (task.isSuccessful()) {

                            FirebaseUser user = mAuth.getCurrentUser();

                            if (user == null) {

                                Toast.makeText(LoginActivity.this,
                                        "User not found.",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            if (user.isEmailVerified()) {

                                Intent intent = new Intent(
                                        LoginActivity.this,
                                        HomeActivity.class
                                );

                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

                                if (binding.cbRemember.isChecked()) {

                                    preferences.edit()
                                            .putBoolean("remember", true)
                                            .apply();

                                } else {

                                    preferences.edit()
                                            .clear()
                                            .apply();

                                }

                                startActivity(intent);
                                finish();

                            } else {

                                mAuth.signOut();

                                Intent intent = new Intent(
                                        LoginActivity.this,
                                        VerifyEmailActivity.class
                                );

                                intent.putExtra("email", user.getEmail());

                                startActivity(intent);

                                finish();

                            }

                        } else {

                            String error;

                            if (task.getException() != null) {
                                error = task.getException().getMessage();
                            } else {
                                error = "Login failed.";
                            }

                            Toast.makeText(LoginActivity.this,
                                    error,
                                    Toast.LENGTH_LONG).show();

                        }

                    }

                });

    }

    @Override
    protected void onStart() {
        super.onStart();

        FirebaseUser user = mAuth.getCurrentUser();

        if (user != null) {

            if (user.isEmailVerified()) {

                Intent intent = new Intent(
                        LoginActivity.this,
                        HomeActivity.class
                );

                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);

                startActivity(intent);
                finish();

            } else {

                mAuth.signOut();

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