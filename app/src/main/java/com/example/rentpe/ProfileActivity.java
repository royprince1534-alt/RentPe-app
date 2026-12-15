package com.example.rentpe;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class ProfileActivity extends AppCompatActivity {

    TextView tvUserEmail, btnBackProfile;
    Button btnViewSavedRooms;
    RecyclerView recyclerViewMyRooms;

    RoomAdapter roomAdapter;
    List<Room> myRoomList;

    FirebaseAuth mAuth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // 1. Views connect karna
        tvUserEmail = findViewById(R.id.tvUserEmail);
        btnBackProfile = findViewById(R.id.btnBackProfile);
        btnViewSavedRooms = findViewById(R.id.btnViewSavedRooms);
        recyclerViewMyRooms = findViewById(R.id.recyclerViewMyRooms);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // 2. Screen par User ki Email dikhana
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            tvUserEmail.setText(currentUser.getEmail());
        }

        // 3. RecyclerView ka setup (My Posted Rooms ke liye)
        recyclerViewMyRooms.setHasFixedSize(true);
        recyclerViewMyRooms.setLayoutManager(new LinearLayoutManager(this));

        myRoomList = new ArrayList<>();
        roomAdapter = new RoomAdapter(myRoomList);
        recyclerViewMyRooms.setAdapter(roomAdapter);

        // 4. Back Button ka logic
        btnBackProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // Ye activity band karke pichli screen par bhej dega
            }
        });

        // 5. NAYA: View Saved Rooms button click logic
        btnViewSavedRooms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ProfileActivity.this, SavedRoomsActivity.class);
                startActivity(intent);
            }
        });

        // 6. Firebase se apne dale hue rooms mangwana
        fetchMyRooms();
    }

    private void fetchMyRooms() {
        if (mAuth.getCurrentUser() == null) return;
        String myEmail = mAuth.getCurrentUser().getEmail();

        db.collection("Rooms")
                .whereEqualTo("postedBy", myEmail)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            myRoomList.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Room room = document.toObject(Room.class);
                                room.setDocumentId(document.getId());
                                myRoomList.add(room);
                            }
                            roomAdapter.notifyDataSetChanged();

                            if (myRoomList.isEmpty()) {
                                Toast.makeText(ProfileActivity.this, "Aapne abhi tak koi room post nahi kiya hai.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(ProfileActivity.this, "Error loading your rooms", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}