package com.example.rentpe;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditRoomActivity extends AppCompatActivity {

    EditText etEditRent, etEditAddress, etEditDesc;
    Button btnUpdateRoom;
    FirebaseFirestore db;
    String docId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_room);

        etEditRent = findViewById(R.id.etEditRent);
        etEditAddress = findViewById(R.id.etEditAddress);
        etEditDesc = findViewById(R.id.etEditDesc);
        btnUpdateRoom = findViewById(R.id.btnUpdateRoom);

        db = FirebaseFirestore.getInstance();

        // 1. Intent se purana data nikalna
        docId = getIntent().getStringExtra("DOC_ID");
        etEditRent.setText(getIntent().getStringExtra("RENT"));
        etEditAddress.setText(getIntent().getStringExtra("ADDRESS"));
        etEditDesc.setText(getIntent().getStringExtra("DESC"));

        // 2. Update Button par click karne par Firebase mein save karna
        btnUpdateRoom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String newRent = etEditRent.getText().toString().trim();
                String newAddress = etEditAddress.getText().toString().trim();
                String newDesc = etEditDesc.getText().toString().trim();

                if (newRent.isEmpty() || newAddress.isEmpty() || newDesc.isEmpty()) {
                    Toast.makeText(EditRoomActivity.this, "Please fill all details", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Sirf ye 3 cheezein update hongi, photo waisi hi rahegi
                Map<String, Object> updates = new HashMap<>();
                updates.put("rent", newRent);
                updates.put("address", newAddress);
                updates.put("description", newDesc);

                db.collection("Rooms").document(docId)
                        .update(updates)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(EditRoomActivity.this, "Room Updated Successfully!", Toast.LENGTH_SHORT).show();
                            finish(); // Update hone ke baad wapas pichli screen par
                        })
                        .addOnFailureListener(e -> Toast.makeText(EditRoomActivity.this, "Error updating room", Toast.LENGTH_SHORT).show());
            }
        });
    }
}