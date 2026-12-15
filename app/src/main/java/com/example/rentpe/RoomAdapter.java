package com.example.rentpe;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private List<Room> roomList;
    private Context context;

    public RoomAdapter(List<Room> roomList) {
        this.roomList = roomList;
    }

    public void filterList(List<Room> filteredList) {
        this.roomList = filteredList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);

        holder.tvRoomRent.setText("Rent: ₹" + room.getRent() + " / month");
        holder.tvRoomAddress.setText(room.getAddress());
        holder.tvRoomDesc.setText(room.getDescription());

        // Image load karna Glide ke sath
        if (room.getImageUrl() != null && !room.getImageUrl().isEmpty()) {
            holder.ivRoomImage.setVisibility(View.VISIBLE);
            Glide.with(context)
                    .load(room.getImageUrl())
                    .into(holder.ivRoomImage);
        } else {
            holder.ivRoomImage.setVisibility(View.GONE);
        }

        // Room Card par click karne par Detail Activity par jana
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, RoomDetailActivity.class);
                intent.putExtra("RENT", room.getRent());
                intent.putExtra("ADDRESS", room.getAddress());
                intent.putExtra("DESC", room.getDescription());
                intent.putExtra("CONTACT", room.getPostedBy());
                intent.putExtra("DOC_ID", room.getDocumentId());
                context.startActivity(intent);
            }
        });

        // NAYA: Save / Wishlist Button Click Logic
        holder.tvSaveRoom.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String currentUserEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
                if (currentUserEmail == null) return;

                FirebaseFirestore db = FirebaseFirestore.getInstance();

                Map<String, Object> savedMap = new HashMap<>();
                savedMap.put("userEmail", currentUserEmail);
                savedMap.put("rent", room.getRent());
                savedMap.put("address", room.getAddress());
                savedMap.put("description", room.getDescription());
                savedMap.put("imageUrl", room.getImageUrl());
                savedMap.put("postedBy", room.getPostedBy());
                savedMap.put("roomId", room.getDocumentId());

                db.collection("SavedRooms").add(savedMap)
                        .addOnSuccessListener(documentReference -> {
                            Toast.makeText(context, "Room Saved to Wishlist! ❤️", Toast.LENGTH_SHORT).show();
                            holder.tvSaveRoom.setText("❤️ Saved");
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(context, "Failed to save room", Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomRent, tvRoomAddress, tvRoomDesc, tvSaveRoom;
        ImageView ivRoomImage;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomRent = itemView.findViewById(R.id.tvRoomRent);
            tvRoomAddress = itemView.findViewById(R.id.tvRoomAddress);
            tvRoomDesc = itemView.findViewById(R.id.tvRoomDesc);
            tvSaveRoom = itemView.findViewById(R.id.tvSaveRoom);
            ivRoomImage = itemView.findViewById(R.id.ivRoomImage);
        }
    }
}