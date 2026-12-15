package com.example.rentpe;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

// Firebase ki files
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    EditText phoneNumberInput, passwordInput;
    Button loginBtn, btnGoogleSignIn;
    TextView tvRegisterLink;

    // Firebase Auth ka variable
    FirebaseAuth mAuth;
    GoogleSignInHelper googleSignInHelper;
    ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Firebase initialize kiya
        mAuth = FirebaseAuth.getInstance();
        googleSignInHelper = new GoogleSignInHelper(this, mAuth);
        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> googleSignInHelper.handleSignInResult(result)
        );

        phoneNumberInput = findViewById(R.id.phoneNumberInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginBtn = findViewById(R.id.loginBtn);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        btnGoogleSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                googleSignInLauncher.launch(googleSignInHelper.getSignInIntent());
            }
        });

        // 1. Login Button par click hone par
        loginBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String phone = phoneNumberInput.getText().toString().trim();
                String password = passwordInput.getText().toString().trim();

                // Check karna ki Number ya Password khali toh nahi hai
                if(phone.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Kripya Phone Number aur Password dono daalein!", Toast.LENGTH_SHORT).show();
                } else if(phone.length() < 10) {
                    Toast.makeText(MainActivity.this, "Sahi phone number daalein!", Toast.LENGTH_SHORT).show();
                } else {
                    // Wahi same trick: Phone ke aage @rentpe.com lagana
                    String dummyEmail = phone + "@rentpe.com";

                    // Asli Firebase Login check!
                    mAuth.signInWithEmailAndPassword(dummyEmail, password)
                            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if (task.isSuccessful()) {
                                        // Agar password match ho gaya
                                        Toast.makeText(MainActivity.this, "Login Successful!", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(MainActivity.this, HomeActivity.class);
                                        startActivity(intent);
                                        finish();
                                    } else {
                                        // Agar password ya number galat nikla
                                        Toast.makeText(MainActivity.this, "Galat Number ya Password!", Toast.LENGTH_LONG).show();
                                    }
                                }
                            });
                }
            }
        });

        // 2. "Register Here" par click hone par
        tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, SignupActivity.class);
                startActivity(intent);
            }
        });
    }
}