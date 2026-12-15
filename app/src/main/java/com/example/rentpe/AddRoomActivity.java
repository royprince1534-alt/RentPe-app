package com.example.rentpe;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AddRoomActivity extends AppCompatActivity {

    EditText etRent, etAddress, etDesc;
    Button submitBtn, btnSelectPhoto;
    ImageView ivRoomPhoto;
    TextView btnBackAddRoom;

    FirebaseFirestore db;
    FirebaseAuth mAuth;

    Bitmap bitmap = null; // Photo ko save rakhne ke liye

    // API key local.properties se BuildConfig ke through aayegi
    String imgbbApiKey = BuildConfig.IMGBB_KEY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_room);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etRent = findViewById(R.id.etRent);
        etAddress = findViewById(R.id.etAddress);
        etDesc = findViewById(R.id.etDesc);
        submitBtn = findViewById(R.id.submitBtn);
        btnBackAddRoom = findViewById(R.id.btnBackAddRoom);
        btnSelectPhoto = findViewById(R.id.btnSelectPhoto);
        ivRoomPhoto = findViewById(R.id.ivRoomPhoto);

        // Back button
        btnBackAddRoom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 1. Photo Select karne ka button (Gallery kholna)
        btnSelectPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.setType("image/*");
                intent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(intent, "Select Room Photo"), 100);
            }
        });

        // 2. Post Button Click
        submitBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String rent = etRent.getText().toString().trim();
                String address = etAddress.getText().toString().trim();
                String desc = etDesc.getText().toString().trim();

                if (rent.isEmpty() || address.isEmpty() || desc.isEmpty()) {
                    Toast.makeText(AddRoomActivity.this, "Kripya saari details bharein!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Agar photo select ki hai toh pehle upload karo
                if (bitmap != null) {
                    Toast.makeText(AddRoomActivity.this, "Photo upload ho rahi hai, kripya wait karein...", Toast.LENGTH_LONG).show();
                    uploadImageToImgBB(rent, address, desc);
                } else {
                    // Bina photo ke post karna
                    saveDataToFirebase(rent, address, desc, "No Image");
                }
            }
        });
    }

    // Gallery se photo aane ke baad kya hoga
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            try {
                bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                ivRoomPhoto.setImageBitmap(bitmap);
                ivRoomPhoto.setVisibility(View.VISIBLE); // Photo ka dabba dikhao
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // 3. ImgBB par Photo Upload karna (Volley Magic)
    private void uploadImageToImgBB(final String rent, final String address, final String desc) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos); // Photo ka size thoda kam kiya taaki jaldi upload ho
        byte[] imageBytes = baos.toByteArray();
        final String encodedImage = Base64.encodeToString(imageBytes, Base64.DEFAULT);

        String uploadUrl = "https://api.imgbb.com/1/upload?key=" + imgbbApiKey;

        StringRequest stringRequest = new StringRequest(Request.Method.POST, uploadUrl,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);
                            // ImgBB se aayi hui internet link nikalna
                            String imageUrl = jsonObject.getJSONObject("data").getString("url");

                            // Ab is link ke saath data Firebase mein save karo
                            saveDataToFirebase(rent, address, desc, imageUrl);

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Toast.makeText(AddRoomActivity.this, "Photo error!", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Toast.makeText(AddRoomActivity.this, "Upload failed! Check internet.", Toast.LENGTH_SHORT).show();
                    }
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("image", encodedImage);
                return params;
            }
        };

        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }

    // 4. Firebase mein saara data aur Image URL save karna
    private void saveDataToFirebase(String rent, String address, String desc, String imageUrl) {
        Map<String, Object> roomData = new HashMap<>();
        roomData.put("rent", rent);
        roomData.put("address", address);
        roomData.put("description", desc);
        roomData.put("imageUrl", imageUrl); // Nayi cheez: Photo ki link

        if(mAuth.getCurrentUser() != null) {
            roomData.put("postedBy", mAuth.getCurrentUser().getEmail());
        }

        db.collection("Rooms").add(roomData)
                .addOnCompleteListener(new OnCompleteListener<DocumentReference>() {
                    @Override
                    public void onComplete(@NonNull Task<DocumentReference> task) {
                        if (task.isSuccessful()) {
                            Toast.makeText(AddRoomActivity.this, "Room successfully posted!", Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(AddRoomActivity.this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }
}

