package com.example.catahome;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.catahome.Model.ChatRoom;
import com.example.catahome.Model.User;
import com.example.catahome.Model.UserListChat;
import com.example.catahome.Utils.FirebaseUtil;
import com.example.catahome.adapter.ChatListAdapter;
import com.example.catahome.adapter.ChatUserListAdapter;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class ChatFrag extends Fragment {

    private RecyclerView recyclerView;
    //private TextView emptyState;
    //private RecyclerView chatRecyclerView;
    private ChatListAdapter adapter;
    private List<ChatRoom> chatRooms = new ArrayList<>();
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    public ChatFrag() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_chat, container, false);

        setRetainInstance(true); // to retain the fragment instance across configuration changes, if needed.

        // Initialize RecyclerView
        recyclerView = view.findViewById(R.id.recyclerview_chatfrag);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Initialize Adapter (Only do this on the first creation, not on every recreation)
        if (adapter == null) {
            adapter = new ChatListAdapter(chatRooms, chatRoom -> {
                // Handle chat item click, navigate to the chat screen
            });
        }
        recyclerView.setAdapter(adapter);

        // Load chatrooms from Firestore
        loadChatRooms();

        return view;
    }

    private void loadChatRooms() {
        chatRooms.clear(); // Clear the list at the start of loading
        String currentUserId = FirebaseUtil.currentUserId();

        Log.d("ChatFrag", "Loading chat rooms for user ID: " + currentUserId);

        db.collection("chatroom")
                .whereArrayContains("userIDs", currentUserId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        Log.d("ChatFrag", "Chat rooms fetched successfully: " + task.getResult().size());
                        for (DocumentSnapshot document : task.getResult()) {
                            ChatRoom chatRoom = document.toObject(ChatRoom.class);
                            if (chatRoom != null) {
                                // At this point, we can check userIDs size
                                List<String> userIDs = chatRoom.getUserIDs();
                                if (userIDs != null && userIDs.size() >= 2) {
                                    String otherUserId = userIDs.get(0).equals(currentUserId) ? userIDs.get(1) : userIDs.get(0);

                                    // Make sure otherUserId is not null
                                    if (otherUserId != null) {
                                        // Fetch other user details only if otherUserId is valid
                                        fetchUserDetails(otherUserId, chatRoom);
                                    } else {
                                        Log.w("ChatFrag", "otherUserId is null for chat room: " + chatRoom.getUserIDs());
                                    }
                                } else {
                                    Log.w("ChatFrag", "Invalid or insufficient userIDs found: " + userIDs);
                                }
                            } else {
                                Log.w("ChatFrag", "ChatRoom object is null for document: " + document.getId());
                            }
                        }
                    } else {
                        Log.w("ChatFrag", "Error getting chatrooms.", task.getException());
                    }
                });
    }


    private void fetchUserDetails(String otherUserId, ChatRoom chatRoom) {
        // Fetch the user data from Firestore
        db.collection("user")
                .document(otherUserId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        DocumentSnapshot document = task.getResult();
                        if (document != null && document.exists()) {
                            // Retrieve username and profile image URL
                            String otherUserName = document.getString("username");
                            String otherUserProfileImage = document.getString("profileImage");
                            boolean isBadged = "badge".equals(document.getString("role"));

                            // Set the fetched details into the ChatRoom object
                            chatRoom.setOtherUserName(otherUserName);
                            chatRoom.setOtherUserProfileImage(otherUserProfileImage);
                            chatRoom.setBadged(isBadged);

                            // Only add the chatRoom if lastMessage is not null
                            if (chatRoom.getLastMessage() != null) {
                                chatRooms.add(chatRoom);

                                // Sort the chatRooms list by timestamp in descending order
                                chatRooms.sort((c1, c2) -> {
                                    Timestamp t1 = c1.getLastMessageTime();
                                    Timestamp t2 = c2.getLastMessageTime();

                                    // Convert to milliseconds for comparison
                                    long time1 = t1 != null ? t1.toDate().getTime() : 0;
                                    long time2 = t2 != null ? t2.toDate().getTime() : 0;

                                    return Long.compare(time2, time1); // Sort in descending order
                                });

                                // Notify the adapter about the data change
                                adapter.notifyDataSetChanged(); // Refresh the RecyclerView
                            }
                        }
                    } else {
                        Log.w("ChatFrag", "Error fetching user details.", task.getException());
                    }
                });
    }




    // Search Icon Only Appear Here!!
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerview_chatfrag);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        setupSearchIcon();
    }

    private void setupSearchIcon() {
        ImageView searchIcon = getActivity() != null ? getActivity().findViewById(R.id.search_icon) : null;
        if (searchIcon != null) {
            searchIcon.setVisibility(View.VISIBLE);
            searchIcon.setOnClickListener(v -> {
                // Navigate to SearchChat activity
                Intent intent = new Intent(getActivity(), SearchChat.class);
                startActivity(intent);
            });
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();

        // Hide the search icon when leaving this fragment
        ImageView searchIcon = requireActivity().findViewById(R.id.search_icon);
        if (searchIcon != null) {
            searchIcon.setVisibility(View.GONE);
        }
    }
}