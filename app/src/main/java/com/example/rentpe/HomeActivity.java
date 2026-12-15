package com.example.rentpe;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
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

public class HomeActivity extends AppCompatActivity {

    RecyclerView recyclerViewRooms;
    RoomAdapter roomAdapter;
    List<Room> roomList;
    FirebaseFirestore db;

    Button addRoomBtn;
    TextView tvLogout, tvProfile; // tvProfile add kiya
    EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // 1. Views connect karna
        recyclerViewRooms = findViewById(R.id.recyclerViewRooms);
        addRoomBtn = findViewById(R.id.addRoomBtn);
        tvLogout = findViewById(R.id.tvLogout);
        tvProfile = findViewById(R.id.tvProfile); // Profile connect kiya
        etSearch = findViewById(R.id.etSearch);

        // 2. RecyclerView setup
        recyclerViewRooms.setHasFixedSize(true);
        recyclerViewRooms.setLayoutManager(new LinearLayoutManager(this));

        roomList = new ArrayList<>();
        roomAdapter = new RoomAdapter(roomList);
        recyclerViewRooms.setAdapter(roomAdapter);

        // 3. Firebase aur Data laana
        db = FirebaseFirestore.getInstance();
        fetchRooms();

        // 4. Add Room Button click
        addRoomBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, AddRoomActivity.class));
            }
        });

        // 5. NAYA: Profile Button Click
        tvProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(HomeActivity.this, ProfileActivity.class));
            }
        });

        // 6. Logout Button Click
        tvLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                startActivity(new Intent(HomeActivity.this, SignupActivity.class));
                finish();
            }
        });

        // 7. Search Bar Filter Logic
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                filterRooms(s.toString());
            }
        });
    }

    private void fetchRooms() {
        db.collection("Rooms")
                .get()
                .addOnCompleteListener(new OnCompleteListener<QuerySnapshot>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful()) {
                            roomList.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Room room = document.toObject(Room.class);
                                room.setDocumentId(document.getId());
                                roomList.add(room);
                            }
                            roomAdapter.notifyDataSetChanged();
                        } else {
                            Toast.makeText(HomeActivity.this, "Error getting rooms", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void filterRooms(String text) {
        List<Room> filteredList = new ArrayList<>();
        for (Room room : roomList) {
            if (room.getAddress().toLowerCase().contains(text.toLowerCase()) ||
                    room.getDescription().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(room);
            }
        }
        if (roomAdapter != null) {
            roomAdapter.filterList(filteredList);
        }
    }
}