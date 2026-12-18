package com.example.catahome.Utils;

import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.List;

public class FirebaseUtil {

    public static String currentUserId(){
        return FirebaseAuth.getInstance().getUid();
    }

    public static boolean isLoggedIn(){
        if(currentUserId()!=null){
            return true;
        }
        return false;
    }

    public static DocumentReference currentUserDetails(){
        return FirebaseFirestore.getInstance().collection("user").document(currentUserId());
    }

    public static CollectionReference allUserCollectionReference(){
        return FirebaseFirestore.getInstance().collection("user");
    }

    //chatroomid - when user A and B are chatting, they have the same chatroom id that connect them.
    public static DocumentReference getChatRoomReference(String chatroomID){
        return FirebaseFirestore.getInstance().collection("chatroom").document(chatroomID);
    }

    public static CollectionReference getChatroomMessageReference(String chatroomId){
        return getChatRoomReference(chatroomId).collection("chats");
    }

    public static String getChatRoomId (String userID1, String userID2){
        if(userID1.hashCode()<userID2.hashCode()){
            return userID1+"_"+userID2;
        }else{
            return userID2+"_"+userID1;
        }
    }

    // Fetch the current user's username from Firestore
    public static void fetchCurrentUserName(OnUserNameFetchedListener listener) {
        FirebaseFirestore.getInstance()
                .collection("user")
                .document(FirebaseAuth.getInstance().getCurrentUser().getUid())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String username = documentSnapshot.getString("username");
                        listener.onUserNameFetched(username);
                    } else {
                        listener.onUserNameFetched(null);
                    }
                })
                .addOnFailureListener(e -> listener.onUserNameFetched(null));
    }

    // Interface to handle username fetched callback
    public interface OnUserNameFetchedListener {
        void onUserNameFetched(String username);
    }

    public static void logout(){
        FirebaseAuth.getInstance().signOut();
    }
}
