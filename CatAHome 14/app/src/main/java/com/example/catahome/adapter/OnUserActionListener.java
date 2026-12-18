package com.example.catahome.adapter;

import com.example.catahome.Model.User;

public interface OnUserActionListener {
    void onEditUser(User user);
    void onDeleteUser(User user);
}
