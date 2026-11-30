package com.example.myapplication;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.List;

public class UserAdapter extends ArrayAdapter<User> {

    private final LayoutInflater layoutInflater;
    private final MainActivity activity;

    public UserAdapter(MainActivity context, List<User> users) {
        super(context, 0, users);
        this.activity = context;
        this.layoutInflater = LayoutInflater.from(context);
    }

    @SuppressLint("ViewHolder")
    @Override
    public View getView(final int position, View currentView, ViewGroup parent) {
        User currentUser = getItem(position);
        currentView = layoutInflater.inflate(R.layout.item_user, parent, false);

        TextView nameView = currentView.findViewById(R.id.NameTextView);
        TextView stateView = currentView.findViewById(R.id.StateTextView);
        FrameLayout stateRound = currentView.findViewById(R.id.StateRound);

        // Установка цвета статуса
        switch (currentUser.getStateSignal()) {
            case 0:
                stateRound.setBackgroundResource(R.drawable.back_offline);
                break;
            case 1:
                stateRound.setBackgroundResource(R.drawable.back_online);
                break;
            case 2:
                stateRound.setBackgroundResource(R.drawable.back_departed);
                break;
        }

        nameView.setText(currentUser.getName());
        stateView.setText(currentUser.getState());

        // Клик по элементу списка
        currentView.setOnClickListener(view -> {
            activity.positionActiveUser = position;
            activity.InitPanel(currentUser);
            activity.UserVisibility(true);
        });

        return currentView;
    }
}