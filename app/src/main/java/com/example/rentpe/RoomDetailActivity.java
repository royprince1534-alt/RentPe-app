package com.example.rentpe; // Ye line apni file ke hisaab se rakhna

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class RoomDetailActivity extends AppCompatActivity {

    TextView tvDetailRent, tvDetailAddress, tvDetailDesc, tvDetailContact;
    LinearLayout ownerButtonsLayout;
    Button btnEditRoom, btnDeleteRoom;

    FirebaseFirestore db;
    String docId, postedBy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_detail);

        // 1. Views connect karna
        tvDetailRent = findViewById(R.id.tvDetailRent);
        tvDetailAddress = findViewById(R.id.tvDetailAddress);
        tvDetailDesc = findViewById(R.id.tvDetailDesc);
        tvDetailContact = findViewById(R.id.tvDetailContact);

        ownerButtonsLayout = findViewById(R.id.ownerButtonsLayout);
        btnEditRoom = findViewById(R.id.btnEditRoom);
        btnDeleteRoom = findViewById(R.id.btnDeleteRoom);

        db = FirebaseFirestore.getInstance();

        // 2. Pichli screen (Home/Profile) se bheja gaya data nikalna
        String rent = getIntent().getStringExtra("RENT");
        String address = getIntent().getStringExtra("ADDRESS");
        String desc = getIntent().getStringExtra("DESC");
        postedBy = getIntent().getStringExtra("CONTACT");
        docId = getIntent().getStringExtra("DOC_ID"); // Ye sabse zaroori hai (delete/edit ke liye)

        // 3. Data ko screen par dikhana
        tvDetailRent.setText("Rent: ₹" + rent);
        tvDetailAddress.setText("Address: " + address);
        tvDetailDesc.setText("Facilities: " + desc);
        tvDetailContact.setText("Posted by: " + postedBy);

        // 4. SMART LOGIC: Check karo ki kya current user hi is room ka owner hai?
        String currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        if (currentUserEmail != null && currentUserEmail.equals(postedBy)) {
            // Agar email match ho gayi, toh dono buttons dikha do
            ownerButtonsLayout.setVisibility(View.VISIBLE);
        }

        // 5. DELETE BUTTON KA KAAM
        btnDeleteRoom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Firebase se document delete karna
                db.collection("Rooms").document(docId)
                        .delete()
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(RoomDetailActivity.this, "Room successfully deleted!", Toast.LENGTH_SHORT).show();
                            finish(); // Delete hone ke baad automatically pichli screen par bhej do
                        });
            }
        });

        // 6. EDIT BUTTON (Iska page hum agle step mein banayenge)
        // 6. EDIT BUTTON KA KAAM
        btnEditRoom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RoomDetailActivity.this, EditRoomActivity.class);
                intent.putExtra("DOC_ID", docId);
                intent.putExtra("RENT", rent);
                intent.putExtra("ADDRESS", address);
                intent.putExtra("DESC", desc);
                startActivity(intent);
                finish(); // Ye detail wali screen band kar do taaki baad mein naya data load ho
            }
        });
        Button btnCall = findViewById(R.id.btnCall);
        Button btnWhatsApp = findViewById(R.id.btnWhatsApp);

        // Maan lo landlord ka phone number string format mein hai (e.g. "+919876543210")
        // Agar database mein phone save nahi hai, toh filhal koi bhi test number daal sakte ho
        String landlordPhone = "+919876543210";

        // 1. Call Intent
        btnCall.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + landlordPhone));
                startActivity(intent);
            }
        });

        // 2. WhatsApp Intent
        btnWhatsApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String url = "https://api.whatsapp.com/send?phone=" + landlordPhone + "&text=Hello, I am interested in your room posted on RentPe.";
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse(url));
                    startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(RoomDetailActivity.this, "WhatsApp is not installed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}