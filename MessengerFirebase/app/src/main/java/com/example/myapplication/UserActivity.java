package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.FirebaseDatabase;

public class UserActivity extends AppCompatActivity {

    private EditText NameTextView, StateTextView, AgeTextView;
    private RadioGroup StateSignalGroup;
    private User activeUser;
    private boolean settingUserInfo = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);
        Init();

        int position = getIntent().getIntExtra("position", -1);
        if (position >= 0 && position < UserStaticInfo.userList.size()) {
            activeUser = UserStaticInfo.userList.get(position);
            setUserInfo();
        } else {
            finish();
        }
    }

    private void Init() {
        NameTextView = findViewById(R.id.NameTextView);
        StateTextView = findViewById(R.id.StateTextView);
        AgeTextView = findViewById(R.id.AgeTextView);
        StateSignalGroup = findViewById(R.id.StateSignalGroup);

        StateSignalGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (settingUserInfo || activeUser == null) {
                return;
            }
            int signal = getSignalByRadioId(checkedId);
            activeUser.setStateSignal(signal);
            saveStateSignalToFirebase(activeUser);
            MainActivity.UpdateListAndUserPanel(activeUser);
        });
    }

    private int getSignalByRadioId(int radioId) {
        if (radioId == R.id.RadioOnline) {
            return 1;
        }
        if (radioId == R.id.RadioAway) {
            return 2;
        }
        return 0;
    }

    private int getRadioIdBySignal(int signal) {
        switch (signal) {
            case 1:
                return R.id.RadioOnline;
            case 2:
                return R.id.RadioAway;
            default:
                return R.id.RadioOffline;
        }
    }

    private void setUserInfo() {
        NameTextView.setText(activeUser.getName());
        StateTextView.setText(activeUser.getState());
        AgeTextView.setText(String.valueOf(activeUser.getAge()));

        settingUserInfo = true;
        StateSignalGroup.check(getRadioIdBySignal(activeUser.getStateSignal()));
        settingUserInfo = false;
    }

    private void saveStateSignalToFirebase(User user) {
        if (user.getId() == null || user.getId().isEmpty()) {
            return;
        }
        FirebaseDatabase.getInstance()
                .getReference(UserStaticInfo.USERS_PROFILE_INFO)
                .child(user.getId())
                .child(UserStaticInfo.STATE_SIGNAL)
                .setValue(user.getStateSignal());
    }

    private void saveUserToFirebase(User user) {
        if (user.getId() == null || user.getId().isEmpty()) {
            return;
        }
        FirebaseDatabase.getInstance()
                .getReference(UserStaticInfo.USERS_PROFILE_INFO)
                .child(user.getId())
                .child(UserStaticInfo.NAME)
                .setValue(user.getName());
        FirebaseDatabase.getInstance()
                .getReference(UserStaticInfo.USERS_PROFILE_INFO)
                .child(user.getId())
                .child(UserStaticInfo.STATE)
                .setValue(user.getState());
        FirebaseDatabase.getInstance()
                .getReference(UserStaticInfo.USERS_PROFILE_INFO)
                .child(user.getId())
                .child(UserStaticInfo.AGE)
                .setValue(user.getAge());
        saveStateSignalToFirebase(user);
    }

    public void Back(View view) {
        finish();
    }

    public void Save(View view) {
        if (activeUser == null) {
            finish();
            return;
        }
        //изменяем параметры пользователя
        activeUser.setName(NameTextView.getText().toString().trim());
        activeUser.setState(StateTextView.getText().toString().trim());
        String age = AgeTextView.getText().toString();
        activeUser.setAge(Transform.parseIntOrDefault(age, activeUser.getAge()));
        //сохраняем изменения в Firebase
        saveUserToFirebase(activeUser);
        //обновляем список
        MainActivity.UpdateListAndUserPanel(activeUser);
        //закрываем активити
        finish();
    }
}
