    package com.example.sahay.auth;

    import android.content.Intent;
    import android.os.Bundle;
    import android.util.Log;
    import android.widget.Toast;

    import androidx.activity.EdgeToEdge;
    import androidx.appcompat.app.AppCompatActivity;
    import androidx.core.graphics.Insets;
    import androidx.core.view.ViewCompat;
    import androidx.core.view.WindowInsetsCompat;

    import com.example.sahay.R;
    import com.example.sahay.admin.AdminDashboardActivity;
    import com.example.sahay.customer.CustomerDashboardActivity;
    import com.example.sahay.databinding.ActivityLoginBinding;
    import com.example.sahay.helper.HelperDashboardActivity;
    import com.example.sahay.utils.RegistrationValidation;
    import com.google.firebase.auth.FirebaseAuth;
    import com.google.firebase.firestore.FirebaseFirestore;

    public class LoginActivity extends AppCompatActivity {
        ActivityLoginBinding binding;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            EdgeToEdge.enable(this);

            binding = ActivityLoginBinding.inflate(getLayoutInflater());
            setContentView(binding.getRoot());
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            binding.loginButton.setOnClickListener(view -> {

                String email = binding.emailInput.getText().toString().trim();
                String password = binding.passwordInput.getText().toString().trim();

                if(!RegistrationValidation.isValidEmail(email)) {
                    binding.emailInput.setError("Invalid email");
                    return;
                }

                if(!RegistrationValidation.isValidPassword(password)) {
                    binding.passwordInput.setError("Invalid password");
                    return;
                }

                FirebaseAuth.getInstance()
                        .signInWithEmailAndPassword(email, password)
                        .addOnSuccessListener(authResult -> {

                            String uid = authResult.getUser().getUid();

                            FirebaseFirestore.getInstance()
                                    .collection("users")
                                    .document(uid)
                                    .get()
                                    .addOnSuccessListener(doc -> {

                                        if (!doc.exists()) {
                                            FirebaseAuth.getInstance().signOut();
                                            return;
                                        }

                                        String userType = doc.getString("userType");

                                        navigateToDashboard(userType);
                                    });

                        })
                        .addOnFailureListener(e -> {
                            binding.passwordInput.setError("Login failed");
                        });
            });

            binding.registerCustomer.setOnClickListener(view -> {
                startActivity(new Intent(LoginActivity.this, CustomerRegistrationActivity.class));
                finish();
            });

            binding.registerHelper.setOnClickListener(view -> {
                startActivity(new Intent(LoginActivity.this, HelperRegistrationActivity.class));
                finish();
            });
        }

        private void navigateToDashboard(String userType) {

            Intent intent;

            switch (userType) {
                case "admin":
                    intent = new Intent(this, AdminDashboardActivity.class);
                    break;

                case "helper":
                    intent = new Intent(this, HelperDashboardActivity.class);
                    break;

                case "customer":
                    intent = new Intent(this, CustomerDashboardActivity.class);
                    break;

                default:
                    Toast.makeText(getApplicationContext(), "Bad Request", Toast.LENGTH_SHORT).show();
                    FirebaseAuth.getInstance().signOut();
                    return;
            }

            startActivity(intent);
            finish();
        }
    }