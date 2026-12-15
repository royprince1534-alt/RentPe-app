package com.example.rentpe;

import android.app.Activity;
import android.content.Intent;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;

/**
 * Shared helper for configuring Google Sign-In, handling ActivityResult responses,
 * authenticating with FirebaseAuth, and surfacing clear ApiException/Firebase diagnostics.
 */
public class GoogleSignInHelper {

    private static final String TAG = "GoogleSignInHelper";

    private final AppCompatActivity activity;
    private final FirebaseAuth mAuth;
    private final GoogleSignInClient googleSignInClient;

    public GoogleSignInHelper(AppCompatActivity activity, FirebaseAuth mAuth) {
        this.activity = activity;
        this.mAuth = mAuth;

        String webClientId = activity.getString(R.string.default_web_client_id);
        if (TextUtils.isEmpty(webClientId)) {
            Log.e(TAG, "default_web_client_id is empty! Check app/google-services.json.");
        }

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build();
        this.googleSignInClient = GoogleSignIn.getClient(activity, gso);
    }

    public Intent getSignInIntent() {
        Log.d(TAG, "Launching Google Sign-In intent from " + activity.getClass().getSimpleName());
        return googleSignInClient.getSignInIntent();
    }

    public void handleSignInResult(ActivityResult result) {
        Intent data = result.getData();
        if (data == null) {
            Log.w(TAG, "Google Sign-In returned null intent (resultCode=" + result.getResultCode() + ")");
            if (result.getResultCode() == Activity.RESULT_CANCELED) {
                Toast.makeText(activity, "Google Sign-In cancelled.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(activity, "Google Sign-In failed: empty response (code " + result.getResultCode() + ")", Toast.LENGTH_LONG).show();
            }
            return;
        }

        Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            if (account == null || TextUtils.isEmpty(account.getIdToken())) {
                Log.e(TAG, "GoogleSignInAccount or ID token is null. Verify default_web_client_id in google-services.json.");
                Toast.makeText(activity, "Google Sign-In failed: missing ID token.", Toast.LENGTH_LONG).show();
                return;
            }
            Log.d(TAG, "Google account retrieved: " + account.getEmail());
            firebaseAuthWithGoogle(account.getIdToken());
        } catch (ApiException e) {
            int statusCode = e.getStatusCode();
            String statusName = GoogleSignInStatusCodes.getStatusCodeString(statusCode);
            Log.e(TAG, "Google Sign-In ApiException: statusCode=" + statusCode + " (" + statusName + ")", e);
            Toast.makeText(activity, formatApiExceptionMessage(statusCode, statusName), Toast.LENGTH_LONG).show();
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(activity, task -> {
                    if (task.isSuccessful()) {
                        Log.d(TAG, "Firebase signInWithCredential succeeded");
                        Toast.makeText(activity, "Google Sign-In Successful!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(activity, HomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        activity.startActivity(intent);
                        activity.finish();
                    } else {
                        Exception ex = task.getException();
                        Log.e(TAG, "Firebase signInWithCredential failed", ex);
                        String message = (ex != null && ex.getMessage() != null) ? ex.getMessage() : "Authentication failed";
                        Toast.makeText(activity, "Firebase Sign-In failed: " + message, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String formatApiExceptionMessage(int statusCode, String statusName) {
        switch (statusCode) {
            case 10:
                return "Google Sign-In error (10: DEVELOPER_ERROR). Check SHA-1 & package name in Firebase Console.";
            case 12500:
                return "Google Sign-In error (12500: SIGN_IN_FAILED). Set Support Email & enable Google Sign-In in Firebase Console.";
            case GoogleSignInStatusCodes.SIGN_IN_CANCELLED:
                return "Google Sign-In cancelled (12501).";
            case 7:
                return "Network error during Google Sign-In (7). Check your internet connection.";
            default:
                return "Google Sign-In failed (" + statusCode + ": " + statusName + ")";
        }
    }
}
