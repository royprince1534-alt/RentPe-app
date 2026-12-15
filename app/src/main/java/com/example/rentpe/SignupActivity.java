package com.example.rentpe;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Random;

public class SignupActivity extends AppCompatActivity {

    EditText etName, etPhone, etPassword;
    TextView tvSuggestPassword, btnBackSignup;
    RadioGroup roleGroup;
    Button signupBtn, btnGoogleSignIn;

    FirebaseAuth mAuth;
    GoogleSignInHelper googleSignInHelper;
    ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        mAuth = FirebaseAuth.getInstance();
        googleSignInHelper = new GoogleSignInHelper(this, mAuth);
        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> googleSignInHelper.handleSignInResult(result)
        );

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        tvSuggestPassword = findViewById(R.id.tvSuggestPassword);
        roleGroup = findViewById(R.id.roleGroup);
        signupBtn = findViewById(R.id.signupBtn);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        btnBackSignup = findViewById(R.id.btnBackSignup); // Naya Back Button

        btnGoogleSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                googleSignInLauncher.launch(googleSignInHelper.getSignInIntent());
            }
        });

        // Back button par click
        btnBackSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Wapas Login page par
            }
        });

        // Password Suggestion logic
        tvSuggestPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
                StringBuilder strongPass = new StringBuilder();
                Random rnd = new Random();
                for (int i = 0; i < 10; i++) {
                    strongPass.append(chars.charAt(rnd.nextInt(chars.length())));
                }
                etPassword.setText(strongPass.toString());
                etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                Toast.makeText(SignupActivity.this, "Strong password generated!", Toast.LENGTH_SHORT).show();
            }
        });

        // Register button par click
        signupBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name = etName.getText().toString().trim();
                String phone = etPhone.getText().toString().trim();
                String password = etPassword.getText().toString().trim();

                int selectedRoleId = roleGroup.getCheckedRadioButtonId();
                RadioButton selectedRole = findViewById(selectedRoleId);
                String role = selectedRole.getText().toString();

                if (name.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                    Toast.makeText(SignupActivity.this, "Kripya saari details bharein!", Toast.LENGTH_SHORT).show();
                } else if (phone.length() < 10) {
                    Toast.makeText(SignupActivity.this, "Sahi phone number daalein!", Toast.LENGTH_SHORT).show();
                } else if (password.length() < 6) {
                    Toast.makeText(SignupActivity.this, "Password kam se kam 6 characters ka hona chahiye!", Toast.LENGTH_SHORT).show();
                } else {
                    String dummyEmail = phone + "@rentpe.com";

                    mAuth.createUserWithEmailAndPassword(dummyEmail, password)
                            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if (task.isSuccessful()) {
                                        Toast.makeText(SignupActivity.this, "Account Created successfully as " + role, Toast.LENGTH_LONG).show();
                                        finish();
                                    } else {
                                        Toast.makeText(SignupActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                                    }
                                }
                            });
                }
            }
        });
    }
}