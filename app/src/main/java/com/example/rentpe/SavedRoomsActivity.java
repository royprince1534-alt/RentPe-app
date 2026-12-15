package com.example.rentpe;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class SavedRoomsActivity extends AppCompatActivity {

    RecyclerView recyclerViewSavedRooms;
    RoomAdapter roomAdapter;
    List<Room> savedRoomList;
    FirebaseFirestore db;
    FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_rooms);

        // 1. RecyclerView setup
        recyclerViewSavedRooms = findViewById(R.id.recyclerViewSavedRooms);
        recyclerViewSavedRooms.setHasFixedSize(true);
        recyclerViewSavedRooms.setLayoutManager(new LinearLayoutManager(this));

        savedRoomList = new ArrayList<>();
        roomAdapter = new RoomAdapter(savedRoomList);
        recyclerViewSavedRooms.setAdapter(roomAdapter);

        // 2. Firebase Instances
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // 3. Database se saved rooms fetch karna
        fetchSavedRooms();
    }

    private void fetchSavedRooms() {
        if (mAuth.getCurrentUser() == null) return;
        String myEmail = mAuth.getCurrentUser().getEmail();

        db.collection("SavedRooms")
                .whereEqualTo("userEmail", myEmail)
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            savedRoomList.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Room room = document.toObject(Room.class);
                                savedRoomList.add(room);
                            }
                            roomAdapter.notifyDataSetChanged();

                            if (savedRoomList.isEmpty()) {
                                Toast.makeText(SavedRoomsActivity.this, "No saved rooms in wishlist.", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(SavedRoomsActivity.this, "Error loading saved rooms", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }
}